package com.example.recipebook.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun ResetSetNewPasswordScreen(authVm: AuthViewModel, onDone: () -> Unit) {
    val state by authVm.state.collectAsState()
    var newPass by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Новый пароль", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = newPass, onValueChange = { newPass = it },
            label = { Text("Введите новый пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.info?.let { Text(it) }

        Button(onClick = { authVm.updatePassword(newPass) }, enabled = !state.loading && newPass.length >= 6) {
            Text("Сохранить")
        }
        TextButton(onClick = onDone) { Text("Готово") }
    }
}
