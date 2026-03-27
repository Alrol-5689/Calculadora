package com.calculadora

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.calculadora.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import android.widget.Button
import kotlin.math.pow
import kotlin.math.sqrt

@Suppress("SetTextI18n")
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var operator: String = "" // Permitir nulos?
    private var firstNumber: String = ""
    private var secondNumber: String = ""
    private var firstNumberAdded: Boolean = false
    private var newOperation: Boolean = true
    companion object {
        private const val KEY_OPERATOR = "key_operator"
        private const val KEY_FIRST_NUMBER = "key_first_number"
        private const val KEY_SECOND_NUMBER = "key_second_number"
        private const val KEY_FIRST_NUMBER_ADDED = "key_first_number_added"
        private const val KEY_NEW_OPERATION = "key_new_operation"
        private const val KEY_PANEL_SUPERIOR = "key_panel_superior"
        private const val KEY_PANEL_RESULTADO = "key_panel_resultado"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (savedInstanceState != null) {
            restoreState(savedInstanceState)
        } else {
            binding.panelSuperior.text = ""
            binding.panelResultado.text = ""
        }
        actions()
        setupExtraButtons()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_OPERATOR, operator)
        outState.putString(KEY_FIRST_NUMBER, firstNumber)
        outState.putString(KEY_SECOND_NUMBER, secondNumber)
        outState.putBoolean(KEY_FIRST_NUMBER_ADDED, firstNumberAdded)
        outState.putBoolean(KEY_NEW_OPERATION, newOperation)
        outState.putString(KEY_PANEL_SUPERIOR, binding.panelSuperior.text.toString())
        outState.putString(KEY_PANEL_RESULTADO, binding.panelResultado.text.toString())
    }
    private fun restoreState(savedInstanceState: Bundle) {
        operator = savedInstanceState.getString(KEY_OPERATOR, "")
        firstNumber = savedInstanceState.getString(KEY_FIRST_NUMBER, "")
        secondNumber = savedInstanceState.getString(KEY_SECOND_NUMBER, "")
        firstNumberAdded = savedInstanceState.getBoolean(KEY_FIRST_NUMBER_ADDED, false)
        newOperation = savedInstanceState.getBoolean(KEY_NEW_OPERATION, true)
        binding.panelSuperior.text = savedInstanceState.getString(KEY_PANEL_SUPERIOR, "")
        binding.panelResultado.text = savedInstanceState.getString(KEY_PANEL_RESULTADO, "")
    }
    private fun addDigit(digit: String){
        // panelSuperior
        if(newOperation){
            binding.panelSuperior.text = digit
            newOperation = false
        }else binding.panelSuperior.text =
                binding.panelSuperior.text.toString() + digit
        // números
        if(firstNumberAdded) secondNumber += digit
        else firstNumber += digit
    }
    private fun actions() {
        binding.btnMultiply.setOnClickListener { selectOperator("*") }
        binding.btnDividir.setOnClickListener { selectOperator("/") }
        binding.btnSumar.setOnClickListener { selectOperator("+") }
        binding.btnPorcentaje.setOnClickListener { selectOperator("%") }
        binding.btnResta.setOnClickListener { selectOperator("-") }
        binding.root.findViewById<Button?>(R.id.btn_power)?.setOnClickListener {
            selectOperator("^")
        }
        binding.btnIgual.setOnClickListener {
            val num1 = firstNumber.toDoubleOrNull()
            val num2 = secondNumber.toDoubleOrNull()
            if (num1 == null || num2 == null) {
                Snackbar.make(
                    it,
                    "Completa la operación antes de pulsar igual",
                    Snackbar.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val resultado = when (operator) {
                "+" -> addition(num1, num2)
                "-" -> substraction(num1, num2)
                "*" -> multiply(num1, num2)
                "/" -> division(num1, num2)
                "%" -> percentage(num1, num2)
                "^" -> power(num1, num2)
                else -> num2
            }
            binding.panelResultado.text = resultado.toString()
            firstNumber = ""
            secondNumber = ""
            firstNumberAdded = false
            newOperation = true
            operator = ""
        }
        binding.btn1.setOnClickListener {addDigit(getString(R.string._1))}
        binding.btn2.setOnClickListener {addDigit(getString(R.string._2))}
        binding.btn3.setOnClickListener {addDigit(getString(R.string._3))}
        binding.btn4.setOnClickListener {addDigit(getString(R.string._4))}
        binding.btn5.setOnClickListener {addDigit(getString(R.string._5))}
        binding.btn6.setOnClickListener {addDigit(getString(R.string._6))}
        binding.btn7.setOnClickListener {addDigit(getString(R.string._7))}
        binding.btn8.setOnClickListener {addDigit(getString(R.string._8))}
        binding.btn9.setOnClickListener {addDigit(getString(R.string._9))}
        binding.btnCero.setOnClickListener {addDigit(getString(R.string._0))}
        binding.btnPunto.setOnClickListener { addDigit(getString(R.string.coma)) }
        binding.btnAc.setOnClickListener {
            binding.panelSuperior.text = ""
            binding.panelResultado.text = ""
            firstNumber = ""
            secondNumber = ""
            operator = ""
            firstNumberAdded = false
            newOperation = true
        }
        binding.btnC.setOnClickListener {
            val currentText = binding.panelSuperior.text.toString()
            if (currentText.isEmpty()) return@setOnClickListener
            // Si el último carácter es el operador y no hay segundo número, quitamos operador
            if (firstNumberAdded && secondNumber.isEmpty() && operator.isNotEmpty()) {
                // Quitar operador del panel
                val newText = currentText.dropLast(1)
                binding.panelSuperior.text = newText
                // Volver al estado de primer número
                operator = ""
                firstNumberAdded = false
                newOperation = false
                return@setOnClickListener
            }
            // Si estamos en el segundo número
            if (firstNumberAdded) {
                if (secondNumber.isNotEmpty()) {
                    secondNumber = secondNumber.dropLast(1)
                    binding.panelSuperior.text = currentText.dropLast(1)
                }
            // Estamos en el primer número
            } else if(firstNumber.isNotEmpty()) {
                firstNumber = firstNumber.dropLast(1)
                binding.panelSuperior.text = currentText.dropLast(1)
            }
            // Si panel se queda vacío newOperator = true
            if (binding.panelSuperior.text.isEmpty()) newOperation = true
        }
    }
    private fun selectOperator(op: String) {
        val resultText = binding.panelResultado.text.toString()
        if (operator.isNotEmpty()) {
            Snackbar.make(
                binding.root,
                "Dale al igual o añade un número",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }
        if (firstNumber.isEmpty() && resultText.isBlank()) {
            if (op == "-") {
                firstNumber = "-"
                binding.panelSuperior.text = "-"
                newOperation = false
                return
            }
            Snackbar.make(
                binding.root,
                "Añade un número primero",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }
        if (firstNumber.isEmpty() && resultText.isNotBlank()) firstNumber = resultText
        binding.panelSuperior.text = "$firstNumber$op"
        firstNumberAdded = true
        operator = op
        newOperation = false
    }

    private fun setupExtraButtons() {
        binding.root.findViewById<Button?>(R.id.btn_square)?.setOnClickListener {
            applyUnaryOperation { square(it) }
        }
        binding.root.findViewById<Button?>(R.id.btn_sqrt)?.setOnClickListener {
            applyUnaryOperation { squareRoot(it) }
        }
        binding.root.findViewById<Button?>(R.id.btn_inverse)?.setOnClickListener {
            applyUnaryOperation { inverse(it) }
        }
        binding.root.findViewById<Button?>(R.id.btn_sign)?.setOnClickListener {
            toggleSign()
        }
    }

    private fun applyUnaryOperation(operation: (Double) -> Double) {
        val currentText = binding.panelSuperior.text.toString()
        val resultText = binding.panelResultado.text.toString()
        val valueText = when {
            currentText.isNotBlank() && !firstNumberAdded -> currentText
            resultText.isNotBlank() -> resultText
            else -> ""
        }

        val value = valueText.toDoubleOrNull()
        if (value == null) {
            Snackbar.make(binding.root, "Añade un número primero", Snackbar.LENGTH_SHORT).show()
            return
        }

        val result = operation(value)
        binding.panelSuperior.text = valueText
        binding.panelResultado.text = result.toString()
        firstNumber = ""
        secondNumber = ""
        firstNumberAdded = false
        operator = ""
        newOperation = true
    }

    private fun toggleSign() {
        if (firstNumberAdded) {
            if (secondNumber.isBlank()) {
                secondNumber = "-"
                binding.panelSuperior.text = binding.panelSuperior.text.toString() + "-"
                newOperation = false
                return
            }
            val updatedSecond = if (secondNumber.startsWith("-")) {
                secondNumber.removePrefix("-")
            } else {
                "-$secondNumber"
            }
            secondNumber = updatedSecond
            binding.panelSuperior.text = "$firstNumber$operator$secondNumber"
            return
        }

        if (firstNumber.isBlank()) {
            firstNumber = "-"
            binding.panelSuperior.text = "-"
            newOperation = false
            return
        }

        firstNumber = if (firstNumber.startsWith("-")) {
            firstNumber.removePrefix("-")
        } else {
            "-$firstNumber"
        }
        binding.panelSuperior.text = firstNumber
    }

    // Operaciones
    private fun multiply(num1: Double, num2: Double): Double { return num1*num2 }
    private fun addition(num1: Double, num2: Double): Double { return num1+num2 }
    private fun substraction(num1: Double, num2: Double): Double { return num1-num2 }
    private fun division(num1: Double, num2: Double): Double { return num1/num2 }
    private fun percentage(num1: Double, num2: Double): Double { return num1*num2/100 }
    private fun power(num1: Double, num2: Double): Double { return num1.pow(num2) }
    private fun square(num: Double): Double { return num.pow(2.0) }
    private fun squareRoot(num: Double): Double { return sqrt(num) }
    private fun inverse(num: Double): Double { return 1 / num }
}