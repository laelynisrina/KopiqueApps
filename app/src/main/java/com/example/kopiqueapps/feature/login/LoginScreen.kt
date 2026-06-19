package com.example.kopiqueapps.feature.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kopiqueapps.core.SessionManager
import com.example.kopiqueapps.core.UserData
import com.example.kopiqueapps.ui.theme.Purple
import androidx.compose.ui.platform.LocalContext
import com.example.kopiqueapps.core.PreferenceManager

@Composable
fun LoginScreen(onLoginSuccess: (Boolean) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF3EEFF)).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("☕", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Kopique", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
        Text("Coffee Shop", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = username, onValueChange = { username = it },
            placeholder = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            placeholder = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            singleLine = true
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val user = UserData.login(
                    username.trim(),
                    password.trim()
                )

                if (user != null) {

                    SessionManager.login(
                        user.username,
                        user.role
                    )

                    PreferenceManager.saveLogin(
                        context,
                        user.username,
                        user.role
                    )

                    onLoginSuccess(
                        user.role == "admin"
                    )

                } else {

                    errorMessage = "Username atau password salah!"
                }
            },

            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) { Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }

        Spacer(modifier = Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7FF))) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Demo Akun:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Purple)
                Text("👤 Customer: customer / 1234", fontSize = 11.sp, color = Color.Gray)
                Text("🔧 Admin: admin / admin123", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}