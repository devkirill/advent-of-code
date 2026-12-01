package advent.calendar.aoc.solutions.y2023

import advent.calendar.aoc.Solution

class Day23 : Solution<List<String>>() {
    private val directions = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)

    override fun parse(lines: List<String>) = lines.filter { it.isNotBlank() }

    override fun part1(input: List<String>): Int {
        val grid = input.toGrid()
        val start = 0 to grid[0].indexOf('.')
        val end = grid.lastIndex to grid.last().indexOf('.')
        val visited = mutableSetOf(start)

        fun search(position: Pair<Int, Int>): Int {
            if (position == end) return 0
            return grid.next(position, slippery = true)
                .filter { visited.add(it) }
                .maxOfOrNull { next ->
                    val result = 1 + search(next)
                    visited.remove(next)
                    result
                } ?: Int.MIN_VALUE
        }

        return search(start)
    }

    override fun part2(input: List<String>): Int {
        val grid = input.toGrid()
        val start = 0 to grid[0].indexOf('.')
        val end = grid.lastIndex to grid.last().indexOf('.')
        val nodes = (grid.indices.flatMap { row ->
            grid[row].indices.mapNotNull { column ->
                val position = row to column
                if (grid[row][column] != '#' &&
                    (position == start || position == end || grid.next(position, false).size != 2)
                ) position else null
            }
        }).withIndex().associate { it.value to it.index }
        val graph = Array(nodes.size) { mutableListOf<Edge>() }

        for ((position, node) in nodes) {
            for (next in grid.next(position, false)) {
                var previous = position
                var current = next
                var distance = 1
                while (current !in nodes) {
                    val following = grid.next(current, false).first { it != previous }
                    previous = current
                    current = following
                    distance++
                }
                graph[node] += Edge(nodes.getValue(current), distance)
            }
        }

        val visited = BooleanArray(nodes.size)
        fun search(node: Int): Int {
            if (node == nodes.getValue(end)) return 0
            visited[node] = true
            val result = graph[node]
                .filterNot { visited[it.to] }
                .maxOfOrNull {  edge -> edge.distance + search(edge.to) }
                ?: Int.MIN_VALUE
            visited[node] = false
            return result
        }

        return search(nodes.getValue(start))
    }

    private fun List<String>.toGrid() = map(String::toCharArray)

    private fun List<CharArray>.next(position: Pair<Int, Int>, slippery: Boolean): List<Pair<Int, Int>> {
        val (row, column) = position
        val allowed = if (slippery) when (this[row][column]) {
            '^' -> listOf(-1 to 0)
            '>' -> listOf(0 to 1)
            'v' -> listOf(1 to 0)
            '<' -> listOf(0 to -1)
            else -> directions
        } else directions
        return allowed.map { (dr, dc) -> row + dr to column + dc }
            .filter { (r, c) -> r in indices && c in this[r].indices && this[r][c] != '#' }
    }

    private data class Edge(val to: Int, val distance: Int)
}
