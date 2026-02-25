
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
fun RefereeManagementScreen() {
    var referees by remember { mutableStateOf(listOf<Referee>()) }
    var name by remember { mutableStateOf("") }
    var federationNumber by remember { mutableStateOf("") }
    var selectedWeapon by remember { mutableStateOf(Weapon.EPEE) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Gestión de Árbitros", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                TextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = federationNumber, 
                    onValueChange = { federationNumber = it }, 
                    label = { Text("Nº Licencia") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Especialidad:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Weapon.values().forEach { weapon ->
                        RadioButton(
                            selected = selectedWeapon == weapon,
                            onClick = { selectedWeapon = weapon }
                        )
                        Text(weapon.name, modifier = Modifier.padding(end = 16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    if (name.isNotBlank() && federationNumber.isNotBlank()) {
                        referees = referees + Referee(name, federationNumber, listOf(selectedWeapon))
                        name = ""
                        federationNumber = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("Añadir Árbitro")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(referees) { referee ->
                ListItem(
                    headlineContent = { Text(referee.name) },
                    supportingContent = { Text("Licencia: ${referee.federationNumber} - ${referee.specialties.joinToString { it.name }}") },
                    trailingContent = {
                        IconButton(onClick = { referees = referees - referee }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
