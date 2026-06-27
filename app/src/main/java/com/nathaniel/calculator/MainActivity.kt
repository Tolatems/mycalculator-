package com.nathaniel.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.nathaniel.calculator.ui.theme.CalculatorTheme
import java.util.Locale
import kotlin.math.*

enum class CalculatorMode {
    Basic, Scientific, Matrix, Statistics
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF020617) // Midnight Navy
                ) {
                    CalculatorApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorApp() {
    val currentMode = remember { mutableStateOf(CalculatorMode.Basic) }
    val displayText = remember { mutableStateOf("0") }
    val resultText = remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<Pair<String, String>>() }
    val evaluator = remember { ExpressionEvaluator() }

    Scaffold(
        containerColor = Color(0xFF020617),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF020617),
                    titleContentColor = Color(0xFF38BDF8) // Sky Blue
                ),
                title = { 
                    Text(
                        text = "TOLATEMS CALC", 
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp
                    ) 
                },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    TextButton(onClick = { expanded = true }) {
                        Text(currentMode.value.name, color = Color(0xFF34D399)) // Emerald
                    }
                    DropdownMenu(
                        expanded = expanded, 
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color(0xFF0F172A))
                    ) {
                        CalculatorMode.entries.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name, color = Color.White) },
                                onClick = {
                                    currentMode.value = m
                                    expanded = false
                                    displayText.value = "0"
                                    resultText.value = ""
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentMode.value) {
                CalculatorMode.Basic, CalculatorMode.Scientific -> {
                    ModernCalculatorUI(
                        mode = currentMode.value,
                        displayText = displayText.value,
                        resultText = resultText.value,
                        history = history,
                        onDisplayChange = { displayText.value = it },
                        onResultChange = { resultText.value = it },
                        evaluator = evaluator
                    )
                }
                CalculatorMode.Matrix -> MatrixCalculatorUI()
                CalculatorMode.Statistics -> StatisticsCalculatorUI()
            }
        }
    }
}

@Composable
fun ModernCalculatorUI(
    mode: CalculatorMode,
    displayText: String,
    resultText: String,
    history: MutableList<Pair<String, String>>,
    onDisplayChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    evaluator: ExpressionEvaluator
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // History Tape Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .background(Color(0xFF020617))
                .padding(horizontal = 24.dp)
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Bottom
            ) {
                history.takeLast(5).forEach { item ->
                    Text(
                        text = item.first,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = "= ${item.second}",
                        color = Color(0xFF34D399).copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        // Current Display Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = displayText,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontSize = if (displayText.length > 8) 40.sp else 64.sp,
                textAlign = TextAlign.End,
                maxLines = 1
            )
            if (resultText.isNotEmpty()) {
                Text(
                    text = resultText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF38BDF8),
                    textAlign = TextAlign.End
                )
            }
        }

        Divider(color = Color(0xFF38BDF8).copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 24.dp))

        // Button Grid Section
        val buttons = if (mode == CalculatorMode.Basic) {
            listOf(
                "C", "(", ")", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "DEL", "0", ".", "="
            )
        } else {
            listOf(
                "sin", "cos", "tan", "sqrt", "C",
                "sinh", "cosh", "tanh", "^", "DEL",
                "log", "ln", "fact", "PI", "/",
                "nCr", "nPr", "(", ")", "*",
                "7", "8", "9", ",", "-",
                "4", "5", "6", "0", "+",
                "1", "2", "3", ".", "="
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (mode == CalculatorMode.Basic) 4 else 5),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(3f)
        ) {
            items(buttons) { btn ->
                ModernButton(btn) {
                    if (btn == "=") {
                        try {
                            val expression = displayText.replace("PI", PI.toString())
                            val res = evaluator.eval(expression)
                            onResultChange(res.toString())
                            history.add(displayText to res.toString())
                        } catch (_: Exception) {
                            onResultChange("Error")
                        }
                    } else {
                        handleButtonClick(btn, displayText, onDisplayChange, onResultChange, evaluator)
                    }
                }
            }
        }
    }
}

@Composable
fun ModernButton(text: String, onClick: () -> Unit) {
    val isAction = text == "=" || text == "C" || text == "DEL"
    val isOperator = text in listOf("+", "-", "*", "/", "^")
    
    val bgColor = when {
        text == "=" -> Color(0xFF38BDF8)
        isAction -> Color(0xFF1E293B)
        isOperator -> Color(0xFF0F172A)
        else -> Color.Transparent
    }

    val contentColor = when {
        text == "=" -> Color.Black
        isOperator -> Color(0xFF34D399)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, if(isOperator) Color(0xFF34D399).copy(alpha = 0.5f) else if(isAction) Color(0xFF38BDF8).copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(4.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

fun handleButtonClick(
    btn: String,
    currentDisplay: String,
    onDisplayChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    evaluator: ExpressionEvaluator
) {
    when (btn) {
        "C" -> {
            onDisplayChange("0")
            onResultChange("")
        }
        "DEL" -> {
            if (currentDisplay.length > 1) {
                onDisplayChange(currentDisplay.dropLast(1))
            } else {
                onDisplayChange("0")
            }
        }
        "=" -> {
            try {
                val expression = currentDisplay.replace("PI", PI.toString())
                val res = evaluator.eval(expression)
                onResultChange(res.toString())
            } catch (_: Exception) {
                onResultChange("Error")
            }
        }
        "sin", "cos", "tan", "sinh", "cosh", "tanh", "sqrt", "log", "ln", "nCr", "nPr", "fact" -> {
            if (currentDisplay == "0") onDisplayChange("$btn(")
            else onDisplayChange("$currentDisplay$btn(")
        }
        "PI" -> {
            if (currentDisplay == "0") onDisplayChange("PI")
            else onDisplayChange("${currentDisplay}PI")
        }
        "," -> onDisplayChange("${currentDisplay},")
        else -> {
            if (currentDisplay == "0") onDisplayChange(btn)
            else onDisplayChange(currentDisplay + btn)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatrixCalculatorUI() {
    var matrixA by remember { mutableStateOf(List(4) { List(4) { "" } }) }
    var matrixB by remember { mutableStateOf(List(4) { List(4) { "" } }) }
    var matrixResult by remember { mutableStateOf<List<List<Double>>?>(null) }
    var matrixOpResult by remember { mutableStateOf("") }
    var size by remember { mutableIntStateOf(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Matrix Lab", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38BDF8))
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dimensions: ", color = Color.Gray)
            listOf(2, 3, 4).forEach { s ->
                FilterChip(
                    selected = size == s,
                    onClick = { size = s },
                    label = { Text("${s}x$s", color = if(size == s) Color.Black else Color(0xFF38BDF8)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF38BDF8),
                        containerColor = Color(0xFF0F172A)
                    )
                )
            }
        }

        MatrixSection("Matrix Alpha", size, matrixA) { r, c, v ->
            matrixA = matrixA.mapIndexed { ri, row ->
                if (ri == r) row.mapIndexed { ci, col -> if (ci == c) v else col } else row
            }
        }

        MatrixSection("Matrix Beta", size, matrixB) { r, c, v ->
            matrixB = matrixB.mapIndexed { ri, row ->
                if (ri == r) row.mapIndexed { ci, col -> if (ci == c) v else col } else row
            }
        }

        Row(modifier = Modifier.padding(vertical = 16.dp)) {
            Button(
                onClick = { matrixResult = addMatrices(matrixA, matrixB, size) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
            ) { Text("SUM", color = Color.Black) }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { matrixResult = multiplyMatrices(matrixA, matrixB, size) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
            ) { Text("PROD", color = Color.Black) }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { matrixOpResult = "Det: ${calculateDeterminant(matrixA, size)}" },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
            ) { Text("DET", color = Color.Black) }
        }

        if (matrixOpResult.isNotEmpty()) {
            Text(matrixOpResult, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
        }

        matrixResult?.let { result ->
            Text("Output:", color = Color.Gray)
            result.forEach { row ->
                Text(row.joinToString("  ") { String.format(Locale.US, "%.2f", it) }, color = Color.White)
            }
        }
    }
}

@Composable
fun MatrixSection(title: String, size: Int, matrix: List<List<String>>, onValueChange: (Int, Int, String) -> Unit) {
    Text(
        text = title, 
        color = Color(0xFF38BDF8),
        fontWeight = FontWeight.Bold, 
        modifier = Modifier.padding(top = 10.dp)
    )
    
    val textFieldColors = TextFieldDefaults.colors(
        unfocusedContainerColor = Color(0xFF0F172A),
        focusedContainerColor = Color(0xFF1E293B),
        unfocusedTextColor = Color.White,
        focusedTextColor = Color.White,
        cursorColor = Color(0xFF38BDF8),
        unfocusedIndicatorColor = Color(0xFF1E293B),
        focusedIndicatorColor = Color(0xFF38BDF8)
    )

    Column {
        for (r in 0 until size) {
            key(r) {
                Row {
                    for (c in 0 until size) {
                        key(c) {
                            val value = matrix.getOrNull(r)?.getOrNull(c) ?: ""
                            TextField(
                                value = value,
                                onValueChange = { onValueChange(r, c, it) },
                                modifier = Modifier.width(65.dp).padding(2.dp),
                                colors = textFieldColors,
                                singleLine = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsCalculatorUI() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Data Analyzer", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF38BDF8))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Input values (comma separated)", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedBorderColor = Color(0xFF1E293B),
                focusedBorderColor = Color(0xFF38BDF8)
            )
        )
        Button(
            modifier = Modifier.padding(vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color.Black),
            shape = RoundedCornerShape(4.dp),
            onClick = {
                val numbers = input.split(",").mapNotNull { it.trim().toDoubleOrNull() }.sorted()
                if (numbers.isNotEmpty()) {
                    val mean = numbers.average()
                    val variance = numbers.map { (it - mean).pow(2) }.average()
                    val median = if (numbers.size % 2 == 0) (numbers[numbers.size / 2 - 1] + numbers[numbers.size / 2]) / 2.0 else numbers[numbers.size / 2]
                    result = "Mean: %.2f\nMedian: %.2f\nVariance: %.2f".format(mean, median, variance)
                }
            }
        ) { Text("PROCESS DATA") }
        Text(result, color = Color(0xFF34D399), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun MatrixPreview() {
    CalculatorTheme(dynamicColor = false) {
        Surface(color = Color(0xFF020617), modifier = Modifier.fillMaxSize()) {
            MatrixCalculatorUI()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsPreview() {
    CalculatorTheme(dynamicColor = false) {
        Surface(color = Color(0xFF020617), modifier = Modifier.fillMaxSize()) {
            StatisticsCalculatorUI()
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun CalculatorPreview() {
    CalculatorTheme(dynamicColor = false) {
        // Wrap in a Box to ensure proper layout sizing in Preview
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF020617))) {
            CalculatorApp()
        }
    }
}
