package com.ollainteligente.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ollainteligente.data.entities.Olla
import com.ollainteligente.ui.components.AnimatedFloatingActionButton
import com.ollainteligente.ui.components.GradientCard
import com.ollainteligente.ui.components.ModernTextField
import com.ollainteligente.ui.components.InfoChip
import com.ollainteligente.ui.components.EmptyState
import com.ollainteligente.ui.theme.*
import com.ollainteligente.viewmodel.OllaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OllasScreen(
    onNavigateBack: () -> Unit,
    ollaViewModel: OllaViewModel = viewModel()
) {
    val ollas by ollaViewModel.ollas.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var ollaToEdit by remember { mutableStateOf<Olla?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ollas Comunes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            AnimatedFloatingActionButton(
                onClick = {
                    ollaToEdit = null
                    showDialog = true
                },
                icon = Icons.Default.Add
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (ollas.isEmpty()) {
                EmptyState(
                    message = "No hay ollas registradas",
                    icon = Icons.Default.Restaurant,
                    onAction = { showDialog = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ollas, key = { it.id }) { olla ->
                        OllaCard(
                            olla = olla,
                            onEdit = {
                                ollaToEdit = olla
                                showDialog = true
                            },
                            onDelete = { ollaViewModel.deleteOlla(olla) }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            OllaDialog(
                olla = ollaToEdit,
                onDismiss = { showDialog = false },
                onSave = { olla ->
                    if (ollaToEdit == null) {
                        ollaViewModel.insertOlla(olla)
                    } else {
                        ollaViewModel.updateOlla(olla)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun OllaCard(
    olla: Olla,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    GradientCard(
        gradient = GradientPrimary,
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = olla.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoChip(
                        icon = Icons.Default.People,
                        text = "${olla.personas} personas"
                    )
                    InfoChip(
                        icon = Icons.Default.AttachMoney,
                        text = "S/ ${String.format("%.2f", olla.presupuesto)}"
                    )
                }
            }

            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Olla") },
            text = { Text("¿Estás seguro de eliminar '${olla.nombre}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun OllaDialog(
    olla: Olla?,
    onDismiss: () -> Unit,
    onSave: (Olla) -> Unit
) {
    var nombre by remember { mutableStateOf(olla?.nombre ?: "") }
    var personas by remember { mutableStateOf(olla?.personas?.toString() ?: "") }
    var presupuesto by remember { mutableStateOf(olla?.presupuesto?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (olla == null) "Nueva Olla Común" else "Editar Olla",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ModernTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre de la olla",
                    leadingIcon = {
                        Icon(Icons.Default.Restaurant, null)
                    }
                )

                ModernTextField(
                    value = personas,
                    onValueChange = { personas = it },
                    label = "Cantidad de personas",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = {
                        Icon(Icons.Default.People, null)
                    }
                )

                ModernTextField(
                    value = presupuesto,
                    onValueChange = { presupuesto = it },
                    label = "Presupuesto semanal (S/)",
                    keyboardType = KeyboardType.Decimal,
                    leadingIcon = {
                        Icon(Icons.Default.AttachMoney, null)
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && personas.isNotBlank() && presupuesto.isNotBlank()) {
                        onSave(
                            Olla(
                                id = olla?.id ?: 0,
                                nombre = nombre,
                                personas = personas.toIntOrNull() ?: 0,
                                presupuesto = presupuesto.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}