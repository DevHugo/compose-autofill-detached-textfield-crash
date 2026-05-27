package com.example.reproducer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ReproducerScreen()
                }
            }
        }
    }
}

@Composable
fun ReproducerScreen() {
    var showTextField by remember { mutableStateOf(true) }
    val focusRequester = remember { FocusRequester() }

    // Collapsed cursor at end — this is required for canShowAutofillMenuItem() to return true.
    // When selection is a range (long-press result), Autofill item is hidden.
    var fieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = "user@example.com",
                selection = TextRange("user@example.com".length), // collapsed cursor at end
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Autofill crash reproducer", style = MaterialTheme.typography.titleLarge)

        Text(
            text = if (showTextField)
                "1. Tap the field to focus it\n" +
                "2. Long-press to get the cursor toolbar with Autofill\n" +
                "3. Tap 'Navigate Away'\n" +
                "4. Immediately tap 'Autofill' in the still-visible toolbar"
            else
                "TextField DETACHED. Tap Autofill in the floating toolbar NOW.",
            style = MaterialTheme.typography.bodyMedium,
        )

        if (showTextField) {
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
        } else {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "TextField DETACHED",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }

        Button(
            onClick = { showTextField = false },
            enabled = showTextField,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Navigate Away (detaches TextField)")
        }

        Button(
            onClick = {
                showTextField = true
                fieldValue = TextFieldValue(
                    text = "user@example.com",
                    selection = TextRange("user@example.com".length),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Reset")
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
