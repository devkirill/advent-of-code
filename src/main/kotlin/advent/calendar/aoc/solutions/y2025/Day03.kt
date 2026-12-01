package advent.calendar.aoc.solutions.y2025

import advent.calendar.aoc.Solution

class Day03 : Solution<List<String>>() {
    override fun parse(lines: List<String>) = lines.filter { it.isNotBlank() }

    override fun part1(input: List<String>) = input.sumOf { it.maxJoltage(2) }

    override fun part2(input: List<String>) = input.sumOf { it.maxJoltage(12) }

    private fun String.maxJoltage(length: Int): Long {
        val selected = StringBuilder(length)
        var start = 0

        repeat(length) { position ->
            val remaining = length - position
            val end = this.length - remaining
            val index = (start..end).maxBy { this[it] }
            selected.append(this[index])
            start = index + 1
        }

        return selected.toString().toLong()
    }
}
