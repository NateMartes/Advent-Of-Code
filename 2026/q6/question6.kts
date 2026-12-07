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

	suspend fun findMiddle(corners: MutableList<Light>): Light {
	
		// Given 4 corners (a, b, c, d) in no specific order
		// 
		// 1. Find a path that is from one corner to another (call them c and d), where each node only has 3 edges (this is a side of the square)
		// 2. Find a path that is like that top but is (a to b)
		// 3. Get the midpoints of each side (call them x and y)
		// 4. Find a path from x and y such that every node in beween has 4 edges AND the length of the path is the side length
		// 5. Take that path and get the midpoint
		// 6. You are done!
		
		var localCorners = corners.toMutableList()

		// Get a side with c and d
		var sideB = findSomeSide(localCorners)

		// Get rid of c and d
		var c = sideB[0]
		var d = sideB[sideB.size - 1]
		localCorners.remove(c)
		localCorners.remove(d)

		// Get the side with a and b
		var sideA = findSomeSide(localCorners)

		// Get midpoints
		var x = sideA[sideA.size / 2]
		var y = sideB[sideB.size / 2]

		// Find the path containing the middle of the grid
		var middlePath = findPath(x, y, 4)
		return middlePath!![sideA.size / 2]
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

	println("Getting corners")
	var corners = g.findCorners()
	println(corners)

	println("Finding Middle")
	var middle = g.findMiddle(corners)
	println(middle.id)
}
main()
