package com.app.hushly.camera

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.media.ImageReader
import android.os.HandlerThread

/**
 * Owns the camera objects of one run and releases them exactly once, in the right order:
 * session, device, reader, thread. Anything that arrives after the release is closed at once,
 * so a late callback can never leave the camera open. Safe to use from several threads.
 */
internal class CameraResources(private val thread: HandlerThread) {

    private val lock = Any()
    private var isReleased = false
    private var reader: ImageReader? = null
    private var device: CameraDevice? = null
    private var session: CameraCaptureSession? = null

    /** True until [release] is called. */
    val isActive: Boolean
        get() = synchronized(lock) { !isReleased }

    /** Takes over [reader]. Returns false, after closing it, if already released. */
    fun addReader(reader: ImageReader): Boolean = adopt(reader::close) { this.reader = reader }

    /** Takes over [device]. Returns false, after closing it, if already released. */
    fun addDevice(device: CameraDevice): Boolean = adopt(device::close) { this.device = device }

    /** Takes over [session]. Returns false, after closing it, if already released. */
    fun addSession(session: CameraCaptureSession): Boolean =
        adopt(session::close) { this.session = session }

    /** Releases everything. Returns true only for the call that did it, false for later calls. */
    fun release(): Boolean {
        val held = takeAll() ?: return false
        held.session?.close()
        held.device?.close()
        held.reader?.close()
        thread.quitSafely()
        return true
    }

    private fun adopt(closeNow: () -> Unit, store: () -> Unit): Boolean {
        val isAccepted = synchronized(lock) {
            if (!isReleased) store()
            !isReleased
        }
        if (!isAccepted) closeNow()
        return isAccepted
    }

    private fun takeAll(): Held? = synchronized(lock) {
        if (isReleased) return null
        isReleased = true
        Held(session, device, reader)
    }

    private class Held(
        val session: CameraCaptureSession?,
        val device: CameraDevice?,
        val reader: ImageReader?,
    )
}