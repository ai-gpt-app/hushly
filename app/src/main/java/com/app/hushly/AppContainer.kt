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
import com.app.hushly.detection.AndroidFaceFinder
import com.app.hushly.detection.CapabilityFaceDetector
import com.app.hushly.detection.HardwareFaceDetector
import com.app.hushly.detection.PlatformFaceDetector
import com.app.hushly.detection.WholeFaceDetector
import com.app.hushly.enrollment.EnrollmentListener
import com.app.hushly.enrollment.EnrollmentSession
import com.app.hushly.enrollment.SampleCollector
import com.app.hushly.monitoring.MonitoringSwitch
import com.app.hushly.monitoring.RecognitionProbe
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.children.PictureRepository
import com.app.hushly.storage.pin.EncryptedPinRepository
import com.app.hushly.storage.pin.Pbkdf2PinHasher
import com.app.hushly.storage.pin.PinAttemptPolicy
import com.app.hushly.storage.pin.PinRepository
import com.app.hushly.features.UniformLbpExtractor
import com.app.hushly.logger.AndroidLogger
import com.app.hushly.logger.Logger
import com.app.hushly.matching.ChiSquareDistance
import com.app.hushly.matching.ConsecutiveMatchTracker
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.monitoring.ChildFrameJudge
import com.app.hushly.monitoring.HandlerScheduler
import com.app.hushly.monitoring.MonitorController
import com.app.hushly.monitoring.MonitorStatusListener
import com.app.hushly.overlay.BrokenScreenOverlay
import com.app.hushly.overlay.BrokenScreenEffects
import com.app.hushly.overlay.LookPicker
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateMachine
import com.app.hushly.preprocessing.FaceGeometryNormalizer
import com.app.hushly.preprocessing.GammaCorrector
import com.app.hushly.preprocessing.HistogramEqualizer
import com.app.hushly.preprocessing.PreprocessingPipeline
import com.app.hushly.recognition.FaceDescriber
import com.app.hushly.recognition.FaceQualityGate
import com.app.hushly.storage.blob.FileBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.KeystoreSecretKeyProvider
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
        ConsecutiveMatchTracker(),
        StatePersistingListener(stateStore, logger),
        stateStore.restore(),
        isScreenOn,
    )

    private fun frameJudge(): ChildFrameJudge {
        val finder = NearestDistanceFinder(ChiSquareDistance)
        return ChildFrameJudge(describer(), children, finder, ThresholdCalibrator(finder))
    }

    /** Like [describer], but refuses blurred, small and cut off faces. */
    private fun scanDescriber(): FaceDescriber = FaceDescriber(
        WholeFaceDetector(
            CapabilityFaceDetector(
                HardwareFaceDetector(),
                PlatformFaceDetector(AndroidFaceFinder(logger)),
            ),
        ),
        PreprocessingPipeline(
            FaceGeometryNormalizer(),
            listOf(GammaCorrector(), HistogramEqualizer()),
        ),
        UniformLbpExtractor(),
        FaceQualityGate(Config.MIN_SCAN_SHARPNESS),
    )

    private fun describer(): FaceDescriber {
        val detector = CapabilityFaceDetector(
            HardwareFaceDetector(),
            PlatformFaceDetector(AndroidFaceFinder(logger)),
        )
        val pipeline = PreprocessingPipeline(
            FaceGeometryNormalizer(),
            listOf(GammaCorrector(), HistogramEqualizer()),
        )
        return FaceDescriber(detector, pipeline, UniformLbpExtractor(), FaceQualityGate())
    }

    /** The saved state of the monitor. */
    fun monitorState(): MonitorState = stateStore.restore()

    /** The clock that the saved state's times refer to. */
    fun nowMillis(): Long = AndroidClock.elapsedRealtimeMillis()

    /** Returns a new enrollment of the child called [name]. */
    fun enrollment(name: String, listener: EnrollmentListener): EnrollmentSession {
        val finder = NearestDistanceFinder(ChiSquareDistance)
        return EnrollmentSession(
            SampleCollector(scanDescriber(), AndroidClock),
            ThresholdCalibrator(finder),
            children.templatesFor(name),
            listener,
        )
    }

    /** Returns a new probe for the parent's recognition test. */
    fun recognitionProbe(): RecognitionProbe {
        val finder = NearestDistanceFinder(ChiSquareDistance)
        val detector = CapabilityFaceDetector(
            HardwareFaceDetector(),
            PlatformFaceDetector(AndroidFaceFinder(logger)),
        )
        val pipeline = PreprocessingPipeline(
            FaceGeometryNormalizer(),
            listOf(GammaCorrector(), HistogramEqualizer()),
        )
        return RecognitionProbe(
            detector,
            pipeline,
            UniformLbpExtractor(),
            FaceQualityGate(),
            children,
            finder,
            ThresholdCalibrator(finder),
        )
    }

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
