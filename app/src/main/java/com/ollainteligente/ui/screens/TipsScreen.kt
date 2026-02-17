package com.ollainteligente.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ollainteligente.ui.components.GradientCard
import com.ollainteligente.ui.theme.*
import com.ollainteligente.viewmodel.TipViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(
    onNavigateBack: () -> Unit,
    tipViewModel: TipViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val tipDelDia by tipViewModel.tipDelDia.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tips Educativos", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tip destacado
            item {
                tipDelDia?.let { tip ->
                    TipDestacadoCard(
                        tip = tip,
                        onRefresh = { tipViewModel.cargarTipAleatorio() }
                    )
                }
            }

            // Título
            item {
                Text(
                    "Categorías",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Tips de nutrición
            item {
                TipExpandibleCard(
                    titulo = "Nutrición",
                    descripcion = "Aprende sobre alimentación balanceada",
                    icon = Icons.Default.LocalDining,
                    gradient = listOf(ColorSegundo, ColorSegundo.copy(alpha = 0.8f)),
                    tips = listOf(
                        "Las menestras (lentejas, frijoles) son excelente fuente de proteína económica",
                        "Combina carbohidratos (arroz) con proteínas (pollo, pescado) y verduras",
                        "Las verduras de colores aportan diferentes vitaminas esenciales",
                        "Incluye al menos 5 porciones de frutas y verduras al día"
                    )
                )
            }

            // Tips de ahorro
            item {
                TipExpandibleCard(
                    titulo = "Ahorro",
                    descripcion = "Tips para optimizar tu presupuesto",
                    icon = Icons.Default.Savings,
                    gradient = GradientPrimary,
                    tips = listOf(
                        "Compra verduras de temporada, son más baratas y frescas",
                        "Haz una lista antes de ir al mercado para evitar gastos innecesarios",
                        "Compra al por mayor cuando hay ofertas de productos no perecibles",
                        "Planifica tus menús semanalmente para aprovechar mejor los ingredientes"
                    )
                )
            }

            // Tips de conservación
            item {
                TipExpandibleCard(
                    titulo = "Conservación",
                    descripcion = "Cómo almacenar alimentos correctamente",
                    icon = Icons.Default.Kitchen,
                    gradient = listOf(ColorVegetariano, ColorVegetariano.copy(alpha = 0.8f)),
                    tips = listOf(
                        "Guarda las verduras en bolsas perforadas en el refrigerador",
                        "Congela las sobras en porciones individuales para uso futuro",
                        "Almacena el arroz y granos en recipientes herméticos",
                        "Separa frutas que maduran rápido (plátanos) de las demás"
                    )
                )
            }
        }
    }
}

@Composable
fun TipDestacadoCard(
    tip: com.ollainteligente.data.entities.Tip,
    onRefresh: () -> Unit
) {
    GradientCard(
        gradient = listOf(ColorEntrada, ColorEntrada.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "TIP DESTACADO",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = tip.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = tip.descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = tip.categoria.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Cambiar tip",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun TipExpandibleCard(
    titulo: String,
    descripcion: String,
    icon: ImageVector,
    gradient: List<Color>,
    tips: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = androidx.compose.ui.graphics.Brush.linearGradient(gradient))
        ) {
            // Encabezado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = titulo,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Colapsar" else "Expandir",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Contenido expandible
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 0.dp)
                        .padding(bottom = 20.dp)
                ) {
                    Divider(
                        color = Color.White.copy(alpha = 0.3f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    tips.forEachIndexed { index, tip ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}