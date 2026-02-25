
package com.sebas.tresentregasp3

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun ResultEntryScreen(
    poules: List<Poule>
) {
    // We maintain a local state for the bouts being edited
    var localPoulesBouts by remember(poules) { 
        mutableStateOf(poules.associate { it.id to generateInitialBouts(it) }) 
    }

    var showResults by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Resultados de Poules", style = MaterialTheme.typography.headlineMedium)
            
            if (!showResults) {
                Button(onClick = {
                    localPoulesBouts = poules.associate { poule ->
                        poule.id to generateRandomBouts(poule)
                    }
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generar Aleatorios")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        if (poules.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay poules creadas. Ve a la sección de Poules primero.")
            }
            return
        }

        if (!showResults) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                poules.forEach { poule ->
                    item {
                        Text("Poule ${poule.id}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    
                    val bouts = localPoulesBouts[poule.id] ?: emptyList()
                    
                    items(bouts.indices.toList()) { index ->
                        val bout = bouts[index]
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bout.fencer1.name, style = MaterialTheme.typography.bodyLarge)
                                    OutlinedTextField(
                                        value = bout.touches1to2.toString(),
                                        onValueChange = { 
                                            val newVal = it.toIntOrNull() ?: 0
                                            val newList = bouts.toMutableList()
                                            newList[index] = bout.copy(touches1to2 = newVal)
                                            localPoulesBouts = localPoulesBouts.toMutableMap().apply { put(poule.id, newList) }
                                        },
                                        modifier = Modifier.width(70.dp),
                                        singleLine = true
                                    )
                                }
                                
                                Text("-", modifier = Modifier.padding(horizontal = 8.dp))

                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text(bout.fencer2.name, style = MaterialTheme.typography.bodyLarge)
                                    OutlinedTextField(
                                        value = bout.touches2to1.toString(),
                                        onValueChange = { 
                                            val newVal = it.toIntOrNull() ?: 0
                                            val newList = bouts.toMutableList()
                                            newList[index] = bout.copy(touches2to1 = newVal)
                                            localPoulesBouts = localPoulesBouts.toMutableMap().apply { put(poule.id, newList) }
                                        },
                                        modifier = Modifier.width(70.dp),
                                        singleLine = true
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
            
            Button(
                onClick = { showResults = true },
                modifier = Modifier.align(Alignment.End).padding(top = 16.dp)
            ) {
                Text("Ver Clasificación Final")
            }
        } else {
            // Calculate global results from all poules
            val allBouts = localPoulesBouts.values.flatten()
            val allFencers = poules.flatMap { it.fencers }.distinctBy { it.federationNumber }
            val results = calculateResults(allFencers, allBouts)
            
            Text("Clasificación General", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text("Pos", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelLarge)
                        Text("Nombre (Arma)", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        Text("V/M", modifier = Modifier.width(60.dp), style = MaterialTheme.typography.labelLarge)
                        Text("Ind.", modifier = Modifier.width(60.dp), style = MaterialTheme.typography.labelLarge)
                    }
                    HorizontalDivider()
                }
                
                val sortedResults = results.entries.sortedWith(
                    compareByDescending<Map.Entry<Fencer, FencerStats>> { it.value.vOverM }
                        .thenByDescending { it.value.touchesGiven - it.value.touchesReceived }
                )

                items(sortedResults.size) { index ->
                    val entry = sortedResults[index]
                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text("${index + 1}", modifier = Modifier.width(40.dp))
                        Text("${entry.key.name} (${entry.key.weapon})", modifier = Modifier.weight(1f))
                        Text(formatFloat(entry.value.vOverM), modifier = Modifier.width(60.dp))
                        val indicator = entry.value.touchesGiven - entry.value.touchesReceived
                        Text(if (indicator > 0) "+$indicator" else "$indicator", modifier = Modifier.width(60.dp))
                    }
                    HorizontalDivider()
                }
            }
            
            Button(
                onClick = { showResults = false },
                modifier = Modifier.align(Alignment.End).padding(top = 16.dp)
            ) {
                Text("Volver a Edición")
            }
        }
    }
}

private fun generateInitialBouts(poule: Poule): List<Bout> {
    val bouts = mutableListOf<Bout>()
    val fencers = poule.fencers
    for (i in fencers.indices) {
        for (j in i + 1 until fencers.size) {
            bouts.add(Bout(null, fencers[i], fencers[j], 0, 0))
        }
    }
    return bouts
}

private fun generateRandomBouts(poule: Poule): List<Bout> {
    val bouts = mutableListOf<Bout>()
    val fencers = poule.fencers
    for (i in fencers.indices) {
        for (j in i + 1 until fencers.size) {
            val score1 = Random.nextInt(0, 6)
            val score2 = if (score1 == 5) Random.nextInt(0, 5) else 5
            bouts.add(Bout(null, fencers[i], fencers[j], score1, score2))
        }
    }
    return bouts
}

private fun formatFloat(value: Float): String {
    val rounded = (value * 100).roundToInt()
    val integerPart = rounded / 100
    val decimalPart = rounded % 100
    val decimalString = if (decimalPart < 10) "0$decimalPart" else "$decimalPart"
    return "$integerPart.$decimalString"
}

data class FencerStats(
    val victories: Int,
    val totalBouts: Int,
    val touchesGiven: Int,
    val touchesReceived: Int
) {
    val vOverM: Float get() = if (totalBouts > 0) victories.toFloat() / totalBouts else 0f
}

fun calculateResults(fencers: List<Fencer>, bouts: List<Bout>): Map<Fencer, FencerStats> {
    val statsMap = fencers.associateWith { FencerStats(0, 0, 0, 0) }.toMutableMap()
    
    bouts.forEach { bout ->
        val stats1 = statsMap[bout.fencer1]
        val stats2 = statsMap[bout.fencer2]
        
        if (stats1 != null && stats2 != null) {
            val vic1 = if (bout.touches1to2 > bout.touches2to1) 1 else 0
            val vic2 = if (bout.touches2to1 > bout.touches1to2) 1 else 0
            
            statsMap[bout.fencer1] = stats1.copy(
                victories = stats1.victories + vic1,
                totalBouts = stats1.totalBouts + 1,
                touchesGiven = stats1.touchesGiven + bout.touches1to2,
                touchesReceived = stats1.touchesReceived + bout.touches2to1
            )
            
            statsMap[bout.fencer2] = stats2.copy(
                victories = stats2.victories + vic2,
                totalBouts = stats2.totalBouts + 1,
                touchesGiven = stats2.touchesGiven + bout.touches2to1,
                touchesReceived = stats2.touchesReceived + bout.touches1to2
            )
        }
    }
    
    return statsMap
}
