package ru.lastsave.diary

data class Game(
    val id: Long, val title: String, val world: String, val partner: String,
    val status: Int, val updated: Long
)

data class Session(
    val id: Long, val gameId: Long, val place: String, val result: String,
    val plan: String, val date: Long
)

object Diary {
    const val ACTIVE = 0
    const val PAUSED = 1
    const val DONE = 2
    const val ALL = -1

    fun validGame(title: String, world: String) = title.isNotBlank() && world.isNotBlank()
    fun validSession(place: String, result: String) = place.isNotBlank() && result.isNotBlank()

    fun select(games: List<Game>, query: String, status: Int, byName: Boolean): List<Game> {
        val text = query.trim()
        val found = games.filter {
            (status == ALL || it.status == status) &&
                (it.title.contains(text, ignoreCase = true) || it.world.contains(text, ignoreCase = true))
        }
        return if (byName) found.sortedBy { it.title.lowercase() }
        else found.sortedByDescending { it.updated }
    }
}
