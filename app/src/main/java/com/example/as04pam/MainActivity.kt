package com.example.as04pam

import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


data class FormUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    // Status validasi
    val isFirstNameError: Boolean = false,
    val isLastNameError: Boolean = false,
    val isEmailError: Boolean = false,
    // hasil submit
    val submittedFullName: String = "",
    val submittedEmail: String = ""
)
class FormViewModel : ViewModel() {

    // Menggunakan backing property untuk StateFlow
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    // event saat ada yg berubah
    fun onFirstNameChange(firstName: String) {
        _uiState.update { currentState ->
            currentState.copy(
                firstName = firstName,
                isFirstNameError = false // Hapus error saat pengguna mengetik
            )
        }
    }

    fun onLastNameChange(lastName: String) {
        _uiState.update { currentState ->
            currentState.copy(
                lastName = lastName,
                isLastNameError = false // Hapus error saat pengguna mengetik
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                isEmailError = false // Hapus error saat pengguna mengetik
            )
        }
    }

    //logika validasi sama submit
    fun onSubmit() {
        val currentState = _uiState.value
        val isFirstNameValid = currentState.firstName.isNotBlank()
        val isLastNameValid = currentState.lastName.isNotBlank()
        val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(currentState.email).matches()

        // Jika semua valid
        if (isFirstNameValid && isLastNameValid && isEmailValid) {
            // ngegabungin data
            val fullName = "${currentState.firstName} ${currentState.lastName}"
            _uiState.update {
                it.copy(
                    submittedFullName = fullName,
                    submittedEmail = currentState.email,
                    isFirstNameError = false,
                    isLastNameError = false,
                    isEmailError = false
                )
            }
        } else {
            // Jika tidak valid, perbarui state untuk menampilkan error
            _uiState.update {
                it.copy(
                    isFirstNameError = !isFirstNameValid,
                    isLastNameError = !isLastNameValid,
                    isEmailError = !isEmailValid,
                    submittedFullName = "", // Hapus hasil submit sebelumnya
                    submittedEmail = ""
                )
            }
        }
    }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Menggunakan tema dasar MaterialTheme
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegistrationFormScreen()
                }
            }
        }
    }
}

//composable screen
@Composable
fun RegistrationFormScreen(
    // Mendapatkan instance viewmodel
    viewModel: FormViewModel = viewModel()
) {
    // Mengamati state dari viewmodel
    // 'uiState' akan otomatis update saat state di viewmodel berubah
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // Agar bisa di-scroll kalau form panjang
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Form Input Data", style = MaterialTheme.typography.headlineMedium)

        // input first name
        OutlinedTextField(
            value = uiState.firstName,
            onValueChange = { viewModel.onFirstNameChange(it) }, // ngirim data ke viewmodel
            label = { Text("Nama Depan") },
            isError = uiState.isFirstNameError, // Tampilkan error berdasarkan state
            supportingText = { if (uiState.isFirstNameError) Text("Nama depan tidak boleh kosong") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
        )

        // input last name
        OutlinedTextField(
            value = uiState.lastName,
            onValueChange = { viewModel.onLastNameChange(it) },
            label = { Text("Nama Belakang") },
            isError = uiState.isLastNameError,
            supportingText = { if (uiState.isLastNameError) Text("Nama belakang tidak boleh kosong") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
        )

        // input email
        OutlinedTextField(
            value = uiState.email,
            onValueChange = { viewModel.onEmailChange(it) },
            label = { Text("Email") },
            isError = uiState.isEmailError,
            supportingText = { if (uiState.isEmailError) Text("Format email tidak valid") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )
        )

        // tombol sumbit
        Button(
            onClick = { viewModel.onSubmit() }, // kirim submitan ke viewmodel
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        // hasil submit
        if (uiState.submittedFullName.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Text("Hasil Submit:", style = MaterialTheme.typography.titleMedium)
            // nampilin nama yg udah digabung
            Text("Nama Lengkap: ${uiState.submittedFullName}")
            Text("Email: ${uiState.submittedEmail}")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrationFormPreview() {
    MaterialTheme {
        RegistrationFormScreen()
    }
}