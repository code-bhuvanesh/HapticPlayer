package com.bhuvanesh.hapticplayer.utils

import com.google.gson.annotations.SerializedName

data class AhapPattern(
    @SerializedName("Pattern")
    val patternEvents: List<EventWrapper>,
    @SerializedName("Version")
    val version: Int? = null,
    @SerializedName("Metadata")
    val metadata: Map<String, Any>? = null,
    @SerializedName("ParameterCurves")
    val parameterCurves: Map<String, Any>? = null
)

data class EventWrapper(@SerializedName("Event") val event: HapticEvent?)

data class HapticEvent(
    @SerializedName("Time") val time: Double,
    @SerializedName("EventType") val eventType: String,
    @SerializedName("EventDuration") val eventDuration: Double,
    @SerializedName("EventParameters") val eventParameters: List<EventParameter>
)

data class EventParameter(
    @SerializedName("ParameterID") val parameterID: String,
    @SerializedName("ParameterValue") val parameterValue: Double
)
