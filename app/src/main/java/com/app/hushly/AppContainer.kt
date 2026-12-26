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
import com.app.hushly.storage.templates.EncryptedTemplateRepository
import com.app.hushly.storage.templates.TemplateRepository

/** Creates and connects the objects of the app. */
internal class AppContainer(private val context: Context) {

    /** Whether monitoring was started and has not ended. Used on the main thread only. */
    var isMonitoring = false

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
    val templates: TemplateRepository = EncryptedTemplateRepository(blobs, cipher, logger)
    private val stateStore = EncryptedMonitorStateStore(blobs, cipher, logger)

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
            frameSource(),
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
        return ChildFrameJudge(describer(), templates, finder, ThresholdCalibrator(finder))
    }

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

    private fun frameSource(): FrameSource {
        val manager = context.getSystemService(CameraManager::class.java)
        val displays = context.getSystemService(DisplayManager::class.java)
        return Camera2FrameSource(
            manager,
            FrontCameraLocator(manager, logger),
            DisplayManagerRotationProvider(displays),
            AndroidClock,
            logger,
        )
    }
}
