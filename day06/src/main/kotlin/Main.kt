import java.io.File

// "5-7,6,2": light 5 is wired to 7, 6 and 2. Wires are undirected and may be listed from either end,
// so each one is added both ways.
fun parseWires(input: List<String>): Map<String, Set<String>> {
    val wires = mutableMapOf<String, MutableSet<String>>()
    for (line in input.map { it.trim() }.filter { it.isNotEmpty() }) {
        val (light, rest) = line.split("-", limit = 2)
        for (other in rest.split(",").map { it.trim() }.filter { it.isNotEmpty() }) {
            wires.getOrPut(light) { mutableSetOf() } += other
            wires.getOrPut(other) { mutableSetOf() } += light
        }
    }
    return wires
}

// Steps from start to every light, searching outward one ring at a time.
fun distancesFrom(wires: Map<String, Set<String>>, start: String): Map<String, Int> {
    val dist = mutableMapOf(start to 0)
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val x = queue.removeFirst()
        for (y in wires.getValue(x)) {
            if (y !in dist) {
                dist[y] = dist.getValue(x) + 1
                queue.addLast(y)
            }
        }
    }
    return dist
}

// Positions aren't given, only wiring. Corners are the only lights with 2 wires, and on an n x n grid
// the light at (r, c) is r + c steps from the top-left corner, so only the middle light is exactly
// n - 1 steps from all four corners. Four searches: O(lights).
fun middleLight(input: List<String>): String {
    val wires = parseWires(input)
    val n = Math.round(Math.sqrt(wires.size.toDouble())).toInt()
    require(n * n == wires.size && n % 2 == 1) { "Expected an odd square grid, got ${wires.size} lights" }
    if (n == 1) return wires.keys.single()
    val corners = wires.filterValues { it.size == 2 }.keys
    require(corners.size == 4) { "Expected 4 corners (lights with 2 wires), found ${corners.size}" }
    val fromCorners = corners.map { distancesFrom(wires, it) }
    return wires.keys.single { light -> fromCorners.all { it[light] == n - 1 } }
}

fun part1(input: List<String>): Long = middleLight(input).toLong()

typealias Point = Pair<Int, Int>

// Rebuilds every light's (row, col) from wiring alone, correct up to rotation, mirroring and shift.
// With corner A at (0, 0) and corner B along the same edge: dA = r + c and dB = r + (n-1-c), so
// two searches pin down every light.
fun layout(wires: Map<String, Set<String>>): Map<String, Point> {
    val n = Math.round(Math.sqrt(wires.size.toDouble())).toInt()
    require(n * n == wires.size && n >= 2) { "Expected a square grid, got ${wires.size} lights" }
    val corners = wires.filterValues { it.size == 2 }.keys
    require(corners.size == 4) { "Expected 4 corners (lights with 2 wires), found ${corners.size}" }
    val a = corners.first()
    val fromA = distancesFrom(wires, a)
    val b = corners.first { fromA[it] == n - 1 }
    val fromB = distancesFrom(wires, b)
    return wires.keys.associateWith { light ->
        val dA = fromA.getValue(light)
        val dB = fromB.getValue(light)
        (dA + dB - (n - 1)) / 2 to (dA - dB + (n - 1)) / 2
    }
}

// The 8 ways to rotate or mirror a square: swap the axes or not, then negate either or both.
val ORIENTATIONS: List<(Point) -> Point> =
    listOf(false, true).flatMap { swap ->
        listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1).map { (sx, sy) ->
            { (u, v): Point -> if (swap) sx * v to sy * u else sx * u to sy * v }
        }
    }

// Tries each orientation, shifts it so the first anchor lands in place, and keeps it only if every
// other anchor lands in place too. Three anchors not on one line leave exactly one fit; anything
// else is an error rather than a guess.
fun locate(input: List<String>, anchors: Map<String, Point>, target: String): Point {
    val local = layout(parseWires(input))
    val (firstId, firstWorld) = anchors.entries.first()
    val fits = ORIENTATIONS.mapNotNull { turn ->
        val (fx, fy) = turn(local.getValue(firstId))
        val shift = firstWorld.first - fx to firstWorld.second - fy
        val place = { p: Point -> turn(p).let { (x, y) -> x + shift.first to y + shift.second } }
        place.takeIf { anchors.all { (id, world) -> place(local.getValue(id)) == world } }
    }
    require(fits.size == 1) { "Expected exactly one orientation to fit the anchors, found ${fits.size}" }
    return fits.single()(local.getValue(target))
}

val ANCHORS: Map<String, Point> = mapOf("1" to (47 to 30), "2" to (29 to 59), "3" to (56 to 35))

fun part2(input: List<String>): String = locate(input, ANCHORS, "2026").let { (x, y) -> "$x,$y" }

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
