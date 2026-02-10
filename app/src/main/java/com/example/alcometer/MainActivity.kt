package com.example.alcometer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alcometer.ui.theme.AlcometerTheme
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.toSize



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AlcometerTheme {
                AlcometerApp()
            }
        }
    }
}

@Composable
fun AlcometerApp() {

    var weightInput by rememberSaveable { mutableStateOf("") }
    var isMale by rememberSaveable { mutableStateOf(true) }
    var bottles by rememberSaveable { mutableStateOf(0) }
    var hours by rememberSaveable { mutableStateOf(0) }
    var result by rememberSaveable { mutableStateOf(0.0) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Heading("Alcometer")

        WeightField(
            value = weightInput,
            onValueChange = { weightInput = it }
        )

        GenderChoices(
            male = isMale,
            setGender = { isMale = it }
        )

        BottleDropdown { bottles = it }
        HourDropdown { hours = it }

        Text(
            text = String.format(Locale.US, "%.2f", result),
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        CalculateAlcohol(
            weight = weightInput.toIntOrNull() ?: 0,
            bottles = bottles,
            hours = hours,
            male = isMale,
            setResult = { result = it }
        )
    }
}

@Composable
fun Heading(title: String) {
    Text(
        text = title,
        fontSize = 24.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun WeightField(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Enter weight") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun GenderChoices(male: Boolean, setGender: (Boolean) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = male,
                onClick = { setGender(true) }
            )
            Text("Male")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = !male,
                onClick = { setGender(false) }
            )
            Text("Female")
        }
    }
}
@Composable
fun BottleDropdown(onSelect: (Int) -> Unit) {

    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("Select bottles") }
    var textFieldSize by remember { mutableStateOf(Size.Zero) }

    val icon = if (expanded)
        Icons.Filled.KeyboardArrowUp
    else
        Icons.Filled.KeyboardArrowDown

    val items = (0..10).toList()

    Column {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size.toSize()
                },
            label = { Text("Select bottles") },
            trailingIcon = {
                Icon(
                    icon,
                    contentDescription = null,
                    Modifier.clickable { expanded = !expanded }
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(
                with(LocalDensity.current) { textFieldSize.width.toDp() }
            )
        ) {
            items.forEach { value ->
                DropdownMenuItem(
                    text = { Text(value.toString()) },
                    onClick = {
                        selectedText = value.toString()
                        onSelect(value)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun HourDropdown(onSelect: (Int) -> Unit) {

    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("Select hours") }
    var textFieldSize by remember { mutableStateOf(Size.Zero) }

    val icon = if (expanded)
        Icons.Filled.KeyboardArrowUp
    else
        Icons.Filled.KeyboardArrowDown

    val items = (0..10).toList()

    Column {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size.toSize()
                },
            label = { Text("Select hours") },
            trailingIcon = {
                Icon(
                    icon,
                    contentDescription = null,
                    Modifier.clickable { expanded = !expanded }
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(
                with(LocalDensity.current) { textFieldSize.width.toDp() }
            )
        ) {
            items.forEach { value ->
                DropdownMenuItem(
                    text = { Text(value.toString()) },
                    onClick = {
                        selectedText = value.toString()
                        onSelect(value)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun CalculateAlcohol(
    weight: Int,
    bottles: Int,
    hours: Int,
    male: Boolean,
    setResult: (Double) -> Unit
) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            if (weight == 0) {
                setResult(0.0)
                return@Button
            }

            val litres = bottles * 0.33
            val grams = litres * 8 * 4.5
            val burning = weight / 10.0
            val gramsLeft = grams - burning * hours

            val bac =
                if (gramsLeft <= 0) 0.0
                else if (male)
                    gramsLeft / (weight * 0.7)
                else
                    gramsLeft / (weight * 0.6)

            setResult(bac)
        }
    ) {
        Text("CALCULATE")
    }
}
