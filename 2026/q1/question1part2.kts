
class Heap() {
	private var heapContents = mutableListOf<Pair<Int, Int>>()
	private var lastIndex = -1

	// Pairs are grouped by <Id, Freq>
	public fun InsertPair(item: Pair<Int, Int>) {
		this.lastIndex++
		this.heapContents.add(item)
		
		var curr = this.lastIndex
		var parent = curr / 2
		while (parent >= 0 && (this.heapContents.get(parent).second < this.heapContents.get(curr).second)) {
			var tmp = this.heapContents.get(parent)
			this.heapContents.set(parent, this.heapContents.get(curr))
			this.heapContents.set(curr, tmp)
			curr = parent
			parent = curr / 2
		}
	}

	public fun Pop(): Pair<Int, Int> {
		if (this.lastIndex == -1) {
			return Pair(-1, -1)
		}

		var res = this.heapContents.get(0)
		this.heapContents.set(0, this.heapContents.get(this.lastIndex))
		this.heapContents.set(this.lastIndex, Pair(-1, -1))
		this.lastIndex--

		var i = 0
		while (i <= this.lastIndex) {
			var swap = i
			if ((2 * i <= this.lastIndex) && (this.heapContents.get(swap).second < this.heapContents.get(2*i).second)) {
				swap = 2 * i
			}
			if ((2 * i + 1 <= this.lastIndex) && (this.heapContents.get(swap).second < this.heapContents.get(2*i+1).second)) {
				swap = 2 * i + 1
			}

			if (i != swap) {
				var tmp = this.heapContents.get(i)
				this.heapContents.set(i, this.heapContents.get(swap))
				this.heapContents.set(swap, tmp)
				i = swap
			} else {
				break
			}

		}

		return res
	}
}

fun getInput(): MutableList<Int> {
	var output = mutableListOf<Int>()
	var line = readlnOrNull()
	while (line != null) {
		output.add(line.toInt())
		line = readlnOrNull()
	}
	return output
}

fun main() {
	var input = getInput()

	var m = mutableMapOf<Int, Int>()
	var m_inverse = mutableMapOf<Int, Int>()
	
	// 1. Count the Ids
	for (i in input) {
		if (m.get(i) != null) {
			m.put(i, m.get(i)!! + 1)
		} else {
			m.put(i, 1)
		}
	}

	// 2. Heap 'em 
	var h = Heap()
	for (k in m.keys) {
		// negate the values to maximize the smallest ones
		h.InsertPair(Pair(k, m.get(k)!! * -1))
	}

	// 3. Get the top 3
	var output = 1;
	repeat(3) {
		output *= h.Pop().first
	}
	println(output)

}
main()
