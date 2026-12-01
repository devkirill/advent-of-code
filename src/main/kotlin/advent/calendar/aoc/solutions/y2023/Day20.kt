package advent.calendar.aoc.solutions.y2023

import advent.calendar.aoc.Solution
import java.util.ArrayDeque

class Day20 : Solution<Network>() {
    override fun parse(lines: List<String>): Network {
        val modules = lines.filter { it.isNotBlank() }.associate { line ->
            val (source, destinations) = line.split(" -> ")
            val (type, name) = when {
                source == "broadcaster" -> ModuleType.BROADCASTER to source
                source.startsWith('%') -> ModuleType.FLIP_FLOP to source.drop(1)
                source.startsWith('&') -> ModuleType.CONJUNCTION to source.drop(1)
                else -> error("Unknown module: $source")
            }
            name to Module(name, type, destinations.split(", "))
        }.toMutableMap()

        modules.values.flatMap { it.destinations }
            .filterNot { it in modules }
            .forEach { modules[it] = Module(it, ModuleType.OUTPUT, emptyList()) }

        modules.values.filter { it.type == ModuleType.CONJUNCTION }.forEach { conjunction ->
            conjunction.memory = modules.values
                .filter { conjunction.name in it.destinations }
                .associate { it.name to false }
                .toMutableMap()
        }

        return Network(modules)
    }

    override fun part1(input: Network): Long {
        val network = input.copy()
        var low = 0L
        var high = 0L
        repeat(1000) {
            val counts = network.press()
            low += counts.first
            high += counts.second
        }
        return low * high
    }

    override fun part2(input: Network): Long {
        val network = input.copy()
        val parent = network.modules.values.single { "rx" in it.destinations }
        val sources = network.modules.values
            .filter { parent.name in it.destinations }
            .map { it.name }
            .toSet()
        val firstHigh = mutableMapOf<String, Long>()
        var press = 0L

        while (firstHigh.size < sources.size) {
            press++
            network.press { pulse ->
                if (pulse.to == parent.name && pulse.high && pulse.from in sources) {
                    firstHigh.putIfAbsent(pulse.from, press)
                }
            }
        }

        return firstHigh.values.reduce(::lcm)
    }

    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

    private fun lcm(a: Long, b: Long) = a / gcd(a, b) * b
}

class Network(val modules: MutableMap<String, Module>) {
    fun copy() = Network(modules.mapValues { (_, module) -> module.copy() }.toMutableMap())

    fun press(onPulse: (Pulse) -> Unit = {}): Pair<Long, Long> {
        val queue = ArrayDeque<Pulse>()
        queue.add(Pulse("button", "broadcaster", false))
        var low = 0L
        var high = 0L

        while (queue.isNotEmpty()) {
            val pulse = queue.removeFirst()
            onPulse(pulse)
            if (pulse.high) high++ else low++

            val module = modules[pulse.to] ?: continue
            val output = when (module.type) {
                ModuleType.BROADCASTER -> pulse.high
                ModuleType.FLIP_FLOP -> if (pulse.high) null else {
                    module.on = !module.on
                    module.on
                }
                ModuleType.CONJUNCTION -> {
                    module.memory[pulse.from] = pulse.high
                    !module.memory.values.all { it }
                }
                ModuleType.OUTPUT -> null
            }

            if (output != null) {
                module.destinations.forEach { destination ->
                    queue.add(Pulse(module.name, destination, output))
                }
            }
        }

        return low to high
    }
}

data class Module(
    val name: String,
    val type: ModuleType,
    val destinations: List<String>,
    var on: Boolean = false,
    var memory: MutableMap<String, Boolean> = mutableMapOf()
)

data class Pulse(val from: String, val to: String, val high: Boolean)

enum class ModuleType { BROADCASTER, FLIP_FLOP, CONJUNCTION, OUTPUT }
