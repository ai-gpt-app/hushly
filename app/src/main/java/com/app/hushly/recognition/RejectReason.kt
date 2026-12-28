package com.app.hushly.recognition

/** Why a frame could not be used. */
internal enum class RejectReason {
    NoFace,
    MultipleFaces,
    FaceUnusable,
    TooDark,
    TooBright,
    LowContrast,
    Blurry,
}
