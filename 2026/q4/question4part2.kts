
// rgbrgbr
// 
// rgb
//
// rgbrgbr
//
//

import kotlin.math.min

// Spotty b/c of the ?'s
fun isSpottySubString(barcode: String, otherBarcode: String): Boolean {

	// ? <-> ? are the same
	// ? <-> n where n is some char will always match
	// m <-> n where n != m will not match
	
	var n = min(barcode.length, otherBarcode.length)
	for (i in 0 until n) {
		var char = barcode[i]
		var otherChar = otherBarcode[i]
		if (char != otherChar) {
			if (char == '?' || otherChar == '?') {
				continue
			}
			return false
		} else {
			continue
		}
	}
	return true
}

fun chunkString(s: String, subStringLength: Int): List<String> {

	var output = mutableListOf<String>()
	var i = 0
	var j = 0
	while (j < s.length) {
		while (((j - i + 1) < subStringLength) && j < s.length) {
			j++
		}
		if (j == s.length) {
			j--
		}
		output.add(s.slice(i..j))
		i = ++j

	}
	return output.toList()
}

fun getMinInstructionsCount(barcode: String): Int {

	var output = 1
	while (output < barcode.length) {
		var valid = true
		var tmpMap = mutableMapOf<Int, Char>()
		for (i in 0 until barcode.length) {
			if (tmpMap.get(i % output) != null) {
				var char = tmpMap[i % output]
				if (char == '?') {
					if (barcode[i] == '?') {
						continue
					} else {
						tmpMap.put(i % output, barcode[i])
					}
				} else {
					if (barcode[i] == '?') {
						continue
					} else if (barcode[i] != tmpMap[i % output]) {
						// the values don't match, so we need a bigger instruction set
						valid = false
					} else {
						// all good so far!
					}
				}
			} else {
				tmpMap.put(i % output, barcode[i])
			}
		}
		if (valid) {
			break
		} else {
			output++
		}
	}
	return output
}
fun main() {

	var barcode = ""
	var barcodeBuffer = readlnOrNull()
	var output = 0
	while (barcodeBuffer != null) {
		barcode = "$barcode$barcodeBuffer"
		barcodeBuffer = readlnOrNull()
	}
	println(getMinInstructionsCount(barcode))
}
main()
