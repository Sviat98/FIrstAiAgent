package com.bashkevich.firstaiagent.model.match.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ShortMatchDto(
    @SerialName("id")
    val id: String,
    @SerialName("first_participant")
    val firstParticipant: ParticipantInShortMatchDto,
    @SerialName("second_participant")
    val secondParticipant: ParticipantInShortMatchDto,
    @SerialName("status")
    val status: MatchStatus,
    @SerialName("previous_sets")
    val previousSets: List<TennisSetDto>,
    @SerialName("current_set")
    val currentSet: TennisSetDto?=null,
    @SerialName("current_game")
    val currentGame: TennisGameDto?=null,
)

@Serializable
data class TennisSetDto(
    @SerialName("first_participant_games")
    val firstParticipantGames: Int,
    @SerialName("second_participant_games")
    val secondParticipantGames: Int,
)

@Serializable
data class TennisGameDto(
    @SerialName("first_participant_points")
    val firstParticipantPoints: String,
    @SerialName("second_participant_points")
    val secondParticipantPoints: String,
)

enum class MatchStatus{
    NOT_STARTED,IN_PROGRESS,PAUSED,COMPLETED
}
fun MatchStatus.mapToDisplayedString() = when (this) {
    MatchStatus.NOT_STARTED -> "не начался"
    MatchStatus.IN_PROGRESS -> "идёт сейчас"
    MatchStatus.COMPLETED -> "завершен"
    MatchStatus.PAUSED -> "приостановлен"
}

val SAMPLE_SINGLES_SHORT_MATCH_DTO = ShortMatchDto(
    id = "1",
    firstParticipant = ParticipantInShortSinglesMatchDto(
        id = "5",
        seed = 1,
        isWinner = false,
        isRetired = false,
        player = PlayerInParticipantDto(
            id = "1",
            surname = "Djokovic",
            name = "Novak",
        ),
    ),
    secondParticipant = ParticipantInShortSinglesMatchDto(
        id = "6",
        seed = null,
        isWinner = false,
        isRetired = false,
        player = PlayerInParticipantDto(
            id = "4",
            surname = "Murray",
            name = "Andy",
        ),
    ),
    status = MatchStatus.PAUSED,
    previousSets = listOf(
        TennisSetDto(firstParticipantGames = 6, secondParticipantGames = 4),
        TennisSetDto(firstParticipantGames = 3, secondParticipantGames = 6),
    ),
//    currentSet = TennisSet(firstParticipantGamesWon = 10, secondParticipantGamesWon = 9),
//    currentSetMode = null,
    currentGame = TennisGameDto(firstParticipantPoints = "30", secondParticipantPoints = "15")
)

val SAMPLE_DOUBLES_SHORT_MATCH_DTO = ShortMatchDto(
    id = "12",
    firstParticipant = ParticipantInShortDoublesMatchDto(
        id = "34",
        seed = 1,
        isWinner = true,
        isRetired = false,
        firstPlayer = PlayerInParticipantDto(
            id = "1",
            surname = "Vennegoor of Hesselink",
            name = "Jan"
        ),
        secondPlayer = PlayerInParticipantDto(
            id = "3",
            surname = "Vennegoor of Hesselink", name = "Lucas"
        ),
    ),
    secondParticipant = ParticipantInShortDoublesMatchDto(
        id = "35",
        seed = 2,
        isWinner = false,
        isRetired = false,
        firstPlayer = PlayerInParticipantDto(
            id = "4",
            surname = "Murray",
            name = "Andy",
        ),
        secondPlayer = PlayerInParticipantDto(
            id = "6",
            surname = "Federer",
            name = "Roger",
        ),
    ),
    status = MatchStatus.PAUSED,
    previousSets = listOf(
        TennisSetDto(firstParticipantGames = 10, secondParticipantGames = 4),
        TennisSetDto(firstParticipantGames = 3, secondParticipantGames = 10),
        TennisSetDto(firstParticipantGames = 10, secondParticipantGames = 4),
        TennisSetDto(firstParticipantGames = 10, secondParticipantGames = 6),
    ),
    currentSet = TennisSetDto(firstParticipantGames = 10, secondParticipantGames = 9),
    currentGame = TennisGameDto(firstParticipantPoints = "30", secondParticipantPoints = "15")
)
