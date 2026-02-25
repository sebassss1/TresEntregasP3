
package com.sebas.tresentregasp3

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FencerManagementScreen(
    fencers: List<Fencer>,
    onFencersChange: (List<Fencer>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var club by remember { mutableStateOf("") }
    var federationNumber by remember { mutableStateOf("") }
    var selectedWeapon by remember { mutableStateOf(Weapon.EPEE) }
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Gestión de Tiradores", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                TextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                TextField(
                    value = club, 
                    onValueChange = { club = it }, 
                    label = { Text("Club") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                TextField(
                    value = federationNumber, 
                    onValueChange = { federationNumber = it }, 
                    label = { Text("Nº Licencia") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Arma: ${selectedWeapon.name}")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        Weapon.entries.forEach { weapon ->
                            DropdownMenuItem(
                                text = { Text(weapon.name) },
                                onClick = {
                                    selectedWeapon = weapon
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Button(onClick = {
                    if (name.isNotBlank() && club.isNotBlank()) {
                        onFencersChange(fencers + Fencer(name, club, federationNumber, selectedWeapon))
                        name = ""
                        club = ""
                        federationNumber = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Añadir Tirador")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(fencers) { fencer ->
                ListItem(
                    headlineContent = { Text(fencer.name) },
                    supportingContent = { Text("${fencer.club} - ${fencer.federationNumber} (${fencer.weapon})") },
                    trailingContent = {
                        IconButton(onClick = { onFencersChange(fencers - fencer) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
