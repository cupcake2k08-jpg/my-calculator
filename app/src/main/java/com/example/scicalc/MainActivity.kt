package com.example.scicalc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.scicalc.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var expression: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val numberClick: (String) -> Unit = { appendToExpression(it) }
        binding.buttonZero.setOnClickListener { numberClick("0") }
        binding.buttonOne.setOnClickListener { numberClick("1") }
        binding.buttonTwo.setOnClickListener { numberClick("2") }
        binding.buttonThree.setOnClickListener { numberClick("3") }
        binding.buttonFour.setOnClickListener { numberClick("4") }
        binding.buttonFive.setOnClickListener { numberClick("5") }
        binding.buttonSix.setOnClickListener { numberClick("6") }
        binding.buttonSeven.setOnClickListener { numberClick("7") }
        binding.buttonEight.setOnClickListener { numberClick("8") }
        binding.buttonNine.setOnClickListener { numberClick("9") }
        binding.buttonDecimal.setOnClickListener { appendDecimal() }

        binding.buttonPlus.setOnClickListener { appendOperator("+") }
        binding.buttonMinus.setOnClickListener { appendOperator("-") }
        binding.buttonMultiply.setOnClickListener { appendOperator("×") }
        binding.buttonDivide.setOnClickListener { appendOperator("÷") }

        binding.buttonClear.setOnClickListener { clearExpression() }
        binding.buttonDelete.setOnClickListener { deleteLastCharacter() }
        binding.buttonEquals.setOnClickListener { evaluateExpression() }
    }

    private fun appendToExpression(value: String) {
        if (expression == "0") {
            expression = value
        } else {
            expression += value
        }
        updateDisplay()
    }

    private fun appendOperator(operator: String) {
        if (expression.isEmpty()) return
        if (expression.last().isOperator()) {
            expression = expression.dropLast(1) + operator
        } else {
            expression += operator
        }
        updateDisplay()
    }

    private fun appendDecimal() {
        if (expression.isEmpty() || expression.last().isOperator()) {
            expression += "0."
        } else if (!currentNumberContainsDecimal()) {
            expression += "."
        }
        updateDisplay()
    }

    private fun currentNumberContainsDecimal(): Boolean {
        val start = expression.indexOfLast { it.isOperator() }.let { if (it == -1) 0 else it + 1 }
        return expression.substring(start).contains('.')
    }

    private fun clearExpression() {
        expression = ""
        binding.textResult.text = ""
        updateDisplay()
    }

    private fun deleteLastCharacter() {
        if (expression.isNotEmpty()) {
            expression = expression.dropLast(1)
            updateDisplay()
        }
    }

    private fun evaluateExpression() {
        if (expression.isEmpty() || expression.last().isOperator()) return
        val result = calculate(expression)
        binding.textResult.text = result
    }

    private fun updateDisplay() {
        binding.textExpression.text = expression.ifEmpty { "0" }
    }

    private fun calculate(expression: String): String {
        return try {
            val sanitized = expression.replace('×', '*').replace('÷', '/')
            val tokens = tokenize(sanitized)
            val value = evaluateTokens(tokens)
            if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
        } catch (exception: Exception) {
            "Error"
        }
    }

    private fun tokenize(input: String): List<String> {
        val regex = Regex("(?<=[+\-*/])|(?=[+\-*/])")
        return input.split(regex).filter { it.isNotBlank() }
    }

    private fun evaluateTokens(tokens: List<String>): Double {
        val values = ArrayDeque<Double>()
        val operators = ArrayDeque<Char>()

        fun applyTopOperator() {
            val op = operators.removeLast()
            val right = values.removeLast()
            val left = values.removeLast()
            values.addLast(when (op) {
                '+' -> left + right
                '-' -> left - right
                '*' -> left * right
                '/' -> left / right
                else -> throw IllegalArgumentException("Unknown operator")
            })
        }

        fun precedence(op: Char) = when (op) {
            '+', '-' -> 1
            '*', '/' -> 2
            else -> 0
        }

        for (token in tokens) {
            val number = token.toDoubleOrNull()
            if (number != null) {
                values.addLast(number)
                continue
            }

            val op = token.first()
            while (operators.isNotEmpty() && precedence(operators.last()) >= precedence(op)) {
                applyTopOperator()
            }
            operators.addLast(op)
        }

        while (operators.isNotEmpty()) {
            applyTopOperator()
        }

        return values.last()
    }

    private fun Char.isOperator(): Boolean = this == '+' || this == '-' || this == '×' || this == '÷'
}
