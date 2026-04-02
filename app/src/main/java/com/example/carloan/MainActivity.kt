package com.example.carloan



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CarLoanApp()
        }
    }
}

@Composable
fun CarLoanApp() {

    var purchasePrice by remember { mutableStateOf("") }
    var downPayment by remember { mutableStateOf("") }
    var annualInterestRate by remember { mutableFloatStateOf(5.0f) }
    var selectedLoanYears by remember { mutableIntStateOf(3) }
    var monthlyPayment by remember { mutableStateOf("") }

    val loanYearOptions = listOf(2, 3, 4, 5, 6, 7)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🚗",
                    fontSize = 90.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Loan Calculator",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Purchase Price ($)", fontSize = 20.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = purchasePrice,
                onValueChange = { purchasePrice = it },
                placeholder = { Text("e.g. 36589") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Down Payment ($)", fontSize = 20.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = downPayment,
                onValueChange = { downPayment = it },
                placeholder = { Text("e.g. 4000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Annual Interest Rate", fontSize = 14.sp, color = Color.Gray)
                Text(
                    text = "${"%.2f".format(annualInterestRate)}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Slider(
                value = annualInterestRate,
                onValueChange = { annualInterestRate = it },
                valueRange = 0.5f..20.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Loan Length", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                loanYearOptions.take(3).forEach { year ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        RadioButton(
                            selected = selectedLoanYears == year,
                            onClick = { selectedLoanYears = year },
                            colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
                        )
                        Text(text = "${year}yr", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                loanYearOptions.drop(3).forEach { year ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        RadioButton(
                            selected = selectedLoanYears == year,
                            onClick = { selectedLoanYears = year },
                            colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
                        )
                        Text(text = "${year}yr", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    monthlyPayment = ""
                    val price = purchasePrice.toDoubleOrNull()
                    val down = downPayment.toDoubleOrNull()

                    if (price != null && down != null && price > 0 && down < price) {
                        val mr = annualInterestRate / 100.0 / 12.0
                        val L = price - down
                        val n = selectedLoanYears * 12
                        val P = (mr * L) / (1 - (1 + mr).pow(-n.toDouble()))
                        monthlyPayment = "%.2f".format(P)
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Calculate",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (monthlyPayment.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Monthly Payment", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$$monthlyPayment",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$selectedLoanYears years  •  ${"%.2f".format(annualInterestRate)}% APR",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Loan: $${"%.2f".format(
                        (purchasePrice.toDoubleOrNull() ?: 0.0) - (downPayment.toDoubleOrNull() ?: 0.0)
                    )}  •  ${selectedLoanYears * 12} payments",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

