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

        binding.btnMultiply.setOnClickListener {
            val resultText = binding.panelResultado.text.toString()
            if(operator.isNotEmpty()){ // no hemos terminado con la operación anterior
                Snackbar.make(it, "Dale al igual o añade un número", Snackbar.LENGTH_SHORT).show()
            }else if(firstNumber.isEmpty() && resultText.isBlank()){ // no temeos números con los que operar
                Snackbar.make(it, "Añade un número primero", Snackbar.LENGTH_SHORT).show()
            }else if(firstNumber.isEmpty() && resultText.isNotBlank()){ // aprovechamos resultado anteior
                val reusedResult = resultText.toDoubleOrNull()
                if(reusedResult == null){
                    Snackbar.make(it, "El resultado anterior no es válido", Snackbar.LENGTH_SHORT).show()
                    return@setOnClickListener // salimos del lambda sin salir de actions()
                }
                firstNumber = resultText
                binding.panelSuperior.text = "$firstNumber*"
                firstNumberAdded = true
                operator = "*"
                newOperation = false
            }else { // hemos escrito números antes de pulsar *
                binding.panelSuperior.text = "$firstNumber*"
                firstNumberAdded = true
                operator = "*"
                newOperation = false
            }
        }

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
            if (currentText.isNotEmpty()) {
                val newText = currentText.dropLast(1)
                binding.panelSuperior.text = newText
                if (firstNumberAdded) if (secondNumber.isNotEmpty()) secondNumber = secondNumber.dropLast(1)
                else if (firstNumber.isNotEmpty()) firstNumber = firstNumber.dropLast(1)
                // Si no queda nada, preparar nueva operación
                if (newText.isEmpty()) newOperation = true
            }
        }

    }
}