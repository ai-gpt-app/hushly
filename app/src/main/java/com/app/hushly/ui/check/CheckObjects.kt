package com.app.hushly.ui.check

import android.content.Context
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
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
import com.app.hushly.enrollment.EnrollmentListener
import com.app.hushly.enrollment.EnrollmentSession
import com.app.hushly.enrollment.SampleCollector
import com.app.hushly.features.UniformLbpExtractor
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.matching.ChiSquareDistance
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.preprocessing.FaceGeometryNormalizer
import com.app.hushly.preprocessing.GammaCorrector
import com.app.hushly.preprocessing.HistogramEqualizer
import com.app.hushly.preprocessing.PreprocessingPipeline
import com.app.hushly.recognition.FaceDescriber
import com.app.hushly.recognition.FaceQualityGate
import com.app.hushly.storage.blob.FileBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.KeystoreSecretKeyProvider
import com.app.hushly.storage.templates.EncryptedTemplateRepository
import com.app.hushly.storage.templates.TemplateRepository

/** TEMPORARY. Creates the objects of the check screen, until AppContainer exists. */
internal class CheckObjects(private val context: Context) {

    private val detector = CapabilityFaceDetector(
        HardwareFaceDetector(),
        PlatformFaceDetector(AndroidFaceFinder(NoOpLogger)),
    )
    private val pipeline = PreprocessingPipeline(
        FaceGeometryNormalizer(),
        listOf(GammaCorrector(), HistogramEqualizer()),
    )
    private val describer =
        FaceDescriber(detector, pipeline, UniformLbpExtractor(), FaceQualityGate())
    private val finder = NearestDistanceFinder(ChiSquareDistance)
    private val calibrator = ThresholdCalibrator(finder)

    val repository: TemplateRepository = createRepository()

    val snapshots =
        CheckSnapshotBuilder(detector, pipeline, describer, repository, finder, calibrator)

    fun enrollment(listener: EnrollmentListener): EnrollmentSession = EnrollmentSession(
        SampleCollector(describer, AndroidClock),
        calibrator,
        repository,
        listener,
    )

    fun frameSource(): FrameSource {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val displays = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        return Camera2FrameSource(
            manager,
            FrontCameraLocator(manager, NoOpLogger),
            DisplayManagerRotationProvider(displays),
            AndroidClock,
            NoOpLogger,
            frameIntervalMillis = 0L,
        )
    }

    private fun createRepository() = EncryptedTemplateRepository(
        FileBlobStorage(context.filesDir, NoOpLogger),
        AesGcmBlobCipher(
            KeystoreSecretKeyProvider(Config.KEYSTORE_KEY_ALIAS, NoOpLogger),
            NoOpLogger,
        ),
        NoOpLogger,
    )
}
