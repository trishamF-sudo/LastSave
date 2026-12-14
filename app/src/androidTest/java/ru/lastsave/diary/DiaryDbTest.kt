package ru.lastsave.diary

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DiaryDbTest {
    @Test fun saveReopenEditAndDelete() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = "test-${System.nanoTime()}.db"
        try {
            val id = DiaryDb(context, file).use { db ->
                val gameId = db.saveGame(Game(0, "Test", "Forest", "", Diary.ACTIVE, 10))
                db.saveSession(Session(0, gameId, "Camp", "Ready", "Travel", 20))
                gameId
            }
            DiaryDb(context, file).use { db ->
                val game = requireNotNull(db.game(id))
                assertEquals("Forest", game.world)
                db.saveGame(game.copy(status = Diary.DONE))
                assertEquals(Diary.DONE, db.game(id)?.status)
                val entry = db.sessions(id).single()
                db.saveSession(entry.copy(plan = "Sleep"))
                assertEquals("Sleep", db.sessions(id).single().plan)
                db.deleteSession(entry.id)
                assertTrue(db.sessions(id).isEmpty())
                db.saveSession(entry.copy(id = 0))
                db.deleteGame(id)
                assertNull(db.game(id))
                assertTrue(db.sessions(id).isEmpty())
                assertEquals(3, db.games().size)
            }
        } finally {
            context.deleteDatabase(file)
        }
    }
}
