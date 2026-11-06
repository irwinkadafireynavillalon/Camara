package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BdsDiagnosticEvent
import com.example.data.model.DiagnosticReport
import com.example.data.model.EventSeverity
import com.example.ui.theme.BimetallicDivider
import com.example.ui.theme.BimetallicSkeuomorphicIcon
import com.example.ui.theme.CanvasDarkObsidiana
import com.example.ui.theme.ChromeLiquidSilver
import com.example.ui.theme.ChromeSpecularHighlight
import com.example.ui.theme.GoldHighShineSpecular
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.GoldYellowPolished
import com.example.ui.theme.HorologyWatchButton
import com.example.ui.theme.ObsidianGlassDeep
import com.example.ui.theme.SilverGoldBorderGradient
import com.example.ui.theme.SilverGoldText
import com.example.ui.theme.TextPureWhite
import com.example.ui.theme.TextSilverGrey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Diálogo del Monitor de Diagnóstico y Auto-Corrección BDS
 * con Sistema de Diseño de Lujo Esqueumórfico Bimetálico.
 */
@Composable
fun SelfHealingMonitorDialog(
    report: DiagnosticReport,
    onRestartDriver: () -> Unit,
    onCleanCache: () -> Unit,
    onScrubLogs: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("self_healing_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianGlassDeep,
            border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Encabezado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BimetallicSkeuomorphicIcon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            size = 36.dp,
                            isActive = true
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            GoldSilverText(
                                text = "MONITOR DIAGNÓSTICO BDS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                            SilverGoldText(
                                text = "Auto-Corrección y Salud Óptica 4K",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_bds_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = TextPureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                BimetallicDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Tarjeta de Salud del Sensor Óptico
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CanvasDarkObsidiana
                    ),
                    border = BorderStroke(1.dp, GoldSilverBorderGradient),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CALIDAD DEL SENSOR 4K UHD",
                                color = TextSilverGrey,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${report.sensorHealthScore}% ÓPTIMO",
                                color = GoldHighShineSpecular,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { report.sensorHealthScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = GoldYellowPolished,
                            trackColor = ChromeLiquidSilver.copy(alpha = 0.25f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Driver: ${report.driverStatus}",
                                color = TextPureWhite,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Latencia ISP: ${report.ispLatencyMs} ms",
                                color = TextSilverGrey,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tarjeta de Consumo de Memoria
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CanvasDarkObsidiana
                    ),
                    border = BorderStroke(1.dp, SilverGoldBorderGradient),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        val heapRatio = (report.heapUsedMb.toFloat() / report.heapMaxMb.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CONSUMO DE MEMORIA HEAP",
                                color = TextSilverGrey,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${report.heapUsedMb} MB / ${report.heapMaxMb} MB",
                                color = ChromeSpecularHighlight,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { heapRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (heapRatio > 0.75f) Color(0xFFD32F2F) else ChromeSpecularHighlight,
                            trackColor = ChromeLiquidSilver.copy(alpha = 0.25f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Buffer 4K & Caché de Procesamiento: ${String.format("%.1f", report.cacheSizeMb)} MB",
                            color = TextSilverGrey,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botones de Mantenimiento al estilo Relojería
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorologyWatchButton(
                        text = "Reiniciar Driver",
                        icon = Icons.Default.RestartAlt,
                        onClick = onRestartDriver,
                        isPrimary = true,
                        modifier = Modifier.weight(1f)
                    )

                    HorologyWatchButton(
                        text = "Limpiar Caché",
                        icon = Icons.Default.CleaningServices,
                        onClick = onCleanCache,
                        isPrimary = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Encabezado de Registros
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REGISTROS DE AUTO-CORRECCIÓN 4K",
                        color = TextPureWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(
                        onClick = onScrubLogs,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("scrub_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Depurar Logs",
                            tint = GoldHighShineSpecular,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Lista de Registros con estilo dial oscuro técnico
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF14171A))
                        .border(BorderStroke(1.dp, GoldSilverBorderGradient), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    items(report.events.reversed()) { event ->
                        DiagnosticEventRow(event = event, timeFormat = timeFormat)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticEventRow(event: BdsDiagnosticEvent, timeFormat: SimpleDateFormat) {
    val (icon, color) = when (event.severity) {
        EventSeverity.INFO -> Pair(Icons.Default.Build, ChromeLiquidSilver)
        EventSeverity.RECOVERED -> Pair(Icons.Default.CheckCircle, GoldHighShineSpecular)
        EventSeverity.OPTIMIZED -> Pair(Icons.Default.CheckCircle, GoldYellowPolished)
        EventSeverity.WARNING -> Pair(Icons.Default.Warning, Color(0xFFFFB300))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .size(13.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "[${event.component}]",
                    color = color,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = timeFormat.format(Date(event.timestamp)),
                    color = Color.LightGray,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = event.message,
                color = Color(0xFFF0F4F8),
                fontSize = 10.sp,
                lineHeight = 12.sp
            )
        }
    }
}
