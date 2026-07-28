package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AlertTriggerResult

@Composable
fun AlertResultDialog(
    result: AlertTriggerResult,
    onDismiss: () -> Unit
) {
    val icon = when {
        result.wasSkipped -> Icons.Default.Info
        result.success -> Icons.Default.CheckCircle
        else -> Icons.Default.Warning
    }

    val iconTint = when {
        result.wasSkipped -> Color(0xFFFFDAA0) // Naranja
        result.success -> Color(0xFFB1D18A) // Verde
        else -> Color(0xFFFFB4AB) // Rojo
    }

    val title = when {
        result.wasSkipped -> "⏳ Cooldown Anti-Spam Activo"
        result.success -> "🚨 Alerta SMS Desplegada"
        else -> "⚠️ Error en Envío"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = iconTint),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Entendido / Cerrar", fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
            }
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = result.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )

                if (result.wasSkipped) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF534300)),
                        border = BorderStroke(1.dp, Color(0xFF43474E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "💡 Regla de 5 minutos CENAOS: Para proteger la red de alertas contra spam en crecidas prolongadas, el sistema espera 5 minutos antes de reenviar automáticamente a los 10 contactos. Puede usar el botón manual si requiere forzar una alerta extraordinaria.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFDAA0),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (result.success) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF22360D)),
                        border = BorderStroke(1.dp, Color(0xFF43474E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Contactos notificados:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFB1D18A)
                            )
                            Surface(
                                color = Color(0xFFB1D18A),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${result.recipientCount} SMS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1A1C1E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color(0xFF2E3133)
    )
}
