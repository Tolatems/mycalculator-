package com.nathaniel.calculator

import kotlin.math.*

class ExpressionEvaluator {
    private var pos = -1
    private var ch = 0

    private fun nextChar(str: String) {
        ch = if (++pos < str.length) str[pos].code else -1
    }

    private fun eat(str: String, charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar(str)
        if (ch == charToEat) {
            nextChar(str)
            return true
        }
        return false
    }

    fun eval(str: String): Double {
        pos = -1
        nextChar(str)
        val x = parseExpression(str)
        if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
        return x
    }

    private fun parseExpression(str: String): Double {
        var x = parseTerm(str)
        while (true) {
            if (eat(str, '+'.code)) x += parseTerm(str) // addition
            else if (eat(str, '-'.code)) x -= parseTerm(str) // subtraction
            else return x
        }
    }

    private fun parseTerm(str: String): Double {
        var x = parseFactor(str)
        while (true) {
            if (eat(str, '*'.code)) x *= parseFactor(str) // multiplication
            else if (eat(str, '/'.code)) x /= parseFactor(str) // division
            else return x
        }
    }

    private fun parseFactor(str: String): Double {
        if (eat(str, '+'.code)) return parseFactor(str) // unary plus
        if (eat(str, '-'.code)) return -parseFactor(str) // unary minus

        var x: Double
        val startPos = pos
        if (eat(str, '('.code)) { // parentheses
            x = parseExpression(str)
            eat(str, ')'.code)
        } else if (ch in '0'.code..'9'.code || ch == '.'.code) { // numbers
            while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar(str)
            x = str.substring(startPos, pos).toDouble()
        } else if (ch in 'a'.code..'z'.code) { // functions
            while (ch in 'a'.code..'z'.code) nextChar(str)
            val func = str.substring(startPos, pos)
            
            if (eat(str, '('.code)) {
                val args = mutableListOf<Double>()
                args.add(parseExpression(str))
                while (eat(str, ','.code)) {
                    args.add(parseExpression(str))
                }
                eat(str, ')'.code)
                
                x = when (func) {
                    "sqrt" -> sqrt(args[0])
                    "sin" -> sin(Math.toRadians(args[0]))
                    "cos" -> cos(Math.toRadians(args[0]))
                    "tan" -> tan(Math.toRadians(args[0]))
                    "sinh" -> sinh(args[0])
                    "cosh" -> cosh(args[0])
                    "tanh" -> tanh(args[0])
                    "log" -> log10(args[0])
                    "ln" -> ln(args[0])
                    "nCr" -> nCr(args[0].toInt(), args[1].toInt()).toDouble()
                    "nPr" -> nPr(args[0].toInt(), args[1].toInt()).toDouble()
                    "fact" -> factorial(args[0].toInt())
                    else -> throw RuntimeException("Unknown function: $func")
                }
            } else {
                throw RuntimeException("Expected '(' after function $func")
            }
        } else {
            throw RuntimeException("Unexpected: " + ch.toChar())
        }

        if (eat(str, '^'.code)) x = x.pow(parseFactor(str)) // exponentiation

        return x
    }
}

fun factorial(n: Int): Double {
    if (n < 0) return 0.0
    var res = 1.0
    for (i in 2..n) res *= i
    return res
}

fun nCr(n: Int, r: Int): Long {
    if (r < 0 || r > n) return 0
    return (factorial(n) / (factorial(r) * factorial(n - r))).toLong()
}

fun nPr(n: Int, r: Int): Long {
    if (r < 0 || r > n) return 0
    return (factorial(n) / factorial(n - r)).toLong()
}

fun addMatrices(a: List<List<String>>, b: List<List<String>>, size: Int): List<List<Double>> {
    return List(size) { r ->
        List(size) { c ->
            (a[r][c].toDoubleOrNull() ?: 0.0) + (b[r][c].toDoubleOrNull() ?: 0.0)
        }
    }
}

fun multiplyMatrices(a: List<List<String>>, b: List<List<String>>, size: Int): List<List<Double>> {
    return List(size) { r ->
        List(size) { c ->
            var sum = 0.0
            for (k in 0 until size) {
                sum += (a[r][k].toDoubleOrNull() ?: 0.0) * (b[k][c].toDoubleOrNull() ?: 0.0)
            }
            sum
        }
    }
}

fun calculateDeterminant(m: List<List<String>>, size: Int): Double {
    val a = m.map { row -> row.map { it.toDoubleOrNull() ?: 0.0 } }
    return when (size) {
        2 -> a[0][0] * a[1][1] - a[0][1] * a[1][0]
        3 -> a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) -
                a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0]) +
                a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0])
        4 -> {
            var det = 0.0
            for (i in 0 until 4) {
                val subMatrix = List(3) { r ->
                    List(3) { c ->
                        val colIndex = if (c >= i) c + 1 else c
                        a[r + 1][colIndex]
                    }
                }
                val subDet = subMatrix[0][0] * (subMatrix[1][1] * subMatrix[2][2] - subMatrix[1][2] * subMatrix[2][1]) -
                             subMatrix[0][1] * (subMatrix[1][0] * subMatrix[2][2] - subMatrix[1][2] * subMatrix[2][0]) +
                             subMatrix[0][2] * (subMatrix[1][0] * subMatrix[2][1] - subMatrix[1][1] * subMatrix[2][0])
                det += (if (i % 2 == 0) 1 else -1) * a[0][i] * subDet
            }
            det
        }
        else -> 0.0
    }
}
