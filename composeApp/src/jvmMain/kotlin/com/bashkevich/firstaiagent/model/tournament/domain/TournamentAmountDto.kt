package com.bashkevich.firstaiagent.model.tournament.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentAmountDto(
    @SerialName("total_tournaments")
    val totalTournaments: Int,
)

val SAMPLE_TOURNAMENT_AMOUNT = TournamentAmountDto(5)