package advent.calendar.aoc.solutions.y2023

import advent.calendar.aoc.Solution

class Day22 : Solution<List<Brick>>() {
    override fun parse(lines: List<String>) = lines
        .filter { it.isNotBlank() }
        .map { line ->
            val (a, b) = line.split('~').map { point -> point.split(',').map(String::toInt) }
            Brick(
                minOf(a[0], b[0]), maxOf(a[0], b[0]),
                minOf(a[1], b[1]), maxOf(a[1], b[1]),
                minOf(a[2], b[2]), maxOf(a[2], b[2])
            )
        }

    override fun part1(input: List<Brick>): Int = settle(input).let { stack ->
        stack.bricks.indices.count { brick ->
            stack.above[brick].all { supported -> stack.below[supported].size >= 2 }
        }
    }

    override fun part2(input: List<Brick>): Int {
        val stack = settle(input)
        return stack.bricks.indices.sumOf { removed -> {
            val fallen = mutableSetOf(removed)
            val queue = ArrayDeque<Int>().also { it.add(removed) }
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                stack.above[current].forEach { candidate ->
                    if (candidate !in fallen && stack.below[candidate].all { it in fallen }) {
                        fallen += candidate
                        queue += candidate
                    }
                }
            }
            fallen.size - 1
        }() }
    }

    private fun settle(input: List<Brick>): SettledStack {
        val bricks = input.sortedBy { it.z1 }.map { it.copy() }.toMutableList()
        val below = Array(bricks.size) { mutableSetOf<Int>() }
        val above = Array(bricks.size) { mutableSetOf<Int>() }
        val columns = mutableMapOf<Pair<Int, Int>, Column>()

        bricks.forEachIndexed { index, brick ->
            val footprint = brick.footprint()
            val supportTop = footprint.maxOf { columns[it]?.height ?: 0 }
            val supporters = footprint.mapNotNull { columns[it] }
                .filter { it.height == supportTop }
                .map { it.brick }
                .toSet()

            below[index] += supporters
            supporters.forEach { above[it] += index }
            bricks[index] = brick.copy(z1 = supportTop + 1, z2 = supportTop + brick.height)

            footprint.forEach { columns[it] = Column(bricks[index].z2, index) }
        }

        return SettledStack(bricks, below, above)
    }

    private fun Brick.footprint() = (x1..x2).flatMap { x ->
        (y1..y2).map { y -> x to y }
    }

    private data class SettledStack(
        val bricks: List<Brick>,
        val below: Array<MutableSet<Int>>,
        val above: Array<MutableSet<Int>>
    )

    private data class Column(val height: Int, val brick: Int)
}

data class Brick(
    val x1: Int, val x2: Int,
    val y1: Int, val y2: Int,
    val z1: Int, val z2: Int
) {
    val height get() = z2 - z1 + 1
}
