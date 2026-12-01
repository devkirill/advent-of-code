package advent.calendar.aoc.solutions.y2025

import advent.calendar.aoc.Solution

class Day01 : Solution<List<Rotation>>() {
    override fun parse(lines: List<String>) = lines
        .filter { it.isNotBlank() }
        .map { line -> Rotation(line[0], line.drop(1).toInt()) }

    override fun part1(input: List<Rotation>): Int {
        var position = 50
        var password = 0

        for ((direction, distance) in input) {
            position = move(position, direction, distance)
            if (position == 0) password++
        }

        return password
    }

    override fun part2(input: List<Rotation>): Int {
        var position = 50
        var password = 0

        for ((direction, distance) in input) {
            password += zeroesPassed(position, direction, distance)
            position = move(position, direction, distance)
        }

        return password
    }

    private fun move(position: Int, direction: Char, distance: Int): Int = when (direction) {
        'R' -> (position + distance) % 100
        'L' -> (position - distance).mod(100)
        else -> error("Unknown direction: $direction")
    }

    private fun zeroesPassed(position: Int, direction: Char, distance: Int): Int = when (direction) {
        'R' -> (position + distance) / 100
        'L' -> (distance + (100 - position) % 100) / 100
        else -> error("Unknown direction: $direction")
    }
}

data class Rotation(val direction: Char, val distance: Int)
