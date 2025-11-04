package com.example.hydrify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hydrify.form.HydrationFormState
import com.example.hydrify.form.HydrationFormViewModel
import com.example.hydrify.form.HydrationSubmissionResult
import com.example.hydrify.ui.theme.HydrifyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HydrifyTheme {
                HydrifyApp()
            }
        }
    }
}

@Composable
fun HydrifyApp(viewModel: HydrationFormViewModel = viewModel()) {
    val state by viewModel.state

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            HydrationForm(
                state = state,
                onFirstNameChanged = viewModel::onFirstNameChanged,
                onLastNameChanged = viewModel::onLastNameChanged,
                onDateChanged = viewModel::onDateChanged,
                onGlassSizeChanged = viewModel::onGlassSizeChanged,
                onGlassCountChanged = viewModel::onGlassCountChanged,
                onSubmit = viewModel::onSubmit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrationForm(
    state: HydrationFormState,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onDateChanged: (String) -> Unit,
    onGlassSizeChanged: (String) -> Unit,
    onGlassCountChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Catatan Minum Air",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = state.firstName,
            onValueChange = onFirstNameChanged,
            label = { Text("Nama Depan") },
            modifier = Modifier.fillMaxWidth(),
            isError = state.firstNameError != null,
            supportingText = state.firstNameError?.let {
                { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )

        OutlinedTextField(
            value = state.lastName,
            onValueChange = onLastNameChanged,
            label = { Text("Nama Belakang") },
            modifier = Modifier.fillMaxWidth(),
            isError = state.lastNameError != null,
            supportingText = state.lastNameError?.let {
                { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )

        OutlinedTextField(
            value = state.date,
            onValueChange = onDateChanged,
            label = { Text("Tanggal (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            isError = state.dateError != null,
            supportingText = state.dateError?.let {
                { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )

        OutlinedTextField(
            value = state.glassSizeMl,
            onValueChange = onGlassSizeChanged,
            label = { Text("Ukuran Gelas (ml)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            isError = state.glassSizeError != null,
            supportingText = state.glassSizeError?.let {
                { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )

        OutlinedTextField(
            value = state.glassCount,
            onValueChange = onGlassCountChanged,
            label = { Text("Jumlah Gelas") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            isError = state.glassCountError != null,
            supportingText = state.glassCountError?.let {
                { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )

        Button(
            onClick = onSubmit,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Simpan Catatan")
        }

        state.submissionResult?.let { result ->
            Spacer(modifier = Modifier.height(8.dp))
            SubmissionSummary(result = result)
        }
    }
}

@Composable
private fun SubmissionSummary(result: HydrationSubmissionResult) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Ringkasan",
            style = MaterialTheme.typography.titleMedium
        )
        Text("Nama Lengkap: ${result.fullName}")
        Text("Tanggal: ${result.date}")
        Text("Total Air: ${result.totalWaterMl} ml")
    }
}

@Preview(showBackground = true)
@Composable
fun HydrifyAppPreview() {
    HydrifyTheme {
        HydrationForm(
            state = HydrationFormState(
                firstName = "Budi",
                lastName = "Santoso",
                date = "2024-10-01",
                glassSizeMl = "250",
                glassCount = "8",
                submissionResult = HydrationSubmissionResult(
                    fullName = "Budi Santoso",
                    date = "1 Oktober 2024",
                    totalWaterMl = 2000
                )
            ),
            onFirstNameChanged = {},
            onLastNameChanged = {},
            onDateChanged = {},
            onGlassSizeChanged = {},
            onGlassCountChanged = {},
            onSubmit = {}
        )
    }
}
