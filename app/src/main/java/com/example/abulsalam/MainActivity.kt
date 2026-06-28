package com.example.abulsalam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abulsalam.ui.theme.ABULSALAMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ABULSALAMTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorApp(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var shouldResetDisplay by remember { mutableStateOf(false) }

    fun onDigitClick(digit: String) {
        if (display == "0" || shouldResetDisplay) {
            display = digit
            shouldResetDisplay = false
        } else {
            display += digit
        }
    }

    fun onOperatorClick(op: String) {
        operand1 = display.toDoubleOrNull()
        operator = op
        shouldResetDisplay = true
    }

    fun onEqualClick() {
        val operand2 = display.toDoubleOrNull()
        if (operand1 != null && operator != null && operand2 != null) {
            val result = when (operator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                else -> 0.0
            }
            display = if (result % 1 == 0.0) result.toLong().toString() else result.toString()
            operand1 = null
            operator = null
            shouldResetDisplay = true
        }
    }

    fun onClearClick() {
        display = "0"
        operand1 = null
        operator = null
        shouldResetDisplay = false
    }

    val scrollState = rememberScrollState()

    // Auto-scroll to the end when display changes
    LaunchedEffect(display) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212)) // Dark sleek background
            .padding(24.dp)
    ) {
        // Fixed space for the input/display area with horizontal scroll
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = display,
                fontSize = 80.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                textAlign = TextAlign.End,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Button area - reduced in relative size
        Column(
            modifier = Modifier.weight(3f), // Takes up the remaining space
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val buttons = listOf(
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("C", "0", "=", "+")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    row.forEach { label ->
                        val isOperator = label in listOf("/", "*", "-", "+", "=")
                        val isClear = label == "C"
                        
                        Button(
                            onClick = {
                                when {
                                    label in "0".."9" -> onDigitClick(label)
                                    label == "C" -> onClearClick()
                                    label == "=" -> onEqualClick()
                                    else -> onOperatorClick(label)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = androidx.compose.foundation.shape.CircleShape, // Circular buttons
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isOperator -> Color(0xFFFF9800)
                                    isClear -> Color(0xFFF44336)
                                    else -> Color(0xFF333333)
                                }
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = label, 
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
