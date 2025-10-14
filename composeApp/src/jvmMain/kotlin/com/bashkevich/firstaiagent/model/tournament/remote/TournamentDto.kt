package com.bashkevich.firstaiagent.model.tournament.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentDto(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("type")
    val type: TournamentType,
    @SerialName("status")
    val status: TournamentStatus,
)

enum class TournamentType {
    SINGLES, DOUBLES
}

fun TournamentType.mapToDisplayedString() = when (this) {
    TournamentType.SINGLES -> "Одиночный"
    TournamentType.DOUBLES -> "Парный"
}

fun TournamentStatus.mapToDisplayedString() = when (this) {
    TournamentStatus.NOT_STARTED -> "не начался"
    TournamentStatus.IN_PROGRESS -> "идёт сейчас"
    TournamentStatus.COMPLETED -> "завершен"
}

enum class TournamentStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED
}