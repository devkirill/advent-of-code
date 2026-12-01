package advent.calendar.aoc.solutions.y2025

import advent.calendar.aoc.Solution

class Day05 : Solution<Database>() {
    override fun parse(lines: List<String>): Database {
        val separator = lines.indexOfFirst { it.isBlank() }
        val rangeLines = if (separator == -1) lines else lines.take(separator)
        val idLines = if (separator == -1) emptyList() else lines.drop(separator + 1)

        return Database(
            ranges = rangeLines.map { line ->
                val (start, end) = line.split('-').map(String::toLong)
                Range(start, end)
            },
            available = idLines.filter { it.isNotBlank() }.map(String::toLong)
        )
    }

    override fun part1(input: Database) = input.available.count { id ->
        input.ranges.any { id in it }
    }

    override fun part2(input: Database): Long {
        val merged = input.ranges
            .sortedBy { it.start }
            .fold(mutableListOf<Range>()) { result, range ->
                val previous = result.lastOrNull()
                if (previous != null && range.start <= previous.end + 1) {
                    result[result.lastIndex] = Range(previous.start, maxOf(previous.end, range.end))
                } else {
                    result += range
                }
                result
            }

        return merged.sumOf { it.end - it.start + 1 }
    }
}

data class Database(
    val ranges: List<Range>,
    val available: List<Long>
)

data class Range(val start: Long, val end: Long) {
    operator fun contains(value: Long) = value in start..end
}
