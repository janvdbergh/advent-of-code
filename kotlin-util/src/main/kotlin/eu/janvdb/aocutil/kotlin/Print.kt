package eu.janvdb.aocutil.kotlin

private const val RESET = "\u001B[0m"

enum class Color(val ansi: String) {
	BLACK("\u001B[37m"),
	RED("\u001B[91m"),
	GREEN("\u001B[92m"),
	DARK_GREEN("\u001B[32m"),
	YELLOW("\u001B[93m"),
	DARK_BLUE("\u001B[34m"),
	BLUE("\u001B[94m"),
	DARK_PURPLE("\u001B[35m"),
	PURPLE("\u001B[95m"),
	CYAN("\u001B[96m"),
	WHITE("\u001B[97m"),
}

fun printColor(color: Color, x: Any) {
	print("${color.ansi}${x}${RESET}")
}