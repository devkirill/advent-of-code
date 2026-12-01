package advent.calendar.aoc.solutions.y2025

import advent.calendar.aoc.Solution
import java.math.BigInteger

class Day02 : Solution<List<IdRange>>() {
    override fun parse(lines: List<String>) = lines
        .joinToString("")
        .split(',')
        .filter { it.isNotBlank() }
        .map { value ->
            val (start, end) = value.split('-').map(::BigInteger)
            IdRange(start, end)
        }

    override fun part1(input: List<IdRange>) = invalidIds(input, exactRepeats = 2).sumOf { it }

    override fun part2(input: List<IdRange>) = invalidIds(input, exactRepeats = null).sumOf { it }

    private fun invalidIds(ranges: List<IdRange>, exactRepeats: Int?): Set<BigInteger> = buildSet {
        ranges.forEach { range ->
            val maxDigits = range.end.toString().length
            for (unitLength in 1..maxDigits / 2) {
                val repeats = if (exactRepeats != null) {
                    listOf(exactRepeats)
                } else {
                    (2..maxDigits / unitLength).toList()
                }

                repeats.forEach { repeatCount ->
                    val repeatFactor = (0 until repeatCount).fold(BigInteger.ZERO) { factor, _ ->
                        factor * BigInteger.TEN.pow(unitLength) + BigInteger.ONE
                    }
                    val first = ceilDivide(range.start, repeatFactor)
                    val last = range.end.divide(repeatFactor)

                    var prefix = first
                    while (prefix <= last) {
                        val text = prefix.toString()
                        if (text.length == unitLength) {
                            val candidate = prefix * repeatFactor
                            if (candidate in range.start..range.end) add(candidate)
                        }
                        prefix += BigInteger.ONE
                    }
                }
            }
        }
    }

    private fun ceilDivide(value: BigInteger, divisor: BigInteger): BigInteger =
        value.add(divisor).subtract(BigInteger.ONE).divide(divisor)
}

data class IdRange(val start: BigInteger, val end: BigInteger)
