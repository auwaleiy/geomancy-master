package com.geomancymaster.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Forest = Color(0xFF0B2B22)
private val Gold = Color(0xFFD6B15E)
private val Cream = Color(0xFFF5F0E4)
private val Panel = Color(0xFF153A2E)

data class Figure(val name: String, val dots: List<Int>, val meaning: String) {
    val pattern get() = dots.joinToString("")
    val lines get() = dots.joinToString("\n") { if (it == 1) "● ●" else "●" }
}

private val figures = listOf(
    Figure("Via", listOf(1,1,1,1), "Movement, travel, change and a matter in motion."),
    Figure("Populus", listOf(2,2,2,2), "The public, community, influence and surrounding conditions."),
    Figure("Fortuna Major", listOf(2,1,1,2), "Enduring success, protection and results built over time."),
    Figure("Fortuna Minor", listOf(1,2,2,1), "A helpful but temporary success; use an opportunity wisely."),
    Figure("Conjunctio", listOf(2,1,1,1), "A meeting, joining, agreement or important choice."),
    Figure("Carcer", listOf(1,2,2,2), "Restriction, patience, boundaries and delayed progress."),
    Figure("Tristitia", listOf(2,2,1,1), "Seriousness, weight, foundations and a need for caution."),
    Figure("Laetitia", listOf(1,1,2,2), "Joy, optimism, elevation and encouraging developments."),
    Figure("Acquisitio", listOf(2,1,2,1), "Gain, increase, acquisition and receiving."),
    Figure("Amissio", listOf(1,2,1,2), "Loss, release, generosity or letting something go."),
    Figure("Puella", listOf(2,1,2,2), "Harmony, diplomacy, attraction and peaceful conduct."),
    Figure("Puer", listOf(1,2,1,1), "Courage, initiative, competition and impulsive action."),
    Figure("Albus", listOf(2,2,1,2), "Clarity, wisdom, learning and calm communication."),
    Figure("Rubeus", listOf(1,1,2,1), "Intense emotion and disruption; pause before acting."),
    Figure("Caput Draconis", listOf(2,1,1,2), "An opening, entrance, beginning or new connection."),
    Figure("Cauda Draconis", listOf(1,2,2,1), "An ending, exit, separation or completion.")
)

private fun parity(a: Int, b: Int) = if ((a + b) % 2 == 0) 2 else 1
private fun combine(a: Figure, b: Figure, title: String) =
    Figure(title, (0..3).map { parity(a.dots[it], b.dots[it]) }, "Derived by geomantic parity from two preceding figures.")

private fun makeChart(mothers: List<Figure>): List<Figure> {
    val daughters = (0..3).map { c -> Figure("Daughter ${c+1}", (0..3).map { mothers[it].dots[c] }, "The corresponding line from each Mother.") }
    val nieces = listOf(
        combine(mothers[0], mothers[1], "Niece 1"), combine(mothers[2], mothers[3], "Niece 2"),
        combine(daughters[0], daughters[1], "Niece 3"), combine(daughters[2], daughters[3], "Niece 4")
    )
    val right = combine(nieces[0], nieces[1], "Right Witness")
    val left = combine(nieces[2], nieces[3], "Left Witness")
    val judge = combine(right, left, "Judge")
    val reconciler = combine(judge, mothers[0], "Reconciler")
    return mothers + daughters + nieces + right + left + judge + reconciler
}
private fun randomMothers() = List(4) { figures[Random.nextInt(figures.size)] }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GeomancyMasterApp() }
    }
}

