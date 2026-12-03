package org.example.condominio.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.datetime.*
import kotlin.time.Instant
import org.example.condominio.navigation.agora
import org.example.condominio.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(rotulo: String, valor: String, alterar: (String) -> Unit, hora: Boolean = false) {
    val atual = valor.paraDataHoraOuNull()
    var calendario by remember { mutableStateOf(false) }
    var diaSelecionado by remember { mutableStateOf<LocalDate?>(null) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                CampoTexto(rotulo, valor, alterar, if (hora) "AAAA-MM-DD HH:mm" else "AAAA-MM-DD")
            }
            IconButton(onClick = { calendario = true }, modifier = Modifier.mao()) {
                Icon(icones.getValue("cal"), "Escolher data de ${rotulo.lowercase()}", tint = CorTerracota)
            }
        }
    }
    if (calendario) {
        val data = atual?.date ?: agora().date
        val estado = rememberDatePickerState(initialSelectedDateMillis = LocalDateTime(data, LocalTime(0,0)).toInstant(TimeZone.UTC).toEpochMilliseconds())
        DatePickerDialog(onDismissRequest = { calendario = false }, confirmButton = {
            TextButton(onClick = {
                estado.selectedDateMillis?.let {
                    val dia = Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date
                    if (hora) diaSelecionado = dia else alterar(dia.toString())
                    calendario = false
                }
            }, enabled = estado.selectedDateMillis != null, modifier = Modifier.mao(estado.selectedDateMillis != null)) { Text(if (hora) "Escolher horário" else "Confirmar") }
        }, dismissButton = { TextButton(onClick = { calendario = false }, modifier = Modifier.mao()) { Text("Cancelar") } }) { DatePicker(estado) }
    }
    diaSelecionado?.let { dia ->
        val tempo = atual?.time ?: agora().time
        val estado = rememberTimePickerState(initialHour = tempo.hour, initialMinute = tempo.minute, is24Hour = true)
        AlertDialog(onDismissRequest = { diaSelecionado = null }, title = { Text("Horário · ${dia.dataFormatada()}") },
            text = { TimeInput(estado) },
            confirmButton = { TextButton(onClick = { alterar(LocalDateTime(dia, LocalTime(estado.hour, estado.minute)).paraTextoIso()); diaSelecionado = null }, modifier = Modifier.mao()) { Text("Confirmar") } },
            dismissButton = { TextButton(onClick = { diaSelecionado = null }, modifier = Modifier.mao()) { Text("Cancelar") } })
    }
}
