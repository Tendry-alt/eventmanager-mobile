package com.eventmanagement.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.graphics.decodeBitmap
import android.graphics.BitmapFactory
import android.util.Base64

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketScreen(
    eventId: String,
    navController: NavController,
    viewModel: TicketViewModel = viewModel(factory = TicketViewModelFactory(navController.context))
) {
    val qrCodeState = viewModel.qrCode.collectAsState()
    val isLoadingState = viewModel.isLoading.collectAsState()
    val errorMessageState = viewModel.errorMessage.collectAsState()

    val qrCode = qrCodeState.value
    val isLoading = isLoadingState.value
    val errorMessage = errorMessageState.value

    var qrBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(qrCode) {
        if (qrCode != null) {
            try {
                val decodedBytes = Base64.decode(qrCode, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                qrBitmap = bitmap.asImageBitmap()
                Log.d("TicketScreen", "Bitmap converti avec succès")
            } catch (e: Exception) {
                Log.e("TicketScreen", "Erreur conversion bitmap: ${e.message}")
            }
        }
    }

    LaunchedEffect(Unit) {
        Log.d("TicketScreen", "=== TICKETSCREEN CHARGÉ ===")
        Log.d("TicketScreen", "EventId reçu: '$eventId'")
        val id = eventId.toLongOrNull()
        if (id != null) {
            viewModel.generateTicket(id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mon Ticket") },
                navigationIcon = {
                    TextButton(onClick = { navController.navigateUp() }) {
                        Text("Retour")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Génération du ticket en cours...")
                    }
                }
                errorMessage != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { navController.navigateUp() }) {
                            Text("Retour")
                        }
                    }
                }
                qrBitmap != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Présentez ce QR Code à l'entrée",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Image(
                            bitmap = qrBitmap!!,
                            contentDescription = "QR Code du ticket",
                            modifier = Modifier.size(300.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Ticket valable une seule fois",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    Text("Initialisation...")
                }
            }
        }
    }
}