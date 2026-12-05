// run_dir="$(mktemp -d)"
// {
//   printf '%s\n' '@file:CompilerOpts("-script-templates kotlin.script.templates.standard.ScriptTemplateWithArgs")'
//   cat question3part2.kts
// } > "$run_dir/question3part2.kts"
//
// KOTLIN_HOME=/snap/kotlin/current \
//   "$HOME/.sdkman/candidates/kscript/current/bin/kscript" \
//   "$run_dir/question3part2.kts" < input.txt

// You'll need to JAVA_OPTS="-Xss4m" kotlinc -script question3.kts < input.txt
// recursion is pricy


// Yep... already into parallel code on Day 3...
@file:DependsOn("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

fun buildGrid(g: MutableList<MutableList<Pair<Char, Pair<Int, Int>>>>) {
	var line = readlnOrNull()
	var lineCount = 0
	while (line != null) {
		var row = mutableListOf<Pair<Char, Pair<Int, Int>>>()
		for (i in 0 until line.length) {
			row.add(Pair(line[i], Pair(lineCount, i)))
		}
		g.add(row)
		line = readlnOrNull()
		lineCount++
	}
}

data class MutablePair<A, B>(var first: A, var second: B)

fun subGrid(g: MutableList<MutableList<Pair<Char, Pair<Int, Int>>>>, nStart: Int, nEnd: Int, mStart: Int, mEnd: Int): MutableList<MutableList<Pair<Char, Pair<Int, Int>>>> {
	
	var output = mutableListOf<MutableList<Pair<Char, Pair<Int, Int>>>>()
	for (i in nStart until nEnd) {

		var line = mutableListOf<Pair<Char, Pair<Int, Int>>>()
		for (j in mStart until mEnd) {
			line.add(g[i][j])
		}
		output.add(line)
	}
	return output
}

fun pairsHaveSameValue(l: MutableList<MutablePair<Int, Int>>, g: MutableList<MutableList<Pair<Char, Pair<Int, Int>>>>): Boolean {
	var inital: MutablePair<Int, Int>? = null
	for (p in l) {
		if (inital == null) {
			inital = p
		} else {
			var initalVal = g[inital.first][inital.second].first
			var otherVal = g[p.first][p.second].first
			if (initalVal != otherVal) {
				return false
			}
		}
	}
	return true
}

// I don't like global sets...
val seen = ConcurrentHashMap.newKeySet<List<Pair<Int, Int>>>()
val seenGrids = ConcurrentHashMap.newKeySet<Pair<Pair<Int, Int>, Pair<Int, Int>>>()
fun addToSeen(l: MutableList<MutablePair<Int, Int>>, g: MutableList<MutableList<Pair<Char, Pair<Int, Int>>>>): Boolean {
	// since subGrid returns a new grid, we need to keep track of the orignal roots
	var rootIndexes = mutableListOf<Pair<Int, Int>>()
	for (p in l) {
		var rootIdx = g[p.first][p.second].second
		rootIndexes.add(rootIdx)
	}

	var rootIndexesSorted = rootIndexes.sortedWith(
		compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second }
	)
	return seen.add(rootIndexesSorted)
}

suspend fun getSquareCount(g: MutableList<MutableList<Pair<Char, Pair<Int, Int>>>>, depth: Int, output: AtomicInteger): Unit = coroutineScope {

	// make 4 pointers to each of the corners
	// check for any rotated squares on the edges
	// For each one, increment the count.
	// Once the edges are about to go out of bounds, 
	// reset the pointers and move them in.
	// Do this until the topleft pointers and bottomright overlap
	if (g.size < 2 || g[0].size < 2) {
		return@coroutineScope
	}

	var shift = 0
	
	var topleft = MutablePair(0, 0)
	var topright = MutablePair(0, g[0].size - 1)
	var bottomleft = MutablePair(g.size - 1, 0)
	var bottomright = MutablePair(g.size - 1, g[0].size - 1)

	while (g.size == g[0].size && topleft.first < bottomright.first) {
		// Avoid the last index b/c that would just be the first state
		while (topleft.second < g[0].size - 1) {
			if (g[topleft.first][topleft.second].first == '#') {
				var tmpList = mutableListOf<MutablePair<Int, Int>>(topleft, topright, bottomleft, bottomright)
				if (pairsHaveSameValue(tmpList, g) && addToSeen(tmpList, g)) {
					output.incrementAndGet()
				}
			}

			topleft.second++
			topright.first++
			bottomleft.first--
			bottomright.second--
		}

		shift++
		topleft = MutablePair(0 + shift, 0 + shift)
		topright = MutablePair(0 + shift, g.size - 1 - shift)
		bottomleft = MutablePair(g.size - 1 - shift, 0 + shift)
		bottomright = MutablePair(g.size - 1 - shift, g.size - 1 - shift)
	}

	// Now, subdivide the grids and get the rest of the squares
	var newN = g.size - 1
	var newM = g[0].size - 1

	// Lets not go to visited grids again
	suspend fun visitSubGrid(nStart: Int, nEnd: Int, mStart: Int, mEnd: Int) {
		val topLeft = g[nStart][mStart].second
		val bottomRight = g[nEnd - 1][mEnd - 1].second
		if (seenGrids.add(topLeft to bottomRight)) {
			getSquareCount(subGrid(g, nStart, nEnd, mStart, mEnd), depth + 1, output)
		}
	}

	if (depth < 4) {
		launch(Dispatchers.Default) { visitSubGrid(0, newN, 0, newM) }
		launch(Dispatchers.Default) { visitSubGrid(1, newN + 1, 0, newM) }
		launch(Dispatchers.Default) { visitSubGrid(0, newN, 1, newM + 1) }
		launch(Dispatchers.Default) { visitSubGrid(1, newN + 1, 1, newM + 1) }
    	} else {
		visitSubGrid(0, newN, 0, newM)
		visitSubGrid(1, newN + 1, 0, newM)
		visitSubGrid(0, newN, 1, newM + 1)
		visitSubGrid(1, newN + 1, 1, newM + 1)
	}
}

fun main() {

	var grid = mutableListOf<MutableList<Pair<Char, Pair<Int, Int>>>>()
	buildGrid(grid)
	
	var output = AtomicInteger(0)
	runBlocking { getSquareCount(grid, 0, output) }
	println(output)
}
main()

