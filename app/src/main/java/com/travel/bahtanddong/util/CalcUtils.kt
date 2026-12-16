package com.travel.bahtanddong.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CalcUtils {
    private val intFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val decFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
    private val eurFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    fun formatLocal(value: Double, isVnd: Boolean): String {
        return if (isVnd || value >= 1000.0) intFormat.format(value) else decFormat.format(value)
    }

    fun formatEur(value: Double): String = "€${eurFormat.format(value)}"

    /**
     * Safe, lightweight arithmetic evaluator supporting +, -, *, /
     * so users can sum street food items like "60+45+120".
     */
    fun evaluateExpression(raw: String): Double {
        val expr = raw.replace("×", "*").replace("÷", "/").replace("−", "-").replace(" ", "")
        if (expr.isBlank()) return 0.0

        val tokens = mutableListOf<String>()
        var current = StringBuilder()
        for (i in expr.indices) {
            val c = expr[i]
            if (c.isDigit() || c == '.') {
                current.append(c)
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (current.isNotEmpty()) {
                    tokens.add(current.toString())
                    current = StringBuilder()
                }
                tokens.add(c.toString())
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())
        if (tokens.isEmpty()) return 0.0

        // Drop trailing operator if user is mid-expression
        while (tokens.isNotEmpty() && tokens.last() in listOf("+", "-", "*", "/")) {
            tokens.removeAt(tokens.lastIndex)
        }
        if (tokens.isEmpty()) return 0.0

        // Pass 1: * and /
        val pass1 = mutableListOf<String>()
        var idx = 0
        while (idx < tokens.size) {
            val t = tokens[idx]
            if ((t == "*" || t == "/") && pass1.isNotEmpty() && idx + 1 < tokens.size) {
                val left = pass1.removeAt(pass1.lastIndex).toDoubleOrNull() ?: 0.0
                val right = tokens[idx + 1].toDoubleOrNull() ?: 0.0
                val res = if (t == "*") left * right else if (right != 0.0) left / right else 0.0
                pass1.add(res.toString())
                idx += 2
            } else {
                pass1.add(t)
                idx++
            }
        }

        // Pass 2: + and -
        var result = pass1.firstOrNull()?.toDoubleOrNull() ?: 0.0
        idx = 1
        while (idx < pass1.size - 1) {
            val op = pass1[idx]
            val nextVal = pass1[idx + 1].toDoubleOrNull() ?: 0.0
            if (op == "+") result += nextVal else if (op == "-") result -= nextVal
            idx += 2
        }
        return if (result.isNaN() || result.isInfinite() || result < 0) 0.0 else result
    }
}