@Composable
fun GeomancyMasterApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("geomancy_master", 0) }
    var tab by remember { mutableStateOf("Chart") }
    var chart by remember { mutableStateOf<List<Figure>>(emptyList()) }
    var question by remember { mutableStateOf("") }
    var manual by remember { mutableStateOf(List(4) { List(4) { 1 } }) }
    var saved by remember { mutableStateOf(prefs.getString("history", "") ?: "") }
    var message by remember { mutableStateOf("") }

    fun saveReading() {
        if (chart.isEmpty()) { message = "Generate a chart first."; return }
        val record = question.ifBlank { "Untitled reading" } + " — " + chart.take(4).joinToString(",") { it.pattern }
        saved = (record + "\n" + saved).trim().take(12000)
        prefs.edit().putString("history", saved).apply()
        message = "Reading saved on this device."
    }
    fun shareReading() {
        if (chart.isEmpty()) { message = "Generate a chart first."; return }
        val report = buildString {
            append("GEOMANCY MASTER\nQuestion: ${question.ifBlank { "Not specified" }}\n\n")
            chart.forEach { append("${it.name}: ${it.pattern}\n${it.meaning}\n\n") }
            append("Interpretations are traditional study prompts, not certain predictions.")
        }
        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "Geomancy Master reading"); putExtra(Intent.EXTRA_TEXT, report) }
        context.startActivity(Intent.createChooser(intent, "Share reading"))
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Forest, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Forest).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("GEOMANCY MASTER", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Advanced study and chart workspace", color = Cream, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Chart", "12 Houses", "History", "Figures").forEach {
                    FilterChip(selected = tab == it, onClick = { tab = it }, label = { Text(it, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(14.dp))
            when (tab) {
                "Chart" -> {
                    Text("Reading question (optional)", color = Gold, fontWeight = FontWeight.Bold)
                    OutlinedTextField(question, { question = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Enter your question") }, singleLine = true)
                    Spacer(Modifier.height(12.dp))
                    Text("Generate a chart automatically or enter the four Mothers manually.", color = Cream)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { chart = makeChart(randomMothers()); message = "New automatic chart generated." }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Forest)) { Text("AUTO GENERATE") }
                        Button(onClick = { chart = makeChart(manual.mapIndexed { i, row -> Figure("Mother ${i+1}", row, "Manually entered Mother.") }); message = "Manual chart generated." }) { Text("USE MANUAL") }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Manual Mother entry — tap each line to switch odd/even dots", color = Gold, fontWeight = FontWeight.Bold)
                    manual.forEachIndexed { i, row ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(10.dp)) {
                                Text("Mother ${i+1}", color = Gold, fontWeight = FontWeight.Bold)
                                row.forEachIndexed { line, value ->
                                    Row(Modifier.fillMaxWidth().clickable {
                                        manual = manual.toMutableList().also { list -> list[i] = list[i].toMutableList().also { it[line] = if (value == 1) 2 else 1 } }
                                    }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Line ${line+1}", color = Cream, modifier = Modifier.weight(1f))
                                        Text(if (value == 1) "● ●  (odd)" else "●  (even)", color = Gold)
                                    }
                                }
                            }
                        }
                    }
                    if (chart.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text("Shield Chart", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Four Mothers • Four Daughters • Four Nieces • Two Witnesses • Judge • Reconciler", color = Cream, fontSize = 12.sp)
                        chart.forEach { FigureCard(it) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { saveReading() }) { Text("SAVE READING") }
                            OutlinedButton(onClick = { shareReading() }) { Text("SHARE / EXPORT") }
                        }
                    }
                    if (message.isNotBlank()) Text(message, color = Gold)
                }
                "12 Houses" -> {
                    Text("Twelve-house chart", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("The first twelve figures of the generated Shield Chart are displayed as the twelve houses. House topics are general learning prompts; house assignment conventions can differ by school.", color = Cream)
                    if (chart.isEmpty()) Button(onClick = { chart = makeChart(randomMothers()) }) { Text("GENERATE HOUSE CHART") }
                    val topics = listOf("Self, body and beginnings", "Money and personal resources", "Communication, siblings and short journeys", "Home, family and foundations", "Creativity, pleasure and children", "Work, routine and wellbeing", "Partnerships and open agreements", "Shared resources and transformation", "Beliefs, learning and long journeys", "Career, status and public life", "Friends, groups and hopes", "Retreat, hidden matters and reflection")
                    if (chart.size >= 12) (0..11).forEach { i ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(12.dp)) {
                                Text("House ${i+1}: ${topics[i]}", color = Gold, fontWeight = FontWeight.Bold)
                                Text(chart[i].name + " — " + chart[i].meaning, color = Cream, fontSize = 13.sp)
                            }
                        }
                    }
                }
                "History" -> {
                    Text("Saved readings", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Readings are stored locally on this Android device.", color = Cream)
                    if (saved.isBlank()) Text("No saved readings yet.", color = Cream)
                    else {
                        saved.split("\n").filter { it.isNotBlank() }.forEach { entry ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                                Text(entry, color = Cream, modifier = Modifier.padding(12.dp))
                            }
                        }
                        OutlinedButton(onClick = { saved = ""; prefs.edit().remove("history").apply() }) { Text("CLEAR HISTORY") }
                    }
                }
                else -> {
                    Text("The 16 geomantic figures", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    figures.forEach { FigureCard(it) }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Important: This app is an educational geomancy tool. Figure names, line orientation, house assignment and interpretation methods vary between traditions. Confirm the rules of the specific school you follow; readings are not guaranteed predictions.", color = Cream.copy(alpha = .75f), fontSize = 11.sp)
        }
    }
}

@Composable
fun FigureCard(figure: Figure) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(figure.lines, color = Gold, fontSize = 17.sp, lineHeight = 19.sp, modifier = Modifier.width(58.dp))
            Column {
                Text(figure.name, color = Gold, fontWeight = FontWeight.Bold)
                Text(figure.meaning, color = Cream, fontSize = 12.sp)
                Text("Pattern: ${figure.pattern}", color = Cream.copy(alpha = .65f), fontSize = 10.sp)
            }
        }
    }
}
