package advent.calendar.aoc.solutions.y2023

import advent.calendar.aoc.Solution

class Day25 : Solution<Graph>() {
    override fun parse(lines: List<String>): Graph {
        val edges = buildSet {
            lines.filter { it.isNotBlank() }.forEach { line ->
                val (source, destinations) = line.split(": ")
                destinations.split(' ').forEach { destination ->
                    add(setOf(source, destination))
                }
            }
        }
        return Graph(edges)
    }

    override fun part1(input: Graph): Int {
        val names = input.edges.flatten().distinct()
        val index = names.withIndex().associate { it.value to it.index }
        val weights = Array(names.size) { IntArray(names.size) }
        input.edges.forEach { edge ->
            val (a, b) = edge.toList()
            val i = index.getValue(a)
            val j = index.getValue(b)
            weights[i][j]++
            weights[j][i]++
        }

        val groups = Array(names.size) { mutableSetOf(it) }
        val active = names.indices.toMutableList()
        var bestCut = Int.MAX_VALUE
        var bestGroup = emptySet<Int>()

        while (active.size > 1) {
            val added = BooleanArray(names.size)
            val connection = IntArray(names.size)
            var previous = -1
            var last = -1

            repeat(active.size) {
                val next = active.filterNot { added[it] }.maxBy { connection[it] }
                previous = last
                last = next
                added[next] = true
                active.forEach { vertex ->
                    if (!added[vertex]) connection[vertex] += weights[next][vertex]
                }
            }

            if (connection[last] < bestCut) {
                bestCut = connection[last]
                bestGroup = groups[last].toSet()
            }

            active.filter { it != previous && it != last }.forEach { vertex ->
                weights[previous][vertex] += weights[last][vertex]
                weights[vertex][previous] = weights[previous][vertex]
            }
            groups[previous] += groups[last]
            active.remove(last)
        }

        return bestGroup.size * (names.size - bestGroup.size)
    }
}

data class Graph(val edges: Set<Set<String>>)
