package com.ollainteligente.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ollainteligente.data.entities.Receta
import com.ollainteligente.ui.components.AnimatedFloatingActionButton
import com.ollainteligente.ui.components.GradientCard
import com.ollainteligente.ui.components.ModernTextField
import com.ollainteligente.ui.components.InfoChip
import com.ollainteligente.ui.components.EmptyState
import com.ollainteligente.ui.theme.*
import com.ollainteligente.utils.Constants
import com.ollainteligente.utils.IngredientesParser
import com.ollainteligente.viewmodel.RecetaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetasScreen(
    onNavigateBack: () -> Unit,
    recetaViewModel: RecetaViewModel = viewModel()
) {
    val recetas by recetaViewModel.recetas.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var recetaToEdit by remember { mutableStateOf<Receta?>(null) }
    var filtroTipo by remember { mutableStateOf<String?>(null) }

    val recetasFiltradas = if (filtroTipo == null) {
        recetas
    } else {
        recetas.filter { it.tipo == filtroTipo }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetas", fontWeight = FontWeight.Bold) },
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
                    recetaToEdit = null
                    showDialog = true
                },
                icon = Icons.Default.Add
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filtros
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filtroTipo == null,
                        onClick = { filtroTipo = null },
                        label = { Text("Todas") }
                    )
                }
                items(Constants.TIPOS_RECETA) { tipo ->
                    FilterChip(
                        selected = filtroTipo == tipo,
                        onClick = { filtroTipo = tipo },
                        label = { Text(tipo.capitalize()) }
                    )
                }
            }

            if (recetasFiltradas.isEmpty()) {
                EmptyState(
                    message = "No hay recetas registradas",
                    icon = Icons.Default.MenuBook,
                    onAction = { showDialog = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recetasFiltradas, key = { it.id }) { receta ->
                        RecetaCard(
                            receta = receta,
                            onEdit = {
                                recetaToEdit = receta
                                showDialog = true
                            },
                            onDelete = { recetaViewModel.deleteReceta(receta) }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            RecetaDialog(
                receta = recetaToEdit,
                onDismiss = { showDialog = false },
                onSave = { receta ->
                    if (recetaToEdit == null) {
                        recetaViewModel.insertReceta(receta)
                    } else {
                        recetaViewModel.updateReceta(receta)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun RecetaCard(
    receta: Receta,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val colorTipo = when (receta.tipo.lowercase()) {
        "sopa" -> ColorSopa
        "segundo" -> ColorSegundo
        "vegetariano" -> ColorVegetariano
        "entrada" -> ColorEntrada
        else -> Primary
    }

    GradientCard(
        gradient = listOf(colorTipo, colorTipo.copy(alpha = 0.8f)),
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = receta.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = receta.tipo.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InfoChip(
                        icon = Icons.Default.AttachMoney,
                        text = "S/ ${String.format("%.2f", receta.costoPorPersona)}/persona"
                    )
                    InfoChip(
                        icon = Icons.Default.LocalFireDepartment,
                        text = "${receta.calorias} kcal"
                    )
                }

                // Ingredientes expandibles
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.3f),
                            thickness = 1.dp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Text(
                            text = "📦 Ingredientes por persona:",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val ingredientes = IngredientesParser.parsearIngredientes(receta.ingredientes, 1)
                        ingredientes.forEach { ingrediente ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• ${ingrediente.nombre}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = IngredientesParser.formatearCantidad(ingrediente.cantidadPorPersona),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Toca el ícono de editar para modificar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = Color.White.copy(alpha = 0.8f)
                    )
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
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Receta") },
            text = { Text("¿Estás seguro de eliminar '${receta.nombre}'?") },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetaDialog(
    receta: Receta?,
    onDismiss: () -> Unit,
    onSave: (Receta) -> Unit
) {
    var nombre by remember { mutableStateOf(receta?.nombre ?: "") }
    var costo by remember { mutableStateOf(receta?.costoPorPersona?.toString() ?: "") }
    var calorias by remember { mutableStateOf(receta?.calorias?.toString() ?: "") }
    var ingredientes by remember { mutableStateOf(receta?.ingredientes ?: "") }
    var tipoSeleccionado by remember { mutableStateOf(receta?.tipo ?: "segundo") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (receta == null) "Nueva Receta" else "Editar Receta",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ModernTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre del plato",
                    leadingIcon = {
                        Icon(Icons.Default.Restaurant, null)
                    }
                )

                ModernTextField(
                    value = costo,
                    onValueChange = { costo = it },
                    label = "Costo por persona (S/)",
                    keyboardType = KeyboardType.Decimal,
                    leadingIcon = {
                        Icon(Icons.Default.AttachMoney, null)
                    }
                )

                ModernTextField(
                    value = calorias,
                    onValueChange = { calorias = it },
                    label = "Calorías aproximadas",
                    keyboardType = KeyboardType.Number,
                    leadingIcon = {
                        Icon(Icons.Default.LocalFireDepartment, null)
                    }
                )

                // Dropdown para tipo
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = tipoSeleccionado.capitalize(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de receta") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        Constants.TIPOS_RECETA.forEach { tipo ->
                            DropdownMenuItem(
                                text = { Text(tipo.capitalize()) },
                                onClick = {
                                    tipoSeleccionado = tipo
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                ModernTextField(
                    value = ingredientes,
                    onValueChange = { ingredientes = it },
                    label = "Ingredientes (formato: nombre:cantidad)",
                    singleLine = false,
                    leadingIcon = {
                        Icon(Icons.Default.ShoppingCart, null)
                    }
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "💡 Formato de ingredientes:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "arroz:0.15,pollo:0.20,cebolla:0.05",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "(cantidad en kg por persona)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && costo.isNotBlank() &&
                        calorias.isNotBlank() && ingredientes.isNotBlank()) {
                        onSave(
                            Receta(
                                id = receta?.id ?: 0,
                                nombre = nombre,
                                costoPorPersona = costo.toDoubleOrNull() ?: 0.0,
                                calorias = calorias.toIntOrNull() ?: 0,
                                ingredientes = ingredientes,
                                tipo = tipoSeleccionado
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
