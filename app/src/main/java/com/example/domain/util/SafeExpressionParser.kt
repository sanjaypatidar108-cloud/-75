package com.example.domain.util

/**
 * Safe recursive-descent arithmetic expression parser for the Universal Golden Calculator.
 * Zero eval() / scripting engine usage. Supports +, -, *, /, %, parentheses, and decimals.
 */
object SafeExpressionParser {

    fun evaluate(rawInput: String): Double? {
        val cleaned = rawInput
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace("₹", "")
            .replace(" ", "")
            .trim()

        if (cleaned.isEmpty()) return 0.0

        // Strip trailing dangling operators so live preview stays smooth while typing
        var expr = cleaned
        while (expr.isNotEmpty() && expr.last() in charArrayOf('+', '-', '*', '/', '.')) {
            expr = expr.dropLast(1)
        }
        if (expr.isEmpty()) return 0.0

        return try {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (result.isNaN() || result.isInfinite()) null else result
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun parseExpression(): Double {
            var value = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        val right = parseTerm()
                        value += right
                    }
                    '-' -> {
                        pos++
                        val right = parseTerm()
                        value -= right
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> {
                        pos++
                        val right = parseFactor()
                        value *= right
                    }
                    '/' -> {
                        pos++
                        val right = parseFactor()
                        if (right == 0.0) throw ArithmeticException("Division by zero")
                        value /= right
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseFactor(): Double {
            if (pos >= input.length) return 0.0
            return when (input[pos]) {
                '+' -> {
                    pos++
                    parseFactor()
                }
                '-' -> {
                    pos++
                    -parseFactor()
                }
                '(' -> {
                    pos++
                    val inner = parseExpression()
                    if (pos < input.length && input[pos] == ')') pos++
                    applyPercentIfPresent(inner)
                }
                else -> {
                    val num = parseNumber()
                    applyPercentIfPresent(num)
                }
            }
        }

        private fun applyPercentIfPresent(value: Double): Double {
            var v = value
            while (pos < input.length && input[pos] == '%') {
                pos++
                v /= 100.0
            }
            return v
        }

        private fun parseNumber(): Double {
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (start == pos) throw IllegalArgumentException("Unexpected token")
            return input.substring(start, pos).toDouble()
        }
    }
}
