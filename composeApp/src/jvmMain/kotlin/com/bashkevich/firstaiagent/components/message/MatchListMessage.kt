package com.bashkevich.firstaiagent.components.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.match.domain.ParticipantInShortDoublesMatch
import com.bashkevich.firstaiagent.model.match.domain.ParticipantInShortSinglesMatch
import com.bashkevich.firstaiagent.model.match.remote.mapToDisplayedString
import com.bashkevich.tennisscorekeeper.model.match.domain.ShortMatch
import kotlin.collections.forEach

@Composable
fun MatchItemChatMessage(
    modifier: Modifier = Modifier,
    match: ShortMatch,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val firstParticipant = match.firstParticipant
        val secondParticipant = match.secondParticipant

        when {
            (firstParticipant is ParticipantInShortSinglesMatch && secondParticipant is ParticipantInShortSinglesMatch) -> {
                val firstPlayer = firstParticipant.player
                val secondPlayer = secondParticipant.player

                Text(
                    text = "${firstPlayer.surname} ${firstPlayer.name} - ${secondPlayer.surname} ${secondPlayer.name}",
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }

            (firstParticipant is ParticipantInShortDoublesMatch && secondParticipant is ParticipantInShortDoublesMatch) -> {
                val firstPairFirstPlayer = firstParticipant.firstPlayer
                val firstPairSecondPlayer = firstParticipant.secondPlayer
                val secondPairFirstPlayer = secondParticipant.firstPlayer
                val secondPairSecondPlayer = secondParticipant.secondPlayer

                Text(
                    text = "${firstPairFirstPlayer.surname} ${firstPairFirstPlayer.name} / ${firstPairSecondPlayer.surname} ${firstPairSecondPlayer.name} - ${secondPairFirstPlayer.surname} ${secondPairFirstPlayer.name} / ${secondPairSecondPlayer.surname} ${secondPairSecondPlayer.name}",
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
        Text(
            text = "Статус: ${match.status.mapToDisplayedString()}", color = textColor
        )
    }
}

@Composable
fun MatchListChatMessage(
    modifier: Modifier = Modifier,
    matches: List<ShortMatch>,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        matches.forEach { item ->
            MatchItemChatMessage(
                match = item,
                textColor = textColor
            )
        }
    }
}