package org.example.condominio.navigation

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.datetime.*
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.util.dataFormatada

internal fun List<Reserva>.ocupado(area: Long, inicio: LocalDateTime, fim: LocalDateTime, ignorar: Long? = null) =
    any { it.areaComumId == area && (ignorar == null || ignorar != it.id) &&
        it.inicio != null && it.fim != null && it.inicio < fim && it.fim > inicio }

private val meses = listOf("Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")

@Composable
fun AgendaScreen(areaInicial: Long?, abrir: (Destino) -> Unit) {
    val cat = LocalCatalogo.current
    val espacos = cat[AREAS].itens.filterIsInstance<AreaComum>()
    val reservas = cat[RESERVAS].itens.filterIsInstance<Reserva>()
    val hoje = agora().date
    var area by remember { mutableStateOf(areaInicial) }
    var dia by remember { mutableStateOf(hoje) }
    var mes by remember { mutableStateOf(LocalDate(hoje.year, hoje.month, 1)) }
    var horario by remember(area,dia) { mutableStateOf<Int?>(null) }
    val areaAtual = area
    Pagina {
        Cabecalho("Agenda dos espaços", "Escolha o dia e um período de duas horas.", "Reservas")
        CampoSelecao("Área comum", area?.toString().orEmpty(), espacos.map { it.id.toString() to it.nome }, { area = it.toLongOrNull() })
        if (espacos.isEmpty() && !cat[AREAS].carregando) Text(cat[AREAS].erro ?: "Nenhuma área comum cadastrada.", color = CorTextoSecundario)
        Painel(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { mes = mes.minus(1, DateTimeUnit.MONTH) }, enabled = mes > LocalDate(hoje.year, hoje.month, 1), modifier = Modifier.mao(mes > LocalDate(hoje.year, hoje.month, 1))) { Text("‹") }
                Text("${meses[mes.month.ordinal]} de ${mes.year}", fontWeight = FontWeight.Bold)
                TextButton(onClick = { mes = mes.plus(1, DateTimeUnit.MONTH) }, modifier = Modifier.mao()) { Text("›") }
            }
            Row { listOf("D","S","T","Q","Q","S","S").forEach { Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(it, color = CorTextoSecundario) } } }
            val inicio = mes.minus((mes.dayOfWeek.ordinal + 1) % 7, DateTimeUnit.DAY)
            val semanas = ((mes.plus(1, DateTimeUnit.MONTH).toEpochDays() - inicio.toEpochDays() + 6) / 7).toInt()
            repeat(semanas) { semana ->
                Row { repeat(7) { coluna ->
                    val data = inicio.plus(semana * 7 + coluna, DateTimeUnit.DAY)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (data.month == mes.month) TextButton(onClick = { dia = data }, enabled = data >= hoje, contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.textButtonColors(containerColor = if (data == dia) CorAreia else androidx.compose.ui.graphics.Color.Transparent), modifier = Modifier.mao(data >= hoje)) {
                            Text(data.day.toString())
                        }
                    }
                } }
            }
        }
        if (areaAtual != null) {
            Secao("Horários de ${dia.dataFormatada()}")
            val dados = cat[RESERVAS]
            if (dados.carregando || dados.erro != null) Text(dados.erro ?: "Consultando reservas…")
            else {
                Grade((8..20 step 2).toList(), 110) { h ->
                    val a = LocalDateTime(dia, LocalTime(h,0))
                    val b = LocalDateTime(dia, LocalTime(h+2,0))
                    val livre = a > agora() && !reservas.ocupado(areaAtual,a,b)
                    FilterChip(selected = h == horario, enabled = livre, onClick = { horario = h },
                        label = { Text(if (livre) "${h}h – ${h+2}h" else "${h}h · indisponível") }, modifier = Modifier.mao(livre))
                }
                val h = horario
                if (h != null) BotaoPrimario("Revisar reserva", {
                    abrir(Destino(PaginaLume.FORMULARIO, RESERVAS.id, areaId = areaAtual,
                        inicio = LocalDateTime(dia, LocalTime(h,0)).toString(), fim = LocalDateTime(dia, LocalTime(h+2,0)).toString()))
                })
                TextButton(onClick = { abrir(Destino(PaginaLume.FORMULARIO, RESERVAS.id, areaId = areaAtual)) }, modifier = Modifier.mao()) { Text("Informar outro período") }
            }
        }
    }
}
