package com.bashkevich.firstaiagent.model.match.domain

import com.bashkevich.firstaiagent.model.match.remote.PlayerInParticipantDto

data class PlayerInParticipant(
    val id: String,
    val surname: String,
    val name: String,
)

fun PlayerInParticipantDto.toDomain() = PlayerInParticipant(
    id = this.id,
    surname = this.surname,
    name = this.name
)