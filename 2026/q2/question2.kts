fun main() {
	// Ordered by most greedy
	var charMap = mapOf('r' to 1, 'o' to 2, 'y' to 3, 'g' to 4, 'b' to 5, 'v' to 6)
	var line = readln()
	
	var curr = 'r'
	var output = 0
	for (i in 0 until line.length) {
		var next = line[i]
		var currVal = charMap.get(curr)!!
		var nextVal = charMap.get(next)!!

		var price = nextVal - currVal
		if (price <= 0) {
			// We wen't around the whole buffer
			// so add the size of the buffer
			price += 6
		}
		output += price
		curr = next
	}
	println(output)
}
main()
