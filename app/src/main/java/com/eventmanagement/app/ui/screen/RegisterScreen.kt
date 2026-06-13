package com.eventmanagement.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModelFactory(navController.context))
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    val configuredIp = sharedPref.getString("backend_ip", "192.168.1.100") ?: "192.168.1.100"

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }

    Log.d("RegisterScreen", "=== REGISTER SCREEN COMPOSED ===")
    Log.d("RegisterScreen", "Serveur configuré: $configuredIp")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Créer un compte") },
                navigationIcon = {
                    TextButton(onClick = {
                        Log.d("RegisterScreen", "Navigation retour")
                        navController.navigateUp()
                    }) {
                        Text("Retour")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Inscription",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Créez votre compte pour accéder aux événements",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Affichage de l'IP configurée
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                )
            ) {
                Text(
                    text = "📡 Serveur configuré: $configuredIp",
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1565C0)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { newValue ->
                    email = newValue
                    Log.d("RegisterScreen", "Email changé: $newValue")
                },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { newValue ->
                    password = newValue
                    Log.d("RegisterScreen", "Password changé")
                },
                label = { Text("Mot de passe") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Minimum 6 caractères",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { newValue ->
                    confirmPassword = newValue
                    Log.d("RegisterScreen", "ConfirmPassword changé")
                },
                label = { Text("Confirmer le mot de passe") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (message != null) {
                Text(
                    text = message!!,
                    color = if (isSuccess) Color.Green else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    Log.d("RegisterScreen", "=== BOUTON S'INSCRIRE CLIQUE ===")
                    Log.d("RegisterScreen", "Email: $email")
                    Log.d("RegisterScreen", "Password length: ${password.length}")
                    Log.d("RegisterScreen", "Server IP: $configuredIp")

                    if (password != confirmPassword) {
                        Log.d("RegisterScreen", "Erreur: mots de passe différents")
                        message = "Les mots de passe ne correspondent pas"
                        isSuccess = false
                        return@Button
                    }
                    if (password.length < 6) {
                        Log.d("RegisterScreen", "Erreur: mot de passe trop court")
                        message = "Le mot de passe doit contenir au moins 6 caractères"
                        isSuccess = false
                        return@Button
                    }
                    if (email.isBlank()) {
                        Log.d("RegisterScreen", "Erreur: email vide")
                        message = "L'email est requis"
                        isSuccess = false
                        return@Button
                    }
                    isLoading = true
                    message = null
                    Log.d("RegisterScreen", "Appel de viewModel.register avec IP: $configuredIp")
                    viewModel.register(email, password, configuredIp) { success, msg ->
                        Log.d("RegisterScreen", "Réponse callback: success=$success, msg=$msg")
                        isLoading = false
                        message = msg
                        isSuccess = success
                        if (success) {
                            Log.d("RegisterScreen", "Redirection vers login")
                            navController.navigate("login") {
                                popUpTo("register") { inclusive = true }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("S'inscrire")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = {
                Log.d("RegisterScreen", "Navigation vers login depuis lien")
                navController.navigate("login")
            }) {
                Text("Déjà un compte ? Se connecter")
            }
        }
    }
}