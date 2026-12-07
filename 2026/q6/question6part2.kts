// run_dir="$(mktemp -d)"
// {
//   printf '%s\n' '@file:CompilerOpts("-script-templates kotlin.script.templates.standard.ScriptTemplateWithArgs")'
//   cat question6.kts
// } > "$run_dir/question6.kts"
//
// KOTLIN_HOME=/snap/kotlin/current \
//   "$HOME/.sdkman/candidates/kscript/current/bin/kscript" \
//   "$run_dir/question6.kts" < input.txt
@file:DependsOn("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
import kotlinx.coroutines.*

class Edge(val a: Light, val b: Light) {
	override fun toString(): String {
		return "Edge[${a.id} -> ${b.id}]"
	}
}

class Light(val id: Int) {
	var edges = mutableListOf<Edge>()
	public fun addEdge(l: Light) {
		edges.add(Edge(this, l))
	}
	override fun toString(): String {
		var output = "Light["
		for (e in edges) {
			output = "$output\n ${e.toString()}"
		}
		output = "$output]"
		return output
	}
}

class Grid(val rawGrid: MutableList<String>) {

	fun parseRawGrid(rawGrid: MutableList<String>): MutableMap<Int, Light> {
		
		var output = mutableMapOf<Int, Light>()

		for (l in rawGrid) {
			var hypenIndex = l.indexOf('-')
			var tmp = l.slice(0..hypenIndex-1).toInt()
			var lightObj = Light(tmp)
			if (output.get(tmp) != null) {
				lightObj = output[tmp]!!
			}
			output.put(tmp, lightObj)
			var i = hypenIndex + 1

			while (i < l.length) {
				var nextComma = l.indexOf(',', startIndex = i)
				if (nextComma == -1) {
					nextComma = l.length
				}

				var lightId = l.slice(i..nextComma-1).toInt()
				var anotherLight = Light(lightId)
				if (output.get(lightId) != null) {
					anotherLight = output[lightId]!!
				}

				output.put(lightId, anotherLight)
				lightObj.addEdge(anotherLight)
				anotherLight.addEdge(lightObj)
				i = nextComma + 1
			}
		}

		return output
	}

	fun findCorners(): MutableList<Light> {

		var output = mutableListOf<Light>()
		// Since this is a square, nodes with only 2 edges are corners
		for ((id, n) in nodes) {
			if (n.edges.size == 2) {
				output.add(n)
			}
		}
		return output
	}

	var nodes = mutableMapOf<Int, Light>()
	init {
		nodes = parseRawGrid(rawGrid)
	}

	suspend fun findPath(a: Light, b: Light, interiorNodeEdgeCount: Int): List<Light>? = coroutineScope {
		if (a == b) return@coroutineScope listOf(a)

		a.edges.map { it.b }
			.distinct()
			.filter { it != a && (it == b || it.edges.size == interiorNodeEdgeCount) }
			.map { first ->
				async(Dispatchers.Default) {
					findPathFromNeighbor(a, first, b, interiorNodeEdgeCount)
				}
			}
			.awaitAll()
			.filterNotNull()
			.minByOrNull { it.size }
	}

	private fun findPathFromNeighbor(
		start: Light,
		first: Light,
		target: Light,
		interiorNodeEdgeCount: Int
	): List<Light>? {
		val previous = mutableMapOf<Light, Light?>(start to null, first to start)
		val pending = ArrayDeque<Light>()
		pending.addLast(first)

		while (pending.isNotEmpty()) {
			val current = pending.removeFirst()
			if (current == target) {
				return generateSequence(target) { previous[it] }.toList().asReversed()
			}

			for (edge in current.edges) {
				val next = edge.b
				if (next !in previous && (next == target || next.edges.size == interiorNodeEdgeCount)) {
					previous[next] = current
					pending.addLast(next)
				}
			}
		}
		return null
	}

	suspend fun findSomeSide(corners: MutableList<Light>): List<Light> {

		var side = emptyList<Light>()
		var a = corners[0]
		for (i in 1 until corners.size) {
			var possiblePath = findPath(a, corners[i], 3)
			if (possiblePath != null) {
				side = possiblePath
				break
			}
		}

		return side
	}

	fun findCoordinates(
		targetId: Int,
		knownCoordinates: Map<Int, Pair<Int, Int>>
	): Set<Pair<Int, Int>> {
		// Given a target light ID and known coordinates for one or more lights
		//
		// 1. Pick any corner as the provisional origin and run BFS from it
		// 2. Pick a nearest other corner and run BFS from it
		// 3. Use both distances to give each light provisional coordinates
		// 4. Try all eight orientations, using one anchor to set the offset
		// 5. Keep the target coordinates from orientations that match every anchor

		fun distancesFrom(start: Light): Map<Light, Int> {
			var distances = mutableMapOf(start to 0)
			var pending = ArrayDeque<Light>()
			pending.addLast(start)

			while (pending.isNotEmpty()) {
				var current = pending.removeFirst()
				for (edge in current.edges) {
					if (edge.b !in distances) {
						distances[edge.b] = distances.getValue(current) + 1
						pending.addLast(edge.b)
					}
				}
			}
			return distances
		}

		var corners = findCorners()
		var origin = corners.first()
		var fromOrigin = distancesFrom(origin)
		var second = corners.drop(1).minBy { fromOrigin.getValue(it) }
		var width = fromOrigin.getValue(second)
		var fromSecond = distancesFrom(second)

		fun provisional(id: Int): Pair<Int, Int> {
			var light = nodes.getValue(id)
			var a = fromOrigin.getValue(light)
			var b = fromSecond.getValue(light)
			return (a - b + width) / 2 to (a + b - width) / 2
		}

		var target = provisional(targetId)
		var anchors = knownCoordinates.map { (id, coordinates) -> provisional(id) to coordinates }
		var (firstPoint, firstKnown) = anchors.first()
		var candidates = mutableSetOf<Pair<Int, Int>>()

		for (swapAxes in listOf(false, true)) {
			for (xSign in listOf(1, -1)) {
				for (ySign in listOf(1, -1)) {
					fun orient(point: Pair<Int, Int>): Pair<Int, Int> {
						val (x, y) = if (swapAxes) point.second to point.first else point
						return xSign * x to ySign * y
					}

					var (anchorX, anchorY) = orient(firstPoint)
					var offsetX = firstKnown.first - anchorX
					var offsetY = firstKnown.second - anchorY

					fun locate(point: Pair<Int, Int>): Pair<Int, Int> {
						var (x, y) = orient(point)
						return (x + offsetX) to (y + offsetY)
					}

					if (anchors.all { (point, known) -> locate(point) == known }) {
						candidates.add(locate(target))
					}
				}
			}
		}
		return candidates
	}
}

fun main() = runBlocking {

	var rawGrid = mutableListOf<String>()
	var line = readlnOrNull()
	while (line != null) {
		rawGrid.add(line)
		line = readlnOrNull()
	}

	println("Parsing Grid")
	var g = Grid(rawGrid)

	println("Finding Cords for 2026")
	println(g.findCoordinates(2026, mapOf<Int, Pair<Int, Int>>(1 to Pair(47, 30), 2 to Pair(29, 59), 3 to Pair(56, 35))))
}
main()
