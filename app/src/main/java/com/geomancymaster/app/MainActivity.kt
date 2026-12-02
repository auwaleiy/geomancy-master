package com.geomancymaster.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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

private data class Figure(val name: String, val dots: List<Int>, val meaning: String) {
    val pattern: String get() = dots.joinToString("-")
    // Lines are shown from top to bottom: Fire, Air, Water, Earth.
    val symbol: String get() = dots.joinToString("\n") { if (it == 1) "•" else "• •" }
}
private data class ChartItem(val position: String, val figure: Figure)

private val figures = listOf(
    Figure("Via", listOf(1,1,1,1), "The way: movement, travel, change and transition."),
    Figure("Populus", listOf(2,2,2,2), "The people: crowds, receptivity, environment and collective influence."),
    Figure("Fortuna Major", listOf(2,2,1,1), "Greater fortune: lasting success, strength and achievement built on firm foundations."),
    Figure("Fortuna Minor", listOf(1,1,2,2), "Lesser fortune: help or success that may be temporary; make good use of the opportunity."),
    Figure("Acquisitio", listOf(2,1,2,1), "Gain: increase, acquisition, benefit and receiving."),
    Figure("Amissio", listOf(1,2,1,2), "Loss: release, decrease, spending or letting go; context determines whether this helps."),
    Figure("Laetitia", listOf(1,2,2,2), "Joy: happiness, optimism, elevation and encouraging developments."),
    Figure("Tristitia", listOf(2,2,2,1), "Sorrow: heaviness, delay, depth, seriousness and caution."),
    Figure("Puer", listOf(1,1,2,1), "Boy: action, courage, competition and possible impulsiveness."),
    Figure("Puella", listOf(1,2,1,1), "Girl: harmony, diplomacy, attraction and peaceful conduct."),
    Figure("Rubeus", listOf(2,1,2,2), "Red: intensity, disruption and strong passions; pause before acting."),
    Figure("Albus", listOf(2,2,1,2), "White: clarity, wisdom, learning and calm communication."),
    Figure("Carcer", listOf(1,2,2,1), "Prison: limits, structure, restriction, patience and boundaries."),
    Figure("Conjunctio", listOf(2,1,1,2), "Conjunction: meeting, joining, exchange, agreement or a decision."),
    Figure("Caput Draconis", listOf(2,1,1,1), "Dragon's Head: an opening, entrance, beginning or new connection."),
    Figure("Cauda Draconis", listOf(1,1,1,2), "Dragon's Tail: an ending, exit, separation or completion.")
)
private val figureMap = figures.associateBy { it.pattern }

private fun figureFor(dots: List<Int>): Figure =
    figureMap[dots.joinToString("-")] ?: figures.first()

// Geomantic addition: equal line values produce two dots; unequal values produce one.
private fun addFigures(a: Figure, b: Figure): Figure =
    figureFor((0..3).map { if (a.dots[it] == b.dots[it]) 2 else 1 })

private fun buildShield(mothers: List<Figure>): List<ChartItem> {
    require(mothers.size == 4)
    val daughters = (0..3).map { column ->
        figureFor((0..3).map { row -> mothers[row].dots[column] })
    }
    val nieces = listOf(
        addFigures(mothers[0], mothers[1]),
        addFigures(mothers[2], mothers[3]),
        addFigures(daughters[0], daughters[1]),
        addFigures(daughters[2], daughters[3])
    )
    val rightWitness = addFigures(nieces[0], nieces[1])
    val leftWitness = addFigures(nieces[2], nieces[3])
    val judge = addFigures(rightWitness, leftWitness)
    // The Reconciler is an additional figure used in some presentations; it is not
    // one of the standard fifteen positions in the Shield Chart.
    val reconciler = addFigures(judge, mothers[0])
    return buildList {
        mothers.forEachIndexed { i, f -> add(ChartItem("Mother ${i+1}", f)) }
        daughters.forEachIndexed { i, f -> add(ChartItem("Daughter ${i+1}", f)) }
        nieces.forEachIndexed { i, f -> add(ChartItem("Niece ${i+1}", f)) }
        add(ChartItem("Right Witness", rightWitness))
        add(ChartItem("Left Witness", leftWitness))
        add(ChartItem("Judge", judge))
        add(ChartItem("Reconciler (additional)", reconciler))
    }
}

