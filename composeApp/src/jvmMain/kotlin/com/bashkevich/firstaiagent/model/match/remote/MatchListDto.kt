package com.bashkevich.firstaiagent.model.match.remote


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MatchListDto(
    @SerialName("matches")
    val matches: List<ShortMatchDto>
)

val SAMPLE_LIST_MATCHES = MatchListDto(matches = listOf(SAMPLE_SINGLES_SHORT_MATCH_DTO,
    SAMPLE_DOUBLES_SHORT_MATCH_DTO
))
