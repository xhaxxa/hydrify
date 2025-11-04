package com.example.hydrify.form

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class HydrationFormViewModel : ViewModel() {

    private val inputDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }
    private val displayDateFormat = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))

    private val _state = mutableStateOf(HydrationFormState())
    val state: State<HydrationFormState> get() = _state

    fun onFirstNameChanged(value: String) {
        updateState {
            copy(firstName = value, firstNameError = null, submissionResult = null)
        }
    }

    fun onLastNameChanged(value: String) {
        updateState {
            copy(lastName = value, lastNameError = null, submissionResult = null)
        }
    }

    fun onDateChanged(value: String) {
        updateState {
            copy(date = value, dateError = null, submissionResult = null)
        }
    }

    fun onGlassSizeChanged(value: String) {
        updateState {
            copy(glassSizeMl = value, glassSizeError = null, submissionResult = null)
        }
    }

    fun onGlassCountChanged(value: String) {
        updateState {
            copy(glassCount = value, glassCountError = null, submissionResult = null)
        }
    }

    fun onSubmit() {
        val current = _state.value

        val trimmedFirstName = current.firstName.trim()
        val trimmedLastName = current.lastName.trim()

        val firstNameError = if (trimmedFirstName.isEmpty()) {
            "Nama depan wajib diisi"
        } else {
            null
        }

        val lastNameError = if (trimmedLastName.isEmpty()) {
            "Nama belakang wajib diisi"
        } else {
            null
        }

        val parsedDate = tryParseDate(current.date)
        val dateError = if (parsedDate == null) {
            "Gunakan format tanggal YYYY-MM-DD"
        } else {
            null
        }

        val glassSize = current.glassSizeMl.toIntOrNull()
        val glassSizeError = if (glassSize == null || glassSize <= 0) {
            "Ukuran gelas harus berupa angka lebih dari 0"
        } else {
            null
        }

        val glassCount = current.glassCount.toIntOrNull()
        val glassCountError = if (glassCount == null || glassCount <= 0) {
            "Jumlah gelas harus berupa angka lebih dari 0"
        } else {
            null
        }

        val hasError = listOf(
            firstNameError,
            lastNameError,
            dateError,
            glassSizeError,
            glassCountError
        ).any { it != null }

        val submissionResult = if (hasError) {
            null
        } else {
            val fullName = listOf(trimmedFirstName, trimmedLastName).joinToString(" ")
            val totalWater = (glassSize ?: 0) * (glassCount ?: 0)
            HydrationSubmissionResult(
                fullName = fullName,
                date = displayDateFormat.format(parsedDate!!),
                totalWaterMl = totalWater
            )
        }

        _state.value = current.copy(
            firstNameError = firstNameError,
            lastNameError = lastNameError,
            dateError = dateError,
            glassSizeError = glassSizeError,
            glassCountError = glassCountError,
            submissionResult = submissionResult
        )
    }

    private fun tryParseDate(raw: String): java.util.Date? {
        if (raw.isBlank()) return null
        return try {
            inputDateFormat.parse(raw)
        } catch (_: ParseException) {
            null
        }
    }

    private fun updateState(transform: HydrationFormState.() -> HydrationFormState) {
        _state.value = _state.value.transform()
    }
}

data class HydrationFormState(
    val firstName: String = "",
    val lastName: String = "",
    val date: String = "",
    val glassSizeMl: String = "",
    val glassCount: String = "",
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val dateError: String? = null,
    val glassSizeError: String? = null,
    val glassCountError: String? = null,
    val submissionResult: HydrationSubmissionResult? = null
)

data class HydrationSubmissionResult(
    val fullName: String,
    val date: String,
    val totalWaterMl: Int
)
