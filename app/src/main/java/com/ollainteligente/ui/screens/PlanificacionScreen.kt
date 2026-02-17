package com.ollainteligente.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ollainteligente.data.entities.Olla
import com.ollainteligente.ui.components.GradientCard
import com.ollainteligente.ui.components.InfoChip
import com.ollainteligente.ui.components.InfoChipDark
import com.ollainteligente.ui.components.ConfettiEffect
import com.ollainteligente.ui.theme.*
import com.ollainteligente.utils.MenuGenerator
import com.ollainteligente.viewmodel.MenuViewModel
import com.ollainteligente.viewmodel.OllaViewModel
import com.ollainteligente.viewmodel.RecetaViewModel
import kotlinx.coroutines.launch
import com.ollainteligente.utils.IngredientesParser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanificacionScreen(
    onNavigateBack: () -> Unit,
    ollaViewModel: OllaViewModel = viewModel(),
    recetaViewModel: RecetaViewModel = viewModel(),
    menuViewModel: MenuViewModel = viewModel()
) {
    val ollas by ollaViewModel.ollas.collectAsState()
    val recetas by recetaViewModel.recetas.collectAsState()

    var ollaSeleccionada by remember { mutableStateOf<Olla?>(null) }
    var showOllaSelector by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }

    val menu by (ollaSeleccionada?.let {
        menuViewModel.getMenuByOlla(it.id).collectAsState(initial = emptyList())
    } ?: remember { mutableStateOf(emptyList()) })

    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Planificación Semanal", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, "Volver")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Selector de Olla
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { showOllaSelector = true },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Olla Seleccionada",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                ollaSeleccionada?.nombre ?: "Selecciona una olla",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (ollaSeleccionada != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    InfoChipDark(
                                        icon = Icons.Default.People,
                                        text = "${ollaSeleccionada!!.personas} personas"
                                    )
                                    InfoChipDark(
                                        icon = Icons.Default.AttachMoney,
                                        text = "S/ ${String.format("%.2f", ollaSeleccionada!!.presupuesto)}"
                                    )
                                }
                            }
                        }
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Seleccionar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (ollaSeleccionada != null && menu.isEmpty()) {
                    // Botón de generar menú
                    Button(
                        onClick = {
                            isGenerating = true
                            scope.launch {
                                menuViewModel.generarMenuAutomatico(ollaSeleccionada!!)
                                kotlinx.coroutines.delay(1000)
                                isGenerating = false
                                showConfetti = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isGenerating
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Generando menú...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generar Menú Automático")
                        }
                    }
                }

                if (menu.isNotEmpty() && ollaSeleccionada != null) {
                    // Mostrar menú generado
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Resumen
                        val costoTotal = MenuGenerator.calcularCostoTotal(
                            menu,
                            recetas,
                            ollaSeleccionada!!.personas
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (costoTotal <= ollaSeleccionada!!.presupuesto)
                                    ColorSegundo.copy(alpha = 0.2f)
                                else
                                    ColorSopa.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "Costo Total Semanal",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "S/ ${String.format("%.2f", costoTotal)}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (costoTotal <= ollaSeleccionada!!.presupuesto)
                                                ColorSegundo
                                            else
                                                ColorSopa
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (costoTotal <= ollaSeleccionada!!.presupuesto)
                                                    ColorSegundo
                                                else
                                                    ColorSopa
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (costoTotal <= ollaSeleccionada!!.presupuesto)
                                                Icons.Default.CheckCircle
                                            else
                                                Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = (costoTotal / ollaSeleccionada!!.presupuesto).toFloat().coerceIn(0f, 1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (costoTotal <= ollaSeleccionada!!.presupuesto)
                                        ColorSegundo
                                    else
                                        ColorSopa,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "Presupuesto: S/ ${String.format("%.2f", ollaSeleccionada!!.presupuesto)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Menú semanal
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(menu) { menuItem ->
                                val receta = recetas.find { it.id == menuItem.idReceta }
                                if (receta != null) {
                                    MenuDiaCard(
                                        dia = menuItem.dia,
                                        receta = receta,
                                        personas = ollaSeleccionada!!.personas
                                    )
                                }
                            }

                            item {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            menuViewModel.generarMenuAutomatico(ollaSeleccionada!!)
                                            kotlinx.coroutines.delay(500)
                                            showConfetti = true
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .height(56.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Secondary
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Regenerar Menú")
                                }
                            }
                        }
                    }
                }
            }

            if (showOllaSelector) {
                OllaSelectorDialog(
                    ollas = ollas,
                    onDismiss = { showOllaSelector = false },
                    onSelect = { olla ->
                        ollaSeleccionada = olla
                        showOllaSelector = false
                    }
                )
            }
        }

        // CONFETTI EFFECT - DEBE ESTAR FUERA DEL SCAFFOLD
        if (showConfetti) {
            ConfettiEffect(
                modifier = Modifier.fillMaxSize(),
                isActive = showConfetti,
                onFinished = { showConfetti = false }
            )
        }
    }
}

@Composable
fun MenuDiaCard(
    dia: String,
    receta: com.ollainteligente.data.entities.Receta,
    personas: Int
) {
    var expanded by remember { mutableStateOf(false) }

    val colorTipo = when (receta.tipo.lowercase()) {
        "sopa" -> ColorSopa
        "segundo" -> ColorSegundo
        "vegetariano" -> ColorVegetariano
        "entrada" -> ColorEntrada
        else -> Primary
    }

    val costoTotal = receta.costoPorPersona * personas

    GradientCard(
        gradient = listOf(colorTipo, colorTipo.copy(alpha = 0.8f)),
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dia.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = receta.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoChip(
                        icon = Icons.Default.AttachMoney,
                        text = "S/ ${String.format("%.2f", costoTotal)}"
                    )
                    InfoChip(
                        icon = Icons.Default.LocalFireDepartment,
                        text = "${receta.calorias} kcal/persona"
                    )
                    InfoChip(
                        icon = Icons.Default.People,
                        text = "$personas personas"
                    )
                }

                // Lista de ingredientes totales expandible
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
                            text = "🛒 Ingredientes totales para $personas personas:",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val ingredientes = IngredientesParser.parsearIngredientes(receta.ingredientes, personas)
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
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = IngredientesParser.formatearCantidad(ingrediente.cantidadTotal),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "💡 Toca la tarjeta para ver/ocultar ingredientes",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OllaSelectorDialog(
    ollas: List<Olla>,
    onDismiss: () -> Unit,
    onSelect: (Olla) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Selecciona una Olla", fontWeight = FontWeight.Bold)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ollas) { olla ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(olla) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    olla.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "${olla.personas} personas • S/ ${String.format("%.2f", olla.presupuesto)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}