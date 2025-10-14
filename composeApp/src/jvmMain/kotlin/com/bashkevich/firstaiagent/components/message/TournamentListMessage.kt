package com.bashkevich.firstaiagent.components.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.tournament.domain.Tournament
import com.bashkevich.firstaiagent.model.tournament.remote.mapToDisplayedString

@Composable
fun TournamentItemChatMessage(
    modifier: Modifier = Modifier,
    tournament: Tournament,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = tournament.name, fontWeight = FontWeight.Bold, color = textColor)
        Text(
            text = "Тип: ${tournament.type.mapToDisplayedString()}", color = textColor
        )
        Text(
            text = "Статус: ${tournament.status.mapToDisplayedString()}", color = textColor
        )

    }
}

@Composable
fun TournamentListChatMessage(
    modifier: Modifier = Modifier,
    tournaments: List<Tournament>,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tournaments.forEach { item ->
            TournamentItemChatMessage(
                tournament = item,
                textColor = textColor
            )
        }
    }
}