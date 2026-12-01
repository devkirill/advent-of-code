package advent.calendar.aoc.solutions.y2025

import advent.calendar.aoc.Solution

class Day04 : Solution<List<String>>() {
    override fun parse(lines: List<String>) = lines.filter { it.isNotBlank() }

    override fun part1(input: List<String>) = accessible(input.toGrid()).size

    override fun part2(input: List<String>): Int {
        val grid = input.toGrid()
        var removed = 0

        while (true) {
            val rolls = accessible(grid)
            if (rolls.isEmpty()) return removed
            rolls.forEach { (row, column) -> grid[row][column] = '.' }
            removed += rolls.size
        }
    }

    private fun List<String>.toGrid() = map(String::toCharArray).toTypedArray()

    private fun accessible(grid: Array<CharArray>): List<Pair<Int, Int>> = buildList {
        grid.forEachIndexed { row, line ->
            line.forEachIndexed { column, cell ->
                if (cell == '@' && countAdjacentRolls(grid, row, column) < 4) {
                    add(row to column)
                }
            }
        }
    }

    private fun countAdjacentRolls(grid: Array<CharArray>, row: Int, column: Int): Int =
        (-1..1).sumOf { rowOffset ->
            (-1..1).count { columnOffset ->
                (rowOffset != 0 || columnOffset != 0) &&
                    grid.getOrNull(row + rowOffset)?.getOrNull(column + columnOffset) == '@'
            }
        }
}
