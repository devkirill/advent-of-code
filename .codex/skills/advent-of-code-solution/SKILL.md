---
name: advent-of-code-solution
description: Solve Advent of Code tasks in this Kotlin repository, including both sequential puzzle parts, using the existing input/example framework and the repository's year/day file convention.
metadata:
  short-description: Write Kotlin Advent of Code solutions
---

# Advent of Code solution

Use this skill when the user asks to solve or implement an Advent of Code puzzle in this repository.

## Required output

Create or update exactly:

`src/main/kotlin/advent/calendar/aoc/solutions/y{year}/Day{day as two digits}.kt`

The file must use package `advent.calendar.aoc.solutions.y{year}` and define `class Day{day as two digits} : Solution<T>()`.

## Repository conventions

- Extend `advent.calendar.aoc.Solution<T>`.
- Implement `parse(lines: List<String>)` and `part1(input: T)`.
- Implement `part2(input: T)` for the second part. If the parts need different representations, override `parse2(lines)`; otherwise reuse `parse`.
- `AOC.input(year, day)` and the existing runner obtain and cache the personal input. Do not add a new input downloader or hard-code input in the solution.
- The framework obtains puzzle examples/answers through `AOC.getInputs`; use those facilities rather than copying the statement or examples into production code.
- The package `advent.calendar.aoc.solutions.utils` contains helpers that can simplify parsing, grids, graphs, geometry, and other common operations; inspect and reuse them before adding equivalent code.
- Keep puzzle-specific types and helpers in the day file unless an abstraction is genuinely reusable.

## Workflow

1. Determine the requested year and day, preserving the two-digit day filename (`Day01`, …, `Day25`).
2. Read the puzzle statement and both parts when available. Treat part 2 as a new requirement that may invalidate assumptions or parsing choices from part 1.
3. Use fetched examples to validate parsing and each part before relying on personal input.
4. Implement the simplest correct algorithm that fits the constraints. Avoid embedding the final answer or special-casing personal input.
5. Do not calculate or report the final answer manually as a substitute for execution. Running `AocApplication` is mandatory, with an argument in the format `yyyy-dd`; the application uses the configured session cookie to access the user's input and submit/check the result. Its output reports whether the answer is correct, so use that result as the validation evidence.
6. If solving part 1 unlocks part 2, read the newly available condition and implement part 2 as well. Keep the part 1 solution working; use `parse2` when the second part needs a different parsed representation. Run `AocApplication` again with the same `yyyy-dd` argument so both parts are checked.
7. Do not write tests for individual puzzle solutions. Use the existing example runner and the mandatory `AocApplication yyyy-dd` run for validation instead.
8. The project already provides the session cookie configuration; do not ask the user to paste the cookie into source code or commit it. If the cookie is unavailable or execution cannot reach Advent of Code, report the validation blocker instead of replacing the application run with manual arithmetic.

When modifying an existing day, preserve its public behavior and useful local helpers; refactor only when needed to solve or validate the requested puzzle.
