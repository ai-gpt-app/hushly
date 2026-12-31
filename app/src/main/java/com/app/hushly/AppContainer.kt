package com.app.hushly

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.pm.ApplicationInfo
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import com.app.hushly.camera.Camera2FrameSource
import com.app.hushly.camera.DisplayManagerRotationProvider
import com.app.hushly.camera.FrameSource
import com.app.hushly.camera.FrontCameraLocator
import com.app.hushly.clock.AndroidClock
import com.app.hushly.config.Config
import com.app.hushly.enrollment.ManualScan
import com.app.hushly.inference.FaceEngine
import com.app.hushly.logger.AndroidLogger
import com.app.hushly.logger.Logger
import com.app.hushly.matching.ChildMatchThreshold
import com.app.hushly.matching.CosineDistance
import com.app.hushly.matching.FaceMatcher
import com.app.hushly.matching.MatchWindowTracker
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.monitoring.ChildFrameJudge
import com.app.hushly.monitoring.HandlerScheduler
import com.app.hushly.monitoring.MonitorController
import com.app.hushly.monitoring.MonitorStatusListener
import com.app.hushly.monitoring.MonitoringSwitch
import com.app.hushly.monitoring.ParentChoices
import com.app.hushly.monitoring.RecognitionProbe
import com.app.hushly.overlay.BrokenScreenEffects
import com.app.hushly.overlay.BrokenScreenOverlay
import com.app.hushly.overlay.LookPicker
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateMachine
import com.app.hushly.recognition.FaceQualityGate
import com.app.hushly.recognition.SFaceDescriber
import com.app.hushly.storage.blob.FileBlobStorage
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.children.PictureRepository
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.KeystoreSecretKeyProvider
import com.app.hushly.storage.pin.EncryptedPinRepository
import com.app.hushly.storage.pin.Pbkdf2PinHasher
import com.app.hushly.storage.pin.PinAttemptPolicy
import com.app.hushly.storage.pin.PinRepository
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.settings.EncryptedSettingsRepository
import com.app.hushly.storage.settings.SettingsRepository
import com.app.hushly.storage.state.EncryptedMonitorStateStore
import com.app.hushly.storage.state.StatePersistingListener
import java.security.SecureRandom

/** Creates and connects the objects of the app. */
internal class AppContainer(private val context: Context) {

    /** The connected accessibility service, or null. Used on the main thread only. */
    var overlayHost: AccessibilityService? = null

    private val looks = LookPicker()

    val logger: Logger = AndroidLogger(
        context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
    )
    private val blobs = FileBlobStorage(context.filesDir, logger)
    private val cipher = AesGcmBlobCipher(
        KeystoreSecretKeyProvider(Config.KEYSTORE_KEY_ALIAS, logger),
        logger,
    )
    val settings: SettingsRepository = EncryptedSettingsRepository(blobs, cipher, logger)
    val children = ChildRepository(blobs, cipher)
    val pictures = PictureRepository(context.filesDir, blobs, cipher)
    val monitoring = MonitoringSwitch(context)
    val choices = ParentChoices(context)
    val pins: PinRepository = EncryptedPinRepository(
        blobs,
        cipher,
        Pbkdf2PinHasher(logger),
        PinAttemptPolicy(AndroidClock),
        SecureRandom(),
        logger,
    )
    private val stateStore = EncryptedMonitorStateStore(blobs, cipher, logger)

    init {
        // The single child format is no longer read, so its face data must not stay behind.
        blobs.delete(Config.TEMPLATES_FILE_NAME)
        if (blobs.read(Config.OLD_CHILDREN_FILE_NAME) is StorageResult.Success) {
            blobs.delete(Config.OLD_CHILDREN_FILE_NAME)
            pictures.deleteAll()
        }
    }

    /** Returns a new controller that continues from the saved state. */
    fun monitorController(
        isScreenOn: Boolean,
        listener: MonitorStatusListener,
    ): MonitorController {
        val handler = Handler(Looper.getMainLooper())
        var controller: MonitorController? = null
        val overlay = brokenScreen { controller?.onEvent(MonitorEvent.ParentDismissedOverlay) }
        return MonitorController(
            stateMachine(isScreenOn),
            frameSource(Config.FRAME_INTERVAL_MILLIS),
            frameJudge(),
            HandlerScheduler(Handler(Looper.getMainLooper())),
            overlay,
            AndroidClock,
            { handler.post(it) },
            listener,
        ).also { controller = it }
    }

    private fun brokenScreen(onDismiss: () -> Unit) = BrokenScreenOverlay(
        { overlayHost },
        BrokenScreenEffects(context),
        looks,
        Handler(Looper.getMainLooper()),
        logger,
        onDismiss,
    )

    private fun stateMachine(isScreenOn: Boolean) = MonitorStateMachine(
        AndroidClock,
        settings,
        MatchWindowTracker(),
        StatePersistingListener(stateStore, logger),
        stateStore.restore(),
        isScreenOn,
    )

    private val engine by lazy {
        FaceEngine(
            asset("face_detection_yunet_2023mar.onnx"),
            asset("face_recognition_sface_2021dec.onnx"),
        )
    }

    private val finder = NearestDistanceFinder(CosineDistance)

    private fun asset(name: String): ByteArray =
        context.assets.open("model/$name").use { it.readBytes() }

    private fun frameJudge(): ChildFrameJudge {
        val threshold = ChildMatchThreshold(1f - Config.SFACE_MIN_SIMILARITY)
        return ChildFrameJudge(describer(), children, FaceMatcher(finder, threshold))
    }

    private fun describer() = SFaceDescriber({ engine }, FaceQualityGate())

    /** Returns a new, empty scan of the child called [name]. */
    fun scan(name: String): ManualScan {
        val quality = FaceQualityGate(Config.MIN_SCAN_SHARPNESS)
        val describer = SFaceDescriber({ engine }, quality, isScan = true)
        return ManualScan(describer, children.templatesFor(name))
    }

    /** Returns a new probe for the parent's recognition test. */
    fun recognitionProbe(): RecognitionProbe = RecognitionProbe(describer(), children, finder)

    /** The saved state of the monitor. */
    fun monitorState(): MonitorState = stateStore.restore()

    /** The clock that the saved state's times refer to. */
    fun nowMillis(): Long = AndroidClock.elapsedRealtimeMillis()

    /** Returns a new front camera that gives a frame at most every [intervalMillis]. */
    fun frameSource(intervalMillis: Long): FrameSource {
        val manager = context.getSystemService(CameraManager::class.java)
        val displays = context.getSystemService(DisplayManager::class.java)
        return Camera2FrameSource(
            manager,
            FrontCameraLocator(manager, logger),
            DisplayManagerRotationProvider(displays),
            AndroidClock,
            logger,
            frameIntervalMillis = intervalMillis,
        )
    }
}
