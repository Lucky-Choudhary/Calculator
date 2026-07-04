package com.example.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector

class CalculatorEngine {
    var display by mutableStateOf("0")
        private set
    var expression by mutableStateOf("")
        private set
    var hasError by mutableStateOf(false)
        private set

    private var storedValue: Double? = null
    private var pendingOperator: String? = null
    private var freshOperand = true

    fun onAction(action: CalculatorAction) {
        if (hasError && action !is CalculatorAction.Clear) {
            return
        }
        when (action) {
            is CalculatorAction.Digit -> inputDigit(action.value)
            CalculatorAction.Decimal -> inputDecimal()
            CalculatorAction.Clear -> clear()
            CalculatorAction.ToggleSign -> toggleSign()
            CalculatorAction.Percent -> applyPercent()
            CalculatorAction.Backspace -> backspace()
            is CalculatorAction.Operator -> setOperator(action.symbol)
            CalculatorAction.Equals -> calculate()
        }
    }

    private fun inputDigit(digit: String) {
        display = if (freshOperand) {
            digit
        } else if (display == "0") {
            digit
        } else {
            display + digit
        }
        freshOperand = false
    }

    private fun inputDecimal() {
        if (freshOperand) {
            display = "0."
            freshOperand = false
        } else if (!display.contains('.')) {
            display += "."
        }
    }

    private fun clear() {
        display = "0"
        expression = ""
        storedValue = null
        pendingOperator = null
        freshOperand = true
        hasError = false
    }

    private fun toggleSign() {
        val value = display.toDoubleOrNull() ?: return
        display = formatNumber(-value)
    }

    private fun applyPercent() {
        val value = display.toDoubleOrNull() ?: return
        display = formatNumber(value / 100)
        freshOperand = true
    }

    private fun backspace() {
        if (freshOperand) return
        display = when {
            display.length <= 1 || (display.length == 2 && display.startsWith("-")) -> "0"
            else -> display.dropLast(1)
        }
        if (display == "-") display = "0"
    }

    private fun setOperator(symbol: String) {
        val current = display.toDoubleOrNull() ?: return

        if (storedValue != null && pendingOperator != null && !freshOperand) {
            if (!computeResult()) return
        } else {
            storedValue = current
        }

        pendingOperator = symbol
        expression = "${formatNumber(storedValue!!)} $symbol"
        freshOperand = true
    }

    private fun calculate() {
        if (storedValue == null || pendingOperator == null) return
        expression = "$expression $display ="
        computeResult()
        pendingOperator = null
        storedValue = null
    }

    private fun computeResult(): Boolean {
        val left = storedValue ?: return false
        val right = display.toDoubleOrNull() ?: return false

        val result = when (pendingOperator) {
            "+" -> left + right
            "-" -> left - right
            "×" -> left * right
            "÷" -> {
                if (right == 0.0) {
                    display = "Error"
                    expression = ""
                    storedValue = null
                    pendingOperator = null
                    freshOperand = true
                    hasError = true
                    return false
                }
                left / right
            }
            else -> return false
        }

        display = formatNumber(result)
        freshOperand = true
        return true
    }

    private fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val longValue = value.toLong()
        return if (value == longValue.toDouble()) {
            longValue.toString()
        } else {
            String.format("%.8f", value)
                .trimEnd('0')
                .trimEnd('.')
        }
    }
}

sealed class CalculatorAction {
    data class Digit(val value: String) : CalculatorAction()
    data class Operator(val symbol: String) : CalculatorAction()
    data object Decimal : CalculatorAction()
    data object Clear : CalculatorAction()
    data object ToggleSign : CalculatorAction()
    data object Percent : CalculatorAction()
    data object Backspace : CalculatorAction()
    data object Equals : CalculatorAction()
}

enum class CalculatorButtonType {
    Normal, Action, Reset, Equals
}

data class CalculatorButton(
    val text: String? = null,
    val type: CalculatorButtonType,
    val icon: ImageVector? = null,
    val action: CalculatorAction,
)
