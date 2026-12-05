// You'll need to JAVA_OPTS="-Xss4m" kotlinc -script question3.kts < input.txt
// recursion is pricy

fun buildGrid(g: MutableList<MutableList<Char>>) {
	var line = readlnOrNull()
	while (line != null) {
		var row = mutableListOf<Char>()
		for (i in 0 until line.length) {
			row.add(line[i])
		}
		g.add(row)
		line = readlnOrNull()
	}
}

fun getSquareCount(g: MutableList<MutableList<Char>>): Int {

	fun isInRange(p: Pair<Int, Int>): Boolean {
		return (p.first >= 0 && p.first < g.size) && (p.second >= 0 && p.second < g[p.first].size)
	}
	fun isTree(p: Pair<Int, Int>): Boolean {
		return isInRange(p) && g[p.first][p.second] == '#' // What a weird shape for a tree..
	}
	fun isSame(aPair: Pair<Int, Int>, somePair: Pair<Int, Int>): Boolean {
		return aPair.first == somePair.first && aPair.second == somePair.second
	}

	// Get all trees in a single column, starting from some row
	class TreeFinder(val i: Int, val j: Int): Iterable<Pair<Int, Int>>  {
		override fun iterator(): Iterator<Pair<Int, Int>> = object : Iterator<Pair<Int, Int>> {

			var row = i
			var col = j
			var currValidPair = Pair(-1, -1)

			override fun hasNext(): Boolean {
				var found = false
				while (row < g.size) {
					if (isTree(Pair(row, col))) {
						found = true
						break
					} else {
						row++
					}
				}
				if (found) {
					currValidPair = Pair(row, col)
				}
				return found
			}

			override fun next(): Pair<Int, Int> {
				var res = currValidPair
				row++
				return res
			}
		}
	}

	var seen = mutableMapOf<Pair<Int, Int>, Boolean>()
	fun traverse(startPair: Pair<Int, Int>): Int {
		if (seen.get(startPair) != null) return 0
		if (!(isInRange(startPair))) return 0
		seen.put(startPair, true)

		var output = 0
		if (isTree(startPair)) {
			// For each tree in the column, that are below us
			for (treePair in TreeFinder(startPair.first + 1, startPair.second)) {

				// We are the topleft, and the tree we found is the bottomleft
				var topleft = startPair
				var bottomleft = treePair

				// Now with topleft and bottomleft, we need to see
				// if topright and bottom right exist
				var sideLength = (bottomleft.first - topleft.first) + 1
				var hasTopRight = false
				var hasBottomRight = false
				var expectedTopRightPair = Pair(topleft.first, topleft.second + sideLength - 1)
				var expectedBottomRightPair = Pair(bottomleft.first, bottomleft.second + sideLength - 1)
				if (isInRange(expectedTopRightPair)) {
					hasTopRight = isTree(expectedTopRightPair)
				}
				if (isInRange(expectedBottomRightPair)) {
					hasBottomRight = isTree(expectedBottomRightPair)
				}

				if (hasTopRight && hasBottomRight) {
					// We found one!
					output += 1
				}
			}
		}


		// Check the rest of the grid
		output += traverse(Pair(startPair.first + 1, startPair.second))
		output += traverse(Pair(startPair.first - 1, startPair.second))
		output += traverse(Pair(startPair.first, startPair.second + 1))
		output += traverse(Pair(startPair.first, startPair.second - 1))
		return output
	}

	return traverse(Pair(0, 0))
}
fun main() {

	var grid = mutableListOf<MutableList<Char>>()
	buildGrid(grid)
	println(getSquareCount(grid))
}
main()
