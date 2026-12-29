package com.everydayplus.app.features.calculator.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.math.BigDecimal
import java.math.MathContext

class CalculatorViewModel : ViewModel() {

    var display by mutableStateOf("0")
        private set

    private var expression = ""
    private var justEvaluated = false

    fun onDigit(digit: String) {
        if (justEvaluated) {
            expression = ""
            justEvaluated = false
        }
        if (display == "0" && digit != ".") {
            expression = digit
        } else {
            expression += digit
        }
        display = expression
    }

    fun onOperator(op: String) {
        if (expression.isEmpty()) return
        justEvaluated = false
        val last = expression.lastOrNull()
        if (last != null && last in "+-x\u00f7") {
            expression = expression.dropLast(1) + op
        } else {
            expression += op
        }
        display = expression
    }

    fun onDecimal() {
        val lastNumber = expression.split('+', '-', 'x', '\u00f7').lastOrNull() ?: ""
        if (!lastNumber.contains(".")) {
            onDigit(".")
        }
    }

    fun onClear() {
        expression = ""
        display = "0"
        justEvaluated = false
    }

    fun onBackspace() {
        if (expression.isNotEmpty()) {
            expression = expression.dropLast(1)
            display = expression.ifEmpty { "0" }
        }
    }

    fun onEquals() {
        if (expression.isEmpty()) return
        try {
            val result = evaluate(expression)
            display = formatResult(result)
            expression = display
            justEvaluated = true
        } catch (e: Exception) {
            display = "Error"
            expression = ""
            justEvaluated = true
        }
    }

    private fun formatResult(value: BigDecimal): String {
        val stripped = value.stripTrailingZeros()
        return if (stripped.scale() <= 0) stripped.toBigInteger().toString()
        else stripped.toPlainString()
    }

    private fun evaluate(expr: String): BigDecimal {
        val tokens = tokenize(expr)
        return evalTokens(tokens)
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var current = ""
        for (ch in expr) {
            if (ch in "+-x\u00f7") {
                if (current.isNotEmpty()) tokens.add(current)
                tokens.add(ch.toString())
                current = ""
            } else {
                current += ch
            }
        }
        if (current.isNotEmpty()) tokens.add(current)
        return tokens
    }

    private fun evalTokens(tokens: List<String>): BigDecimal {
        val mc = MathContext(12)
        val values = mutableListOf<BigDecimal>()
        val ops = mutableListOf<String>()

        var i = 0
        values.add(BigDecimal(tokens[i]))
        i++
        while (i < tokens.size - 1) {
            val op = tokens[i]
            val next = BigDecimal(tokens[i + 1])
            if (op == "x" || op == "\u00f7") {
                val prev = values.removeAt(values.size - 1)
                values.add(if (op == "x") prev.multiply(next, mc) else prev.divide(next, mc))
            } else {
                values.add(next)
                ops.add(op)
            }
            i += 2
        }

        var result = values[0]
        for (j in ops.indices) {
            result = if (ops[j] == "+") result.add(values[j + 1], mc) else result.subtract(values[j + 1], mc)
        }
        return result
    }
}
