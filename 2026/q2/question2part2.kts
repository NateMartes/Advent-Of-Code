import kotlin.math.abs

fun main() {

	var charMap = mapOf('r' to 1, 'o' to 2, 'y' to 3, 'g' to 4, 'b' to 5, 'v' to 6)
	// Ordered by most greedy (starting with red)
	var chars = listOf<Char>('r', 'v', 'b' , 'g', 'y', 'o')
	var freqs = mutableMapOf<Char, Int>()
	var line = readln()
	for (i in 0 until line.length) {
		if (freqs.get(line[i]) != null) {
			freqs.put(line[i], freqs.get(line[i])!! + 1)
		} else {
			freqs.put(line[i], 1)
		}
	}

	var prev = 'r'
	var output = 0
	for (c in chars) {
		if (freqs.get(c) == null) {
			continue
		}

		// Do the first step, because we might switch waypoint type
		var tmpPrice = charMap.get(c)!! - charMap.get(prev)!!
		if (tmpPrice <= 0) {
			tmpPrice += 6
		}
		println(c)
		println(tmpPrice)
		output += tmpPrice
		if (freqs.get(c) == 1) {
			// Well I guess we only could step once :|
			prev = c
			continue
		}

		// Step the rest of the times
		// We are just going to keep going to the same waypoint type
		// which each time, is a full buffer travel (+6)
		output += (freqs.get(c)!! - 1) * 6
		println((freqs.get(c)!! - 1) * 6)
		prev = c


	}
	println(output)
}
main()
