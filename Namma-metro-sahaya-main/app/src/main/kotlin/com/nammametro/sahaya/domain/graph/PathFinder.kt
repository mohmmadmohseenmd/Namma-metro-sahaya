package com.nammametro.sahaya.domain.graph

import com.nammametro.sahaya.domain.model.Edge
import com.nammametro.sahaya.domain.model.PathResult
import com.nammametro.sahaya.domain.model.Station
import java.util.PriorityQueue
import javax.inject.Inject

class PathFinder @Inject constructor() {

    fun findShortestPath(
        graph: Map<String, List<Edge>>,
        stationMap: Map<String, Station>,
        from: String,
        to: String
    ): PathResult? {
        if (from == to) return null
        if (!stationMap.containsKey(from) || !stationMap.containsKey(to)) return null

        val dist = mutableMapOf<String, Int>().withDefault { Int.MAX_VALUE }
        val prev = mutableMapOf<String, String?>()
        val edgeCost = mutableMapOf<String, Int>() // fare accumulator
        dist[from] = 0
        edgeCost[from] = 0

        val pq = PriorityQueue<Pair<Int, String>>(compareBy { it.first })
        pq.add(0 to from)

        while (pq.isNotEmpty()) {
            val (d, u) = pq.poll() ?: break
            if (d > dist.getValue(u)) continue
            if (u == to) break
            graph[u]?.forEach { edge ->
                val newDist = dist.getValue(u) + edge.travelTimeSeconds
                if (newDist < dist.getValue(edge.toId)) {
                    dist[edge.toId] = newDist
                    edgeCost[edge.toId] = edgeCost.getValue(u) + edge.fareRupees
                    prev[edge.toId] = u
                    pq.add(newDist to edge.toId)
                }
            }
        }

        if (!prev.containsKey(to) && from != to) return null

        val path = mutableListOf<String>()
        var cur: String? = to
        while (cur != null) {
            path.add(0, cur)
            cur = prev[cur]
        }
        if (path.first() != from) return null

        val stations = path.mapNotNull { stationMap[it] }
        val interchangeStations = stations.filter { it.isInterchange }

        return PathResult(
            stations = stations,
            totalTimeSeconds = dist.getValue(to),
            totalFareRupees = edgeCost.getValue(to),
            hasInterchange = interchangeStations.isNotEmpty(),
            interchangeStations = interchangeStations
        )
    }
}
