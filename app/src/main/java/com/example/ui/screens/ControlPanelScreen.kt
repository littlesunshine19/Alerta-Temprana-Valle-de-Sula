package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StationEntity
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlPanelScreen(
    stations: List<StationEntity>,
    initialSelectedStationId: String?,
    onUpdateStatus: (id: String, newStatus: String, level: Double) -> Unit
) {
    var selectedStation by remember(stations, initialSelectedStationId) {
        mutableStateOf(
            stations.find { it.id == initialSelectedStationId } ?: stations.firstOrNull()
        )
    }

    var tempLevel by remember(selectedStation) {
        mutableStateOf(selectedStation?.level?.toFloat() ?: 2.0f)
    }

    // Calcular estado en tiempo real con respecto al slider
    val calculatedStatus = when {
        tempLevel >= 4.0f -> "red"
        tempLevel >= 3.0f -> "yellow"
        else -> "green"
    }

    val statusLabel = when (calculatedStatus) {
        "red" -> "ALERTA ROJA (Crecida > 4.0m)"
        "yellow" -> "ALERTA AMARILLA (3.0m - 4.0m)"
        else -> "NORMAL (< 3.0m)"
    }

    val statusColor = when (calculatedStatus) {
        "red" -> Color(0xFFFFB4AB)
        "yellow" -> Color(0xFFFFDAA0)
        else -> Color(0xFFB1D18A)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Simulador y Control de Nivel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Prueba de transiciones Verde -> Amarillo -> Rojo", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1C1E))
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF303133)),
                    border = BorderStroke(1.dp, Color(0xFF43474E)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD0E4FF))
                        Text(
                            text = "Seleccione una estación abajo y ajuste su nivel de agua. Si eleva el estado a ROJO, se activará la verificación Anti-Spam de 5 minutos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E2E6)
                        )
                    }
                }
            }

            // Estación Seleccionada Editor
            selectedStation?.let { st ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3133)),
                        border = BorderStroke(1.dp, Color(0xFF43474E))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Estación Activa en Editor:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${st.id} - ${st.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ubicación: ${st.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Telemetría Slider
                            Surface(
                                color = statusColor.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "Nivel del Río (Simulado):", fontWeight = FontWeight.Medium)
                                        Text(
                                            text = "${((tempLevel * 100).roundToInt() / 100f)} m",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = statusColor
                                        )
                                    }

                                    Text(
                                        text = "Estado Resultante: $statusLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor
                                    )

                                    Slider(
                                        value = tempLevel,
                                        onValueChange = { tempLevel = it },
                                        valueRange = 0.0f..7.0f,
                                        steps = 70,
                                        colors = SliderDefaults.colors(
                                            thumbColor = statusColor,
                                            activeTrackColor = statusColor
                                        )
                                    )
                                }
                            }

                            // Presets Rápidos
                            Text("Accesos Rápidos de Simulación:", style = MaterialTheme.typography.labelSmall)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { tempLevel = 2.1f },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🟢 Normal", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { tempLevel = 3.6f },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🟡 Amarillo", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { tempLevel = 4.8f },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB4AB), contentColor = Color(0xFF690005))
                                ) {
                                    Text("🔴 Crecida", fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    onUpdateStatus(
                                        st.id,
                                        calculatedStatus,
                                        ((tempLevel * 100).roundToInt() / 100.0)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0E4FF), contentColor = Color(0xFF1A1C1E))
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("APLICAR CAMBIO EN BASE DE DATOS", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Lista para elegir otra estación
            item {
                Text(
                    text = "Seleccionar Otra Estación CENAOS (${stations.size}):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(stations, key = { it.id }) { st ->
                val isSelected = selectedStation?.id == st.id
                val badgeColor = when (st.status) {
                    "red" -> Color(0xFFFFB4AB)
                    "yellow" -> Color(0xFFFFDAA0)
                    else -> Color(0xFFB1D18A)
                }
                Card(
                    onClick = {
                        selectedStation = st
                        tempLevel = st.level.toFloat()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF303133) else Color(0xFF2E3133)
                    ),
                    border = BorderStroke(1.dp, if (isSelected) Color(0xFFD0E4FF) else Color(0xFF43474E)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${st.id} - ${st.name}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(text = st.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = badgeColor.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${st.level}m [${st.status.uppercase()}]",
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
