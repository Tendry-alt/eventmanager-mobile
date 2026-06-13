package com.eventmanagement.app.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.eventmanagement.app.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    val scope = rememberCoroutineScope()

    var ipAddress by remember {
        mutableStateOf(sharedPref.getString("backend_ip", "192.168.1.100") ?: "192.168.1.100")
    }
    var port by remember {
        mutableStateOf(sharedPref.getString("backend_port", "8080") ?: "8080")
    }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuration réseau") },
                navigationIcon = {
                    TextButton(onClick = { navController.navigateUp() }) {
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
                text = "Configuration du serveur",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Entrez l'adresse IP du serveur backend",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = ipAddress,
                onValueChange = { ipAddress = it },
                label = { Text("Adresse IP") },
                placeholder = { Text("ex: 192.168.1.45") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = ipAddress.isBlank()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = port,
                onValueChange = { port = it },
                label = { Text("Port") },
                placeholder = { Text("8080") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = port.isBlank()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (ipAddress.isBlank() || port.isBlank()) {
                        message = "Veuillez remplir tous les champs"
                        isError = true
                        return@Button
                    }

                    isTesting = true
                    message = null
                    isError = false

                    val success = RetrofitClient.updateBaseUrl(ipAddress, port)

                    if (success) {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                try {
                                    val apiService = RetrofitClient.getApiService()
                                    val response = apiService.getEvents()
                                    response.isSuccessful
                                } catch (e: Exception) {
                                    Log.e("SettingsScreen", "Erreur: ${e.message}")
                                    false
                                }
                            }

                            isTesting = false

                            if (result) {
                                message = "Connexion réussie !"
                                isError = false
                                navController.navigate("login") {
                                    popUpTo("settings") { inclusive = true }
                                }
                            } else {
                                message = "Connexion impossible. Vérifiez l'IP et le port."
                                isError = true
                            }
                        }
                    } else {
                        isTesting = false
                        message = "Erreur de configuration"
                        isError = true
                    }
                },
                enabled = !isTesting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Tester et sauvegarder")
                }
            }

            if (message != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message!!,
                    color = if (isError) MaterialTheme.colorScheme.error else Color.Green
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Afficher l'URL actuelle
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Configuration actuelle",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "URL: ${RetrofitClient.getCurrentBaseUrl()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Comment trouver l'adresse IP ?",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Ouvrez l'invite de commandes (cmd) sur le PC\n" +
                                "2. Tapez 'ipconfig' et appuyez sur Entrée\n" +
                                "3. Notez l'adresse IPv4 (ex: 192.168.X.X)\n" +
                                "4. Saisissez-la ci-dessus\n" +
                                "5. Le port par défaut est 8080",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}