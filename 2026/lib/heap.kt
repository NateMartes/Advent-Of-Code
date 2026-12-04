class Heap() {
	private var heapContents = mutableListOf<Int>()
	private var lastIndex = -1

	public fun Insert(item: Int) {
		this.lastIndex++
		this.heapContents.add(item)
		
		var curr = this.lastIndex
		var parent = curr / 2
		while (parent >= 0 && (this.heapContents.get(parent) < this.heapContents.get(curr))) {
			var tmp = this.heapContents.get(parent)
			this.heapContents.set(parent, this.heapContents.get(curr))
			this.heapContents.set(curr, tmp)
			curr = parent
			parent = curr / 2
		}
	}

	public fun Pop(): Int {
		if (this.lastIndex == -1) {
			return -1
		}

		var res = this.heapContents.get(0)
		this.heapContents.set(0, this.heapContents.get(this.lastIndex))
		this.heapContents.set(this.lastIndex, -1)
		this.lastIndex--

		var i = 0
		while (i <= this.lastIndex) {
			var swap = i
			if ((2 * i <= this.lastIndex) && (this.heapContents.get(swap) < this.heapContents.get(2*i))) {
				swap = 2 * i
			}
			if ((2 * i + 1 <= this.lastIndex) && (this.heapContents.get(swap) < this.heapContents.get(2*i+1))) {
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
