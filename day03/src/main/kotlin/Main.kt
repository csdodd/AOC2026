import java.io.File

// Out-of-bounds reads as ground, so callers never need their own bounds checks.
fun List<String>.tree(r: Int, c: Int): Boolean = getOrNull(r)?.getOrNull(c) == '#'

// Counts squares by their top-left corner: pair each tree with *every* tree to its right in the
// same row (not just the nearest), which fixes the side d, then check the two bottom corners.
fun part1(input: List<String>): Long {
    val grid = input.filter { it.isNotBlank() }.map { it.trim() }
    var count = 0L
    for (r in grid.indices) {
        val row = grid[r]
        for (c in row.indices) {
            if (row[c] != '#') continue
            for (c2 in c + 1 until row.length) {
                if (row[c2] != '#') continue
                val d = c2 - c
                if (grid.tree(r + d, c) && grid.tree(r + d, c2)) count++
            }
        }
    }
    return count
}

// Squares at any rotation. Treat each pair of trees p -> q as one side (dr, dc); turning it 90 degrees
// gives (dc, -dr), so the other corners are p + turn and q + turn. Walking round a square, its four
// side vectors are that one vector turned 0/90/180/270 degrees, and exactly one of them has dr > 0,
// dc <= 0. Keeping only that one counts each square once. O(trees^2) with O(1) grid lookups.
fun part2(input: List<String>): Long {
    val grid = input.filter { it.isNotBlank() }.map { it.trim() }
    val trees = grid.flatMapIndexed { r, row -> row.indices.filter { row[it] == '#' }.map { c -> r to c } }
    var count = 0L
    for ((pr, pc) in trees) {
        for ((qr, qc) in trees) {
            val dr = qr - pr
            val dc = qc - pc
            if (dr <= 0 || dc > 0) continue
            if (grid.tree(pr + dc, pc - dr) && grid.tree(qr + dc, qc - dr)) count++
        }
    }
    return count
}

fun main(args: Array<String>) {
    val file = File(args.firstOrNull() ?: "input.txt")
    val input = file.readLines()
    println("Part 1: ${part1(input)}")
    println("Part 2: ${part2(input)}")
}
