package com.calculadora

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.calculadora.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

@Suppress("SetTextI18n")
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var operator: String = "" // Permitir nulos?
    private var firstNumber: String = ""
    private var secondNumber: String = ""
    private var firstNumberAdded: Boolean = false
    private var newOperation: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.panelSuperior.text = ""
        binding.panelResultado.text = ""
        actions()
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

        binding.btnIgual.setOnClickListener {

            val number1 = firstNumber.toDoubleOrNull()
            val number2 = secondNumber.toDoubleOrNull()
            if (number1 == null || number2 == null) {
                Snackbar.make(it, "Completa la operación antes de pulsar igual", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val resultado = when (operator) {
                "+" -> number1 + number2
                "-" -> number1 - number2
                "*" -> number1 * number2
                "/" -> number1 / number2
                "%" -> number1 * number2 / 100
                else -> number2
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
            } else {
                // Estamos en el primer número
                if (firstNumber.isNotEmpty()) {
                    firstNumber = firstNumber.dropLast(1)
                    binding.panelSuperior.text = currentText.dropLast(1)
                }
            }

            // Si se borra todo
            if (binding.panelSuperior.text.isEmpty()) {
                newOperation = true
            }
        }

    }
    private fun selectOperator(op: String) {
        val resultText = binding.panelResultado.text.toString()

        if (operator.isNotEmpty()) {
            Snackbar.make(binding.root, "Dale al igual o añade un número", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (firstNumber.isEmpty() && resultText.isBlank()) {
            if (op == "-") {
                firstNumber = "-"
                binding.panelSuperior.text = "-"
                newOperation = false
                return
            }

            Snackbar.make(binding.root, "Añade un número primero", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (firstNumber.isEmpty() && resultText.isNotBlank()) {
            firstNumber = resultText
        }

        binding.panelSuperior.text = "$firstNumber$op"
        firstNumberAdded = true
        operator = op
        newOperation = false
    }
}