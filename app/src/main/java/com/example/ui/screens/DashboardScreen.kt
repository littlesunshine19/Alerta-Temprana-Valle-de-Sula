package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StationEntity
import com.example.ui.components.StationCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    stations: List<StationEntity>,
    isTwilioConfigured: Boolean,
    onSendAlertClick: (String) -> Unit,
    onEditLevelClick: (StationEntity) -> Unit,
    onTestSmsClick: () -> Unit,
    onViewReportClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") } // all, green, yellow, red

    val filteredStations = remember(stations, searchQuery, selectedFilter) {
        stations.filter { st ->
            val matchesSearch = searchQuery.isBlank() ||
                    st.name.contains(searchQuery, ignoreCase = true) ||
                    st.location.contains(searchQuery, ignoreCase = true) ||
                    st.id.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                "red" -> st.status.equals("red", ignoreCase = true)
                "yellow" -> st.status.equals("yellow", ignoreCase = true)
                "green" -> st.status.equals("green", ignoreCase = true)
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val redCount = stations.count { it.status.equals("red", ignoreCase = true) }
    val yellowCount = stations.count { it.status.equals("yellow", ignoreCase = true) }
    val greenCount = stations.count { it.status.equals("green", ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Alertas CENAOS / SAMHN",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Monitoreo Hidrometeorológico - Honduras",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onViewReportClick) {
                        Text(
                            text = "📄 Informe Arquitectura",
                            color = Color(0xFFD0E4FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1C1E)
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner con Imagen Generada
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.flood_warning_hero_1785254789565),
                        contentDescription = "Monitoreo CENAOS Honduras",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = Color(0xFF534300),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "SISTEMA ACTIVO En TIEMPO REAL",
                                color = Color(0xFFFFDAA0),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Red Oficial de Crecidas del Río Ulúa, Chamelecón y Litoral",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Barra de Estado / Resumen Numérico
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3133)),
                        border = BorderStroke(1.dp, Color(0xFF43474E)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusCounter("Alerta Roja", redCount, Color(0xFFFFB4AB))
                            StatusCounter("Vigilancia", yellowCount, Color(0xFFFFDAA0))
                            StatusCounter("Nivel Normal", greenCount, Color(0xFFB1D18A))
                        }
                    }

                    // Aviso de Twilio en modo simulación / real
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = if (isTwilioConfigured) Color(0xFF22360D) else Color(0xFF303133),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isTwilioConfigured) Color(0xFFB1D18A) else Color(0xFF43474E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isTwilioConfigured) Icons.Default.Notifications else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (isTwilioConfigured) Color(0xFFB1D18A) else Color(0xFFD0E4FF),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isTwilioConfigured) {
                                    "Twilio REST API Configurado: Los SMS masivos se enviarán a la red de telefonía móvil."
                                } else {
                                    "Modo Simulación Twilio Activo: Puede probar los 10 contactos y la regla anti-spam de 5m sin gastar saldo."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isTwilioConfigured) Color(0xFFB1D18A) else Color(0xFFE2E2E6),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Buscador y Chips de Filtrado
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Buscar río, estación o municipio...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == "all",
                            onClick = { selectedFilter = "all" },
                            label = { Text("Todas (${stations.size})") }
                        )
                        FilterChip(
                            selected = selectedFilter == "red",
                            onClick = { selectedFilter = "red" },
                            label = { Text("🔴 Alertas Rojas ($redCount)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF93000A), selectedLabelColor = Color(0xFFFFB4AB))
                        )
                        FilterChip(
                            selected = selectedFilter == "yellow",
                            onClick = { selectedFilter = "yellow" },
                            label = { Text("🟡 Vigilancia ($yellowCount)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF534300), selectedLabelColor = Color(0xFFFFDAA0))
                        )
                        FilterChip(
                            selected = selectedFilter == "green",
                            onClick = { selectedFilter = "green" },
                            label = { Text("🟢 Normal ($greenCount)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF22360D), selectedLabelColor = Color(0xFFB1D18A))
                        )
                    }
                }
            }

            // Botón de Prueba Rápida al endpoint /send-sms (María López)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3133)),
                    border = BorderStroke(1.dp, Color(0xFF43474E))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Endpoint de Prueba (/send-sms)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE2E2E6)
                            )
                            Text(
                                text = "Envía SMS al +50487778792 (María López) para validar conexión Twilio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFC2C6CF)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = onTestSmsClick,
                            modifier = Modifier.background(Color(0xFFD0E4FF), RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color(0xFF1A1C1E), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Probar SMS", color = Color(0xFF1A1C1E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Lista de Estaciones
            if (filteredStations.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                            Text("No se encontraron estaciones con ese criterio.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                    }
                }
            } else {
                items(filteredStations, key = { it.id }) { station ->
                    StationCard(
                        station = station,
                        onSendAlertClick = onSendAlertClick,
                        onEditLevelClick = onEditLevelClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCounter(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