private fun randomMothers(): List<Figure> = List(4) {
    figureFor(List(4) { if (Random.nextBoolean()) 1 else 2 })
}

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
    var chart by remember { mutableStateOf<List<ChartItem>>(emptyList()) }
    var question by remember { mutableStateOf("") }
    var manual by remember { mutableStateOf(List(4) { List(4) { 1 } }) }
    var saved by remember { mutableStateOf(prefs.getString("history", "") ?: "") }
    var message by remember { mutableStateOf("") }

    fun saveReading() {
        if (chart.isEmpty()) { message = "Generate a chart first."; return }
        val record = question.ifBlank { "Untitled reading" } + " — " +
            chart.take(4).joinToString(" / ") { "${it.figure.name} [${it.figure.pattern}]" }
        saved = (record + "\n" + saved).trim().take(12000)
        prefs.edit().putString("history", saved).apply()
        message = "Reading saved on this device."
    }
    fun shareReading() {
        if (chart.isEmpty()) { message = "Generate a chart first."; return }
        val report = buildString {
            append("GEOMANCY MASTER\nQuestion: ${question.ifBlank { "Not specified" }}\n")
            append("Line order: Fire, Air, Water, Earth (top to bottom).\n\n")
            chart.forEach { append("${it.position}: ${it.figure.name} [${it.figure.pattern}]\n${it.figure.meaning}\n\n") }
            append("Educational interpretation only; traditions and house methods vary.")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Geomancy Master reading")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(Intent.createChooser(intent, "Share reading"))
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Forest, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Forest).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("GEOMANCY MASTER", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Arabic geomancy foundations • Western chart study", color = Cream, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Chart", "12 Houses", "History", "Figures").forEach {
                    FilterChip(selected = tab == it, onClick = { tab = it }, label = { Text(it, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(14.dp))
            when (tab) {
                "Chart" -> {
                    Text("Reading question (optional)", color = Gold, fontWeight = FontWeight.Bold)
                    OutlinedTextField(question, { question = it }, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter your question") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    Text("Generate four random Mothers, or enter them manually below.", color = Cream)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            chart = buildShield(randomMothers())
                            message = "Complete Shield Chart generated."
                        }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Forest)) {
                            Text("GENERATE")
                        }
                        OutlinedButton(onClick = {
                            chart = buildShield(manual.map { figureFor(it) })
                            message = "Chart generated from your manual Mothers."
                        }) { Text("USE MANUAL") }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Manual entry — tap a line to switch between one and two dots.", color = Gold, fontWeight = FontWeight.Bold)
                    Text("Top to bottom: Fire • Air • Water • Earth", color = Cream, fontSize = 11.sp)
                    manual.forEachIndexed { i, row ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(10.dp)) {
                                Text("Mother ${i+1}", color = Gold, fontWeight = FontWeight.Bold)
                                row.forEachIndexed { line, value ->
                                    Row(Modifier.fillMaxWidth().clickable {
                                        manual = manual.toMutableList().also { rows ->
                                            rows[i] = rows[i].toMutableList().also { it[line] = if (value == 1) 2 else 1 }
                                        }
                                    }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(listOf("Fire", "Air", "Water", "Earth")[line], color = Cream, modifier = Modifier.weight(1f))
                                        Text(if (value == 1) "•  One dot" else "• •  Two dots", color = Gold)
                                    }
                                }
                            }
                        }
                    }
                    if (chart.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("SHIELD CHART", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Figures are arranged in chart rows. Scroll sideways if needed and tap a figure to reveal its meaning.", color = Cream, fontSize = 12.sp)
                        ShieldChartDiagram(chart)
                        Text("* Reconciler is an optional additional figure; the traditional Shield Chart has 15 positions.", color = Cream.copy(alpha = .7f), fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { saveReading() }) { Text("SAVE") }
                            OutlinedButton(onClick = { shareReading() }) { Text("SHARE / EXPORT") }
                        }
                    }
                    if (message.isNotBlank()) Text(message, color = Gold, modifier = Modifier.padding(top = 8.dp))
                }
                "12 Houses" -> {
                    Text("WESTERN 12-HOUSE VIEW", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("This view places the first twelve Shield Chart figures into the twelve astrological houses. House meanings are study prompts; schools may use different casting and assignment methods.", color = Cream)
                    if (chart.isEmpty()) Button(onClick = {
                        chart = buildShield(randomMothers())
                        message = "House chart generated."
                    }) { Text("GENERATE HOUSE CHART") }
                    val topics = listOf(
                        "Self, body and beginnings", "Money and personal resources",
                        "Communication, siblings and short journeys", "Home, family and foundations",
                        "Children, creativity and pleasure", "Work, routine and service",
                        "Marriage, partners and agreements", "Shared resources and transformation",
                        "Faith, higher learning and long journeys", "Career, reputation and public life",
                        "Friends, groups and hopes", "Retreat, hidden matters and reflection"
                    )
                    if (chart.size >= 12) {
                        (0..11).chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { i ->
                                    val item = chart[i]
                                    Card(Modifier.weight(1f).padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                                        Column(Modifier.padding(10.dp)) {
                                            Text("HOUSE ${i+1}", color = Gold, fontWeight = FontWeight.Bold)
                                            Text(topics[i], color = Cream, fontSize = 11.sp)
                                            Text(item.figure.symbol, color = Gold, fontSize = 17.sp, lineHeight = 19.sp)
                                            Text(item.figure.name, color = Gold, fontWeight = FontWeight.Bold)
                                            Text(item.figure.meaning, color = Cream, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "History" -> {
                    Text("SAVED READINGS", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (saved.isBlank()) Text("No saved readings yet.", color = Cream)
                    else {
                        saved.split("\n").filter { it.isNotBlank() }.forEach {
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                                Text(it, color = Cream, modifier = Modifier.padding(12.dp))
                            }
                        }
                        OutlinedButton(onClick = { saved = ""; prefs.edit().remove("history").apply() }) { Text("CLEAR HISTORY") }
                    }
                }
                else -> {
                    Text("THE 16 CANONICAL FIGURES", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Each pattern is read from top to bottom: Fire, Air, Water, Earth. One dot and two dots are drawn distinctly.", color = Cream, fontSize = 12.sp)
                    figures.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { FigureCard(it, Modifier.weight(1f)) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Study note: the sixteen dot patterns and parity addition are the shared structural basis. Interpretations, astrological correspondences and house techniques vary between historical schools. This app is a study aid, not a guaranteed prediction.", color = Cream.copy(alpha = .75f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ShieldChartDiagram(chart: List<ChartItem>) {
    val rows = listOf(
        Pair("MOTHERS", chart.take(4)),
        Pair("DAUGHTERS", chart.drop(4).take(4)),
        Pair("NIECES", chart.drop(8).take(4)),
        Pair("WITNESSES", chart.drop(12).take(2)),
        Pair("FINAL JUDGEMENT", chart.drop(14).take(2))
    )
    Column(Modifier.fillMaxWidth().background(Color(0xFF092219), RoundedCornerShape(14.dp)).padding(8.dp)) {
        rows.forEach { (title, items) ->
            if (items.isNotEmpty()) {
                Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp, bottom = 3.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items.forEach { item ->
                        var expanded by remember(item.position, item.figure.pattern) { mutableStateOf(false) }
                        Card(Modifier.width(112.dp).clickable { expanded = !expanded }, shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item.position.uppercase(), color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text(item.figure.symbol, color = Cream, fontSize = 19.sp, lineHeight = 20.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(item.figure.name, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(item.figure.pattern, color = Cream.copy(alpha = .65f), fontSize = 9.sp)
                                if (expanded) Text(item.figure.meaning, color = Cream, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartSection(title: String, items: List<ChartItem>) {
    if (items.isEmpty()) return
    Spacer(Modifier.height(10.dp))
    Text(title, color = Gold, fontWeight = FontWeight.Bold)
    items.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { item ->
                Card(Modifier.weight(1f).padding(vertical = 4.dp), shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(item.position, color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(item.figure.symbol, color = Cream, fontSize = 19.sp, lineHeight = 20.sp)
                        Text(item.figure.name, color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(item.figure.pattern, color = Cream.copy(alpha = .7f), fontSize = 10.sp)
                    }
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun FigureCard(figure: Figure, modifier: Modifier = Modifier) {
    Card(modifier.padding(vertical = 4.dp), shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(10.dp)) {
            Text(figure.symbol, color = Gold, fontSize = 19.sp, lineHeight = 20.sp)
            Text(figure.name, color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(figure.pattern, color = Cream.copy(alpha = .7f), fontSize = 10.sp)
            Spacer(Modifier.height(4.dp))
            Text(figure.meaning, color = Cream, fontSize = 11.sp)
        }
    }
}
