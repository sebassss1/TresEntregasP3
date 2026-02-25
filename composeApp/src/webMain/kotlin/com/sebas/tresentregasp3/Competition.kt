
package com.sebas.tresentregasp3

import kotlinx.serialization.Serializable

@Serializable
data class Competition(
    val name: String,
    val organizingEntity: String,
    val date: String,
    val location: String,
    val weapon: Weapon,
    val administrator: String
)

@Serializable
enum class Weapon {
    EPEE,
    FOIL,
    SABRE
}

@Serializable
data class Fencer(
    val name: String,
    val club: String,
    val federationNumber: String,
    val weapon: Weapon = Weapon.EPEE
)

@Serializable
data class Referee(
    val name: String,
    val federationNumber: String,
    val specialties: List<Weapon>
)

@Serializable
data class Bout(
    val referee: Referee? = null,
    val fencer1: Fencer,
    val fencer2: Fencer,
    val touches1to2: Int,
    val touches2to1: Int
)

@Serializable
data class Poule(
    val id: Int,
    val bouts: List<Bout> = emptyList(),
    val fencers: List<Fencer> = emptyList(),
    val referees: List<Referee> = emptyList(),
    val pistas: List<String> = emptyList()
)

@Serializable
data class DirectElimination(
    val bouts: List<Bout>
)

@Serializable
data class Classification(
    val fencers: List<Fencer>
)

@Serializable
data class Club(
    val name: String,
    val federationNumber: String
)
