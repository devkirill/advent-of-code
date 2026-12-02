package advent.calendar.aoc.solutions.y2026

import advent.calendar.aoc.Solution

class Day02 : Solution<String>() {
    private val colors = "roygbv"

    override fun parse(lines: List<String>) = lines.joinToString("").trim()

    override fun part1(input: String) = input.fold(0 to 0) { (total, current), color ->
        val next = colors.indexOf(color)
        total + distance(current, next) to next
    }.first

    override fun part2(input: String): Int {
        val remaining = colors.associateWith { color -> input.count { it == color } }.toMutableMap()
        var current = 0
        var total = 0

        repeat(input.length) {
            val next = remaining
                .filterValues { it > 0 }
                .keys
                .maxBy { distance(current, colors.indexOf(it)) }
            val nextIndex = colors.indexOf(next)
            total += distance(current, nextIndex)
            current = nextIndex
            remaining[next] = remaining.getValue(next) - 1
        }

        return total
    }

    private fun distance(from: Int, to: Int) = (to - from).mod(colors.length).let { if (it == 0) colors.length else it }
}
