package com.bashkevich.firstaiagent.model.tournament.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentListDto(
    @SerialName("tournaments")
    val tournaments: List<TournamentDto>,
)