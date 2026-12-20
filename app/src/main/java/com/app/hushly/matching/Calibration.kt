package com.app.hushly.matching

/** The distance limit worked out from the child's samples, with the numbers behind it. */
internal data class Calibration(val threshold: ChildMatchThreshold, val report: LeaveOneOutReport)