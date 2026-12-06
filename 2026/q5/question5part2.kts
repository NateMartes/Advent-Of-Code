
// An iterator class for getting the first index of a substring until no more substrings exist
class SubStringIterator(val s: String, val t: String): Iterable<Int> {
	override fun iterator(): Iterator<Int> = object : Iterator<Int> {

		var string = s
		var substring = t
		var currIdx = 0
		override fun hasNext(): Boolean {
			currIdx = s.indexOf(t, startIndex = currIdx)
			return currIdx != -1
		}

		override fun next(): Int {
			var tmp = currIdx
			currIdx++
			return tmp
		}
	}
}

// A Microwave for all your needs!
class FancyMicrowave (inputButtons: List<String>) {

	class MicrowaveButton(button: String) {
		
		enum class MicrowaveButtonType {
			CONST, MULTIPY_CONST, DIVIDE_CONST, REPLACE_CONST, OCT_CONST, REMOVE_END
		}

		fun appendConst(s: String): String {
			if (s == "0") {
				return "${value1!!}"
			}
			return "$s${value1!!}"
		}
		fun multiplyConst(s: String): String {
			return "${s.toInt() * value1!!}"
		}
		fun divideConst(s: String): String {
			return "${s.toInt() / value1!!}"
		}
		fun replaceConst(s: String): String {
			var output = ""
			var i = 0
			var value1String = value1!!.toString()
			var value2String = value2!!.toString()
			var substrings = SubStringIterator(s, value1String).iterator()
			while (i < s.length) {
				if (substrings.hasNext()) {
					var j = substrings.next()
					output = "$output${s.slice(i..j-1)}"
					output = "$output${value2String}"
					i = j + value1String.length
				} else {
					output = "$output${s.slice(i..s.length-1)}"
					i = s.length
				}
			}
			return output
		}
		fun convertToOct(s: String): String {
			return "${s.toInt().toString(8)}"
		}
		fun cutEnd(s: String): String {
			if (s == "0") {
				return s
			} else if (s.length == 1) {
				return "0"
			} else {
				return s.slice(0..s.length-2)
			}
		}
		public fun performOperation(s: String): String {
			when (type) {
				MicrowaveButtonType.CONST -> return appendConst(s)
				MicrowaveButtonType.MULTIPY_CONST -> return multiplyConst(s)
				MicrowaveButtonType.DIVIDE_CONST -> return divideConst(s)
				MicrowaveButtonType.REPLACE_CONST -> return replaceConst(s)
				MicrowaveButtonType.OCT_CONST -> return convertToOct(s)
				MicrowaveButtonType.REMOVE_END -> return cutEnd(s)
				else -> throw IllegalStateException("Not a valid type")
			}
		}

		fun parseButton(button: String): Pair<MicrowaveButtonType, Pair<Int?, Int?>> {

			var type = MicrowaveButtonType.CONST
			var value1: String? = null // for CONST, MULTIPY_CONST, and DIVIDE_CONST
			var value2: String? = null // for REPLACE_CONST

			// assume the first char is just a '['
			var i = 1
			// huh, not 'switch (val)' but 'when (val)', kotlin things
			when (button[i]) {
				'*' -> {
					type = MicrowaveButtonType.MULTIPY_CONST
					// The rest is some const, don't forget the last bracket
					value1 = button.slice(i+1..button.length-2)
				}
				'/' -> {
					// basically the same thing as above
					type = MicrowaveButtonType.DIVIDE_CONST
					value1 = button.slice(i+1..button.length-2)
				}
				'o' -> type = MicrowaveButtonType.OCT_CONST
				'b' -> type = MicrowaveButtonType.REMOVE_END
				else -> {
					// Ok either just a const, or a A->B replace
					var minusSignIndex = button.indexOf('-')
					if (minusSignIndex != -1) {
						type = MicrowaveButtonType.REPLACE_CONST
						value1 = button.slice(i..minusSignIndex-1)
						value2 = button.slice(minusSignIndex+2..button.length-2)
					} else {
						type = MicrowaveButtonType.CONST
						value1 = button.slice(i..button.length-2)
					}
				}
			}

			return Pair(type, Pair(value1?.toInt(), value2?.toInt()))
		}

		var type = MicrowaveButtonType.CONST
		var value1: Int? = null
		var value2: Int? = null
		var screenValue: String = "0"
		init {

			var res = parseButton(button)
			type = res.first
			value1 = res.second.first
			value2 = res.second.second
		}
	}

	// We will need permutations too
	class PermutationIterator(val input: MutableList<MicrowaveButton>): Iterable<MutableList<MutableList<MicrowaveButton>>> {
		override fun iterator(): Iterator<MutableList<MutableList<MicrowaveButton>>> = object : Iterator<MutableList<MutableList<MicrowaveButton>>> {

			var seenValues = mutableSetOf<String>()
			fun futile(perm: MutableList<MicrowaveButton>, currentVal: String, nextButton: MicrowaveButton): Boolean {
				
				if (currentVal.length != 4) {
					return false
				}

				val nextPossibleVal = nextButton.performOperation(currentVal)
				if (nextPossibleVal.length > 4) {
					return true
				}

				return false

			}

			fun getPermutations(items: MutableList<MicrowaveButton>): MutableList<MutableList<MicrowaveButton>> {
			    
				var result = mutableListOf<MutableList<MicrowaveButton>>()

			    	fun backtrack(currentVal: String, currentButtons: MutableList<MicrowaveButton>) {
					
					if (currentVal in seenValues) {
						// visited, prune 'em
						return
					}

					if (currentVal.length <= 4) {
						// This val starts a distinct path, we shouldn't need any other permutations
						// to start with this value
						seenValues.add(currentVal)
						result.add(currentButtons.toMutableList())
					}

					for (i in items.indices) {

						// Only CONSTS can start a new permutation
						if ((currentButtons.size == 0 && items[i].type == MicrowaveButton.MicrowaveButtonType.CONST) || (currentButtons.size != 0)) {

							if (futile(currentButtons, currentVal, items[i])) { 
								continue
							}

							var nextVal = items[i].performOperation(currentVal)
							var nextButtons = currentButtons.toMutableList()
							nextButtons.add(items[i])
							backtrack(nextVal, nextButtons)

						} else {
							continue
						}
					}
			    	}

			    	backtrack("0", mutableListOf<MicrowaveButton>())
			    	return result
			}

			var inital = input
			var curr = mutableListOf<MutableList<MicrowaveButton>>()
			var doneOnce = false
			override fun hasNext(): Boolean {
				// A one running iterator?? we are being quite lazy here huh? :(
				if (!(doneOnce)) {
					curr = getPermutations(inital)
					doneOnce = true
				}
				return curr.size != 0
			}

			override fun next(): MutableList<MutableList<MicrowaveButton>> {
				var res = curr.toMutableList()
				curr = mutableListOf<MutableList<MicrowaveButton>>()
				return res
			}
		}
	}


	var buttons = mutableListOf<MicrowaveButton>()
	init {
		for (b in inputButtons) {
			buttons.add(MicrowaveButton(b))
		}
	}

	public fun getAllNumbers(): MutableSet<String> {
		var output = mutableSetOf<String>()
		var permIter = PermutationIterator(buttons).iterator()
		while (permIter.hasNext()) {
			var perms = permIter.next()
			println("Permutations computed.")
			for (p in perms) {
				var num = "0"
				for (button in p) {
					num = button.performOperation(num)
				}
				output.add(num)
			}
		}
		return output
	}
}

fun main() {
	
	var buttons = readln()
	var buttonList = buttons.split(' ')
	var fm = FancyMicrowave(buttonList)
	var nums = fm.getAllNumbers()
	var output = 0
	for (n in nums) {
		output += n.toInt()
	}
	println(output)

}
main()
