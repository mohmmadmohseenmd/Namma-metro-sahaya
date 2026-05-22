package com.nammametro.sahaya.core.util

object Routes {
    const val HOME = "home"
    const val FARE_SUMMARY = "fare_summary/{fromId}/{toId}"
    const val VISUAL_GUIDE = "visual_guide/{fromId}/{toId}"
    const val INTERCHANGE = "interchange/{stationId}"
    const val EXIT_FINDER = "exit_finder/{stationId}"
    const val SETTINGS = "settings"

    fun fareSummary(fromId: String, toId: String) = "fare_summary/$fromId/$toId"
    fun visualGuide(fromId: String, toId: String) = "visual_guide/$fromId/$toId"
    fun interchange(stationId: String) = "interchange/$stationId"
    fun exitFinder(stationId: String) = "exit_finder/$stationId"
}
