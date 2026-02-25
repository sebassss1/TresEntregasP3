
package com.sebas.tresentregasp3

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PouleScreen(
    poules: List<Poule>,
    onPoulesChange: (List<Poule>) -> Unit,
    availableFencers: List<Fencer>
) {
    var showFencerDialog by remember { mutableStateOf<Int?>(null) } // Guarda el ID de la poule

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Asignación de Poules", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(poules) { poule ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Poule ${poule.id}", style = MaterialTheme.typography.titleLarge)
                                Text("Pista: ${poule.pistas.firstOrNull() ?: "N/A"}")
                            }
                            
                            IconButton(onClick = {
                                onPoulesChange(poules.filter { it.id != poule.id })
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Borrar Poule", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tiradores asignados (${poule.fencers.size}):", style = MaterialTheme.typography.titleSmall)
                        
                        poule.fencers.forEach { fencer ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("- ${fencer.name} (${fencer.club})", style = MaterialTheme.typography.bodyMedium)
                                IconButton(onClick = {
                                    val updatedPoules = poules.map { p ->
                                        if (p.id == poule.id) {
                                            p.copy(fencers = p.fencers - fencer)
                                        } else p
                                    }
                                    onPoulesChange(updatedPoules)
                                }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Quitar tirador", modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showFencerDialog = poule.id },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Asignar Tirador")
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { 
                val nextId = (poules.maxOfOrNull { it.id } ?: 0) + 1
                onPoulesChange(poules + Poule(id = nextId, pistas = listOf("Pista $nextId")))
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Crear Nueva Poule")
        }
    }

    // Dialogo para seleccionar tirador
    if (showFencerDialog != null) {
        val pouleId = showFencerDialog!!
        val currentPoule = poules.find { it.id == pouleId }
        val fencersNotInPoule = availableFencers.filter { fencer ->
            currentPoule?.fencers?.none { it.federationNumber == fencer.federationNumber } ?: true
        }

        AlertDialog(
            onDismissRequest = { showFencerDialog = null },
            title = { Text("Asignar Tirador a Poule $pouleId") },
            text = {
                if (fencersNotInPoule.isEmpty()) {
                    Text("No hay tiradores disponibles para asignar.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                        items(fencersNotInPoule) { fencer ->
                            ListItem(
                                headlineContent = { Text(fencer.name) },
                                supportingContent = { Text(fencer.club) },
                                modifier = Modifier.fillMaxWidth(),
                                trailingContent = {
                                    Button(onClick = {
                                        val updatedPoules = poules.map { p ->
                                            if (p.id == pouleId) {
                                                p.copy(fencers = p.fencers + fencer)
                                            } else p
                                        }
                                        onPoulesChange(updatedPoules)
                                        showFencerDialog = null
                                    }) {
                                        Text("Asignar")
                                    }
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFencerDialog = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}
