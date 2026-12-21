package com.cubyy.timer.scramble

import kotlin.math.hypot
import kotlin.math.abs

/** Round individual stickers and the silhouettes behind them in TNoodle diagrams. */
internal object RoundedStickers {
    private val elements = Regex("""<(rect|path)\b[^>]*>(?:\s*</\1\s*>)?""")
    private val commands = Regex("""[MLZ]|[-+]?(?:\d*\.\d+|\d+\.?\d*)(?:[eE][-+]?\d+)?""")
    private val attributes = Regex("""\s([\w-]+)="([^"]*)"""")
    private const val seam = "#17171b"

    private fun attribute(tag: String, name: String): String? =
        attributes.findAll(tag).firstOrNull { it.groupValues[1] == name }?.groupValues?.get(2)

    private fun setAttribute(tag: String, name: String, value: String): String {
        val match = attributes.findAll(tag).firstOrNull { it.groupValues[1] == name }
        val replacement = """ $name="$value""""
        return if (match != null) tag.replaceRange(match.range, replacement)
        else tag.removeSuffix(">") + replacement + ">"
    }

    private fun opening(tag: String) = tag.substringBefore('>').removeSuffix("/") + ">"
    private fun closed(tag: String) = tag.removeSuffix(">") + "/>"
    private fun colored(tag: String): Boolean {
        val fill = attribute(tag, "fill")?.lowercase() ?: return false
        return fill !in setOf("none", "black", "#000", "#000000")
    }

    private data class Tile(val x: Double, val y: Double, val w: Double, val h: Double) {
        fun touches(other: Tile): Boolean {
            fun near(a: Double, b: Double) = abs(a - b) < 0.001
            return (near(y, other.y) && near(h, other.h) &&
                (near(x + w, other.x) || near(other.x + other.w, x))) ||
                (near(x, other.x) && near(w, other.w) &&
                (near(y + h, other.y) || near(other.y + other.h, y)))
        }
    }

    private fun tile(tag: String): Tile? {
        fun number(name: String) = attribute(tag, name)?.toDoubleOrNull()
        val x = number("x") ?: return null
        val y = number("y") ?: return null
        val w = number("width") ?: return null
        val h = number("height") ?: return null
        return if (w > 0 && h > 0) Tile(x, y, w, h) else null
    }

    private fun rect(t: Tile, radius: Double, fill: String) =
        """<rect x="${t.x}" y="${t.y}" width="${t.w}" height="${t.h}" rx="$radius" ry="$radius" fill="$fill"/>"""

    // Cube stickers share edges within a face, while separate faces have a gap.
    private fun roundCube(svg: String): String {
        val matches = elements.findAll(svg).filter { it.groupValues[1] == "rect" && colored(opening(it.value)) }.toList()
        val tiles = matches.map { tile(opening(it.value)) ?: return svg }
        val visited = BooleanArray(tiles.size)
        val backings = mutableMapOf<Int, String>()
        for (start in tiles.indices) {
            if (visited[start]) continue
            val face = mutableListOf(start)
            visited[start] = true
            var cursor = 0
            while (cursor < face.size) {
                val current = face[cursor++]
                for (i in tiles.indices) {
                    if (!visited[i] && tiles[current].touches(tiles[i])) {
                        visited[i] = true
                        face.add(i)
                    }
                }
            }
            val left = face.minOf { tiles[it].x }
            val top = face.minOf { tiles[it].y }
            val right = face.maxOf { tiles[it].x + tiles[it].w }
            val bottom = face.maxOf { tiles[it].y + tiles[it].h }
            val radius = minOf(tiles[start].w, tiles[start].h) * 0.304
            backings[face.minOrNull()!!] = rect(Tile(left, top, right - left, bottom - top), radius, seam)
        }
        var index = 0
        return elements.replace(svg) { match ->
            val tag = opening(match.value)
            if (match.groupValues[1] != "rect" || !colored(tag)) return@replace match.value
            val i = index++
            val t = tiles[i]
            val inset = minOf(t.w, t.h) * 0.045
            val inner = Tile(t.x + inset, t.y + inset, t.w - 2 * inset, t.h - 2 * inset)
            backings[i].orEmpty() + rect(inner, minOf(t.w, t.h) * 0.2375, attribute(tag, "fill")!!)
        }
    }

    private fun polygon(d: String): List<Pair<Double, Double>>? {
        val tokens = commands.findAll(d).map { it.value }.toList()
        if (tokens.isEmpty() || tokens.first() != "M" || tokens.last() != "Z" ||
            commands.replace(d, "").any { !it.isWhitespace() && it != ',' } ||
            tokens.count { it == "M" } != 1 || tokens.count { it == "Z" } != 1
        ) return null
        val coords = tokens.mapNotNull { it.toDoubleOrNull() }
        if (coords.size !in 6..32 || coords.size % 2 != 0) return null
        val points = coords.chunked(2).map { it[0] to it[1] }.toMutableList()
        if (points.first() == points.last()) points.removeAt(points.lastIndex)
        return points.takeIf { it.size >= 3 }
    }

    private fun roundedPath(points: List<Pair<Double, Double>>, amount: Double): String? {
        if (points.size < 3) return null
        fun distance(a: Pair<Double, Double>, b: Pair<Double, Double>) =
            hypot(a.first - b.first, a.second - b.second)
        val cut = points.indices.minOf { distance(points[it], points[(it + 1) % points.size]) } * amount
        if (cut <= 0) return null
        fun toward(a: Pair<Double, Double>, b: Pair<Double, Double>): Pair<Double, Double> {
            val fraction = minOf(0.3325, cut / distance(a, b))
            return a.first + (b.first - a.first) * fraction to a.second + (b.second - a.second) * fraction
        }
        return buildString {
            points.indices.forEach { i ->
                val p = points[i]
                val before = toward(p, points[(i + points.size - 1) % points.size])
                val after = toward(p, points[(i + 1) % points.size])
                append(if (i == 0) "M " else " L ")
                append("${before.first} ${before.second} Q ${p.first} ${p.second} ${after.first} ${after.second}")
            }
            append(" Z")
        }
    }

    private data class FacePiece(
        val position: Int, val tag: String, val points: List<Pair<Double, Double>>
    )

    private data class Vertex(val x: Long, val y: Long) : Comparable<Vertex> {
        override fun compareTo(other: Vertex): Int = compareValuesBy(this, other, Vertex::x, Vertex::y)
        fun point() = x / 10000.0 to y / 10000.0
    }

    private data class Edge(val a: Vertex, val b: Vertex)

    /** Join adjacent polygons in the same coordinate system to find each face outline. */
    private fun faceBackings(svg: String): Map<Int, String> {
        fun vertex(p: Pair<Double, Double>) = Vertex(
            kotlin.math.round(p.first * 10000).toLong(), kotlin.math.round(p.second * 10000).toLong()
        )
        fun edge(a: Vertex, b: Vertex) = if (a <= b) Edge(a, b) else Edge(b, a)
        val pieces = elements.findAll(svg).mapNotNull { match ->
            val tag = opening(match.value)
            if (match.groupValues[1] != "path" || !colored(tag)) return@mapNotNull null
            val points = attribute(tag, "d")?.let(::polygon) ?: return@mapNotNull null
            FacePiece(match.range.first, tag, points)
        }.toList()
        val parent = IntArray(pieces.size) { it }
        fun root(i: Int): Int {
            var n = i
            while (parent[n] != n) n = parent[n]
            return n
        }
        fun edges(piece: FacePiece): List<Edge> = piece.points.indices.map { i ->
            edge(vertex(piece.points[i]), vertex(piece.points[(i + 1) % piece.points.size]))
        }
        val owners = mutableMapOf<Pair<String, Edge>, Int>()
        pieces.forEachIndexed { index, piece ->
            val transform = attribute(piece.tag, "transform").orEmpty()
            edges(piece).forEach { e ->
                val previous = owners.putIfAbsent(transform to e, index)
                if (previous != null) parent[root(index)] = root(previous)
            }
        }
        val result = mutableMapOf<Int, String>()
        pieces.indices.groupBy(::root).values.filter { it.size > 1 }.forEach { group ->
            val counts = mutableMapOf<Edge, Int>()
            group.forEach { i -> edges(pieces[i]).forEach { e -> counts[e] = (counts[e] ?: 0) + 1 } }
            val boundary = counts.filterValues { it == 1 }.keys
            if (boundary.size < 3) return@forEach
            val neighbors = mutableMapOf<Vertex, MutableList<Vertex>>()
            boundary.forEach { e ->
                neighbors.getOrPut(e.a) { mutableListOf() }.add(e.b)
                neighbors.getOrPut(e.b) { mutableListOf() }.add(e.a)
            }
            if (neighbors.values.any { it.size != 2 }) return@forEach
            val start = neighbors.keys.first()
            val loop = mutableListOf<Vertex>()
            var current = start
            var previous: Vertex? = null
            do {
                loop.add(current)
                val next = neighbors.getValue(current).first { it != previous }
                previous = current
                current = next
            } while (current != start && loop.size <= boundary.size)
            if (current != start || loop.size != boundary.size) return@forEach
            val raw = loop.map { it.point() }
            val simplified = raw.indices.filter { i ->
                val a = raw[(i + raw.size - 1) % raw.size]
                val b = raw[i]
                val c = raw[(i + 1) % raw.size]
                val cross = (b.first - a.first) * (c.second - b.second) -
                    (b.second - a.second) * (c.first - b.first)
                abs(cross) > 0.0001 * hypot(b.first - a.first, b.second - a.second) *
                    hypot(c.first - b.first, c.second - b.second)
            }.map { raw[it] }
            val outline = roundedPath(simplified, 0.171) ?: return@forEach
            val first = group.minByOrNull { pieces[it].position }!!
            var tag = setAttribute(pieces[first].tag, "d", outline)
            tag = setAttribute(tag, "fill", seam)
            tag = setAttribute(tag, "stroke", "none")
            result[pieces[first].position] = closed(tag)
            group.forEach { i -> if (i != first) result[pieces[i].position] = "" }
        }
        return result
    }

    fun apply(svg: String, eventId: String): String {
        if (eventId in setOf("222", "333", "444", "555", "666", "777", "333bf", "444bf",
                "555bf", "333oh", "333fm")) return roundCube(svg)
        val faces = if (eventId in setOf("megaminx", "pyraminx", "skewb", "square1", "fto"))
            faceBackings(svg) else emptyMap()
        return elements.replace(svg) { match ->
            val tag = opening(match.value)
            if (!colored(tag)) return@replace match.value
            if (match.groupValues[1] == "rect") {
                val t = tile(tag) ?: return@replace match.value
                return@replace rect(t, minOf(t.w, t.h) * 0.2375, attribute(tag, "fill")!!)
            }
            val points = attribute(tag, "d")?.let(::polygon) ?: return@replace match.value
            val inner = roundedPath(points, 0.285) ?: return@replace match.value
            val sticker = closed(setAttribute(setAttribute(tag, "d", inner), "stroke", "none"))
            if (faces.containsKey(match.range.first)) return@replace faces.getValue(match.range.first) + sticker
            val outer = roundedPath(points, 0.114) ?: return@replace match.value
            val backing = setAttribute(setAttribute(tag, "d", outer), "fill", seam)
            closed(backing) + sticker
        }
    }
}
