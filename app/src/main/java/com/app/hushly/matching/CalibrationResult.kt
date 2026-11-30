package com.app.hushly.matching

/** Outcome of checking the enrolled samples. Every outcome carries its report. */
internal sealed interface CalibrationResult {

    val report: LeaveOneOutReport

    /** The samples separate the two people well enough. Use [thresholds] from now on. */
    data class Accepted(
        val thresholds: MatchThresholds,
        override val report: LeaveOneOutReport,
    ) : CalibrationResult

    /** The two people are too hard to tell apart. Enrollment must be repeated. */
    data class Rejected(override val report: LeaveOneOutReport) : CalibrationResult
}