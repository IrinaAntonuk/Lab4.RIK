package com.example.calculatormobile.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.pow
@Composable
fun CalculatorUI(modifier: Modifier = Modifier, onSaveClick: (String) -> Unit = {}) {
    var type by remember { mutableStateOf("Кредит") }
    var amount by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Рік") }
    var term by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    val types = listOf("Кредит", "Депозит")
    val periods = listOf("Рік", "Місяць")
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Top) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Тип", style = MaterialTheme.typography.bodyMedium)
                DropdownMenuField(selected = type, options = types, onSelect = { type = it })
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Сума", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }
                        amount = filtered
                    },
                    placeholder = { Text("Введіть суму") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Відсоткова ставка", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = rate,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }
                        rate = filtered
                    },
                    placeholder = { Text("%") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Період", style = MaterialTheme.typography.bodyMedium)
                DropdownMenuField(selected = period, options = periods, onSelect = { period = it })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Термін", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = term,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }
                    term = filtered
                },
                placeholder = { Text("Введіть термін") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    when (val res = calculate(type, amount, rate, period, term)) {
                        is ResultOrError.Result -> result = res.text
                        is ResultOrError.Error -> {
                            errorMessage = res.message
                            showErrorDialog = true
                        }
                    }
                }
            ) { Text("Розрахувати") }
            Button(modifier = Modifier.weight(1f), onClick = {
                when (val res = calculate(type, amount, rate, period, term)) {
                    is ResultOrError.Result -> {
                        result = res.text
                        onSaveClick(res.text)
                    }
                    is ResultOrError.Error -> {
                        errorMessage = res.message
                        showErrorDialog = true
                    }
                }
            }) { Text("Зберегти у файл") }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Результат", style = MaterialTheme.typography.titleMedium)
        Text(result, style = MaterialTheme.typography.bodyLarge)
        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                confirmButton = { TextButton(onClick = { showErrorDialog = false }) { Text("OK") } },
                title = { Text("Помилка") },
                text = { Text(errorMessage) }
            )
        }
    }
}
fun calculate(type: String, amountStr: String, rateStr: String, period: String, termStr: String): ResultOrError {
    try {
        val sumValue = amountStr.replace(',', '.').toDouble()
        val interestRate = rateStr.replace(',', '.').toDouble()
        val months = termStr.toInt()
        val monthlyRate = if (period == "Рік") interestRate / 100 / 12 else interestRate / 100
        return if (type == "Депозит") {
            val profit = sumValue * monthlyRate * months
            val total = sumValue + profit
            ResultOrError.Result(
                "Результат:\n" +
                        "Сума вкладу: %.2f\n".format(sumValue) +
                        "Нараховані відсотки: %.2f\n".format(profit) +
                        "Підсумкова сума: %.2f".format(total)
            )
        } else {
            val monthlyPayment =
                sumValue * (monthlyRate * (1 + monthlyRate).pow(months)) / ((1 + monthlyRate).pow(months) - 1)
            val totalPayment = monthlyPayment * months
            val overpayment = totalPayment - sumValue
            ResultOrError.Result(
                "Результат:\n" +
                        "Сума кредиту: %.2f\n".format(sumValue) +
                        "Щомісячний платіж: %.2f\n".format(monthlyPayment) +
                        "Загальна виплата: %.2f\n".format(totalPayment) +
                        "Переплата: %.2f".format(overpayment)
            )
        }
    } catch (e: Exception) {
        return ResultOrError.Error("Помилка: введіть правильні числа.")
    }
}
sealed class ResultOrError {
    data class Result(val text: String) : ResultOrError()
    data class Error(val message: String) : ResultOrError()
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CalculatorUIPreview() {
    MaterialTheme {
        CalculatorUI()
    }
}

