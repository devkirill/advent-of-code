package advent.calendar.aoc

import org.reflections.Reflections

//@SpringBootApplication
//class AocApplication

fun main(args: Array<String>) {
//	runApplication<AocApplication>(*args)

	val reflections = Reflections("${AOC::class.java.packageName}.solutions")
	val solutions = reflections.getSubTypesOf(Solution::class.java).map {
		val ctor = it.getConstructor()
		ctor.newInstance()
	}.filterByArgument(args)
	Testing(solutions).init()
}

private fun List<Solution<*>>.filterByArgument(args: Array<String>): List<Solution<*>> {
	if (args.isEmpty()) return this
	if (args.size != 1) {
		throw IllegalArgumentException("Expected an optional argument in format YYYY or YYYY-DD")
	}

	val match = Regex("(\\d{4})(?:-(\\d{2}))?").matchEntire(args[0])
		?: throw IllegalArgumentException("Expected an argument in format YYYY or YYYY-DD, got '${args[0]}'")
	val year = match.groupValues[1].toInt()
	val day = match.groupValues[2].takeIf { it.isNotEmpty() }?.toInt()

	return filter { it.year == year && (day == null || it.day == day) }
}
