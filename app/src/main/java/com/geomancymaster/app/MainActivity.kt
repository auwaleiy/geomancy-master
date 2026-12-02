package com.geomancymaster.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Forest = Color(0xFF0B2B22)
private val Gold = Color(0xFFD6B15E)
private val Cream = Color(0xFFF5F0E4)

data class Figure(val name: String, val dots: List<Int>, val meaning: String) {
    val lines: String get() = dots.joinToString("\n") { if (it == 1) "● ●" else "●" }
}

private val figures = listOf(
    Figure("Via", listOf(1,1,1,1), "Movement, change and a journey."),
    Figure("Populus", listOf(2,2,2,2), "The people, community and influence."),
    Figure("Fortuna Major", listOf(2,1,1,2), "Lasting success through patience."),
    Figure("Fortuna Minor", listOf(1,2,2,1), "Short-term success and assistance."),
    Figure("Conjunctio", listOf(2,1,1,1), "A meeting, connection or decision."),
    Figure("Carcer", listOf(1,2,2,2), "Limits, discipline and delay."),
    Figure("Tristitia", listOf(2,2,1,1), "Heaviness, foundations and caution."),
    Figure("Laetitia", listOf(1,1,2,2), "Joy, uplift and optimism."),
    Figure("Acquisitio", listOf(2,1,2,1), "Gain, increase and receiving."),
    Figure("Amissio", listOf(1,2,1,2), "Release, loss or letting go."),
    Figure("Puella", listOf(2,1,2,2), "Harmony, beauty and diplomacy."),
    Figure("Puer", listOf(1,2,1,1), "Courage, action and impatience."),
    Figure("Albus", listOf(2,2,1,2), "Clarity, wisdom and calm thought."),
    Figure("Rubeus", listOf(1,1,2,1), "Strong passions; pause before acting."),
    Figure("Caput Draconis", listOf(2,1,1,2), "An opening or beginning."),
    Figure("Cauda Draconis", listOf(1,2,2,1), "An ending, departure or closure.")
)

private fun parity(a: Int, b: Int) = if ((a + b) % 2 == 0) 2 else 1

private fun shieldChart(): List<Figure> {
    val mothers = List(4) { figures[Random.nextInt(figures.size)] }
    val daughters = (0..3).map { col ->
        Figure("Daughter ${col+1}", (0..3).map { mothers[it].dots[col] }, "Formed from the four Mothers.")
    }
    fun combine(a: Figure, b: Figure, name: String) =
        Figure(name, (0..3).map { parity(a.dots[it], b.dots[it]) }, "Combined from the preceding figures.")
    val nieces = listOf(
        combine(mothers[0], mothers[1], "Niece 1"),
        combine(mothers[2], mothers[3], "Niece 2"),
        combine(daughters[0], daughters[1], "Niece 3"),
        combine(daughters[2], daughters[3], "Niece 4")
    )
    val witnesses = listOf(combine(nieces[0], nieces[1], "Right Witness"), combine(nieces[2], nieces[3], "Left Witness"))
    val judge = combine(witnesses[0], witnesses[1], "Judge")
    return mothers + daughters + nieces + witnesses + judge
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GeomancyApp() }
    }
}

@Composable
fun GeomancyApp() {
    var chart by remember { mutableStateOf<List<Figure>>(emptyList()) }
    var tab by remember { mutableStateOf("Generate") }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Forest, surface = Color(0xFF153A2E))) {
        Column(Modifier.fillMaxSize().background(Forest).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text("GEOMANCY MASTER", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Traditional geomancy • Learn • Generate • Reflect", color = Cream, fontSize = 13.sp)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Generate", "Figures").forEach { label ->
                    FilterChip(selected = tab == label, onClick = { tab = label }, label = { Text(label) })
                }
            }
            Spacer(Modifier.height(18.dp))
            if (tab == "Generate") {
                Text("Shield Chart", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Create a new 15-figure chart using random four-line Mothers and parity.", color = Cream)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { chart = shieldChart() }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Forest)) {
                    Text("GENERATE CHART", fontWeight = FontWeight.Bold)
                }
                chart.forEach { FigureCard(it) }
            } else {
                Text("The 16 geomantic figures", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                figures.forEach { FigureCard(it) }
            }
            Spacer(Modifier.height(24.dp))
            Text("Note: Meanings are introductory study notes, not a substitute for a chosen traditional school's rules or qualified guidance.", color = Cream.copy(alpha = .75f), fontSize = 11.sp)
        }
    }
}

@Composable
fun FigureCard(figure: Figure) {
    Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF153A2E))) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(figure.lines, color = Gold, fontSize = 17.sp, lineHeight = 19.sp, modifier = Modifier.width(58.dp))
            Column {
                Text(figure.name, color = Gold, fontWeight = FontWeight.Bold)
                Text(figure.meaning, color = Cream, fontSize = 13.sp)
            }
        }
    }
}
