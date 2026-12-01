package advent.calendar.aoc.solutions.y2026

import advent.calendar.aoc.Solution

class Day01 : Solution<List<Long>>() {
    override fun parse(lines: List<String>) = lines
        .filter { it.isNotBlank() }
        .map { it.trim().toLong() }

    override fun part1(input: List<Long>) = input
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<Long, Int>> { it.value }.thenBy { it.key })
        .take(3)
        .fold(1L) { result, (id, _) -> result * id }

    override fun part2(input: List<Long>) = input
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareBy<Map.Entry<Long, Int>> { it.value }.thenBy { it.key })
        .take(3)
        .fold(1L) { result, (id, _) -> result * id }
}
