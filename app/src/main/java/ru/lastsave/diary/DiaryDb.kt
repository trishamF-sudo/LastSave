package ru.lastsave.diary

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DiaryDb(private val context: Context, name: String = "lastsave.db") :
    SQLiteOpenHelper(context, name, null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE games (
            id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, world TEXT NOT NULL,
            partner TEXT NOT NULL, status INTEGER NOT NULL CHECK(status BETWEEN 0 AND 2),
            updated INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE sessions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            game_id INTEGER NOT NULL REFERENCES games(id) ON DELETE CASCADE,
            place TEXT NOT NULL, result TEXT NOT NULL, plan TEXT NOT NULL, date INTEGER NOT NULL)""")
        db.execSQL("CREATE INDEX sessions_game ON sessions(game_id, id)")
        // Примеры добавляются только при создании базы.
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        fun sample(id: Int) = context.resources.getStringArray(id)
        val a = sample(R.array.sample_first)
        val b = sample(R.array.sample_second)
        val c = sample(R.array.sample_third)
        fun example(row: Array<String>, status: Int, time: Long): Long {
            val game = Game(0, row[0], row[1], row[2], status, time)
            return db.insertOrThrow("games", null, gameValues(game))
        }
        example(c, Diary.DONE, now - 7 * day)
        example(b, Diary.PAUSED, now - 3 * day)
        val id = example(a, Diary.ACTIVE, now - day)
        db.insertOrThrow("sessions", null, sessionValues(Session(0, id, a[3], a[4], a[5], now - 2 * day)))
        db.insertOrThrow("sessions", null, sessionValues(Session(0, id, a[6], a[7], a[8], now - day)))
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    private fun gameValues(game: Game) = ContentValues().apply {
        put("title", game.title)
        put("world", game.world)
        put("partner", game.partner)
        put("status", game.status)
        put("updated", game.updated)
    }

    private fun sessionValues(session: Session) = ContentValues().apply {
        put("game_id", session.gameId)
        put("place", session.place)
        put("result", session.result)
        put("plan", session.plan)
        put("date", session.date)
    }

    private fun Cursor.game() = Game(getLong(0), getString(1), getString(2),
        getString(3), getInt(4), getLong(5))

    fun games(): List<Game> = readableDatabase.rawQuery(
        "SELECT id, title, world, partner, status, updated FROM games ORDER BY updated DESC, id DESC", null
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.game()) } }

    fun game(id: Long): Game? = readableDatabase.rawQuery(
        "SELECT id, title, world, partner, status, updated FROM games WHERE id = ?", arrayOf(id.toString())
    ).use { if (it.moveToFirst()) it.game() else null }

    fun saveGame(game: Game): Long {
        require(Diary.validGame(game.title, game.world))
        val values = gameValues(game)
        if (game.id == 0L) return writableDatabase.insertOrThrow("games", null, values)
        writableDatabase.update("games", values, "id = ?", arrayOf(game.id.toString()))
        return game.id
    }

    fun deleteGame(id: Long) {
        writableDatabase.delete("games", "id = ?", arrayOf(id.toString()))
    }

    fun sessions(gameId: Long): List<Session> = readableDatabase.rawQuery(
        "SELECT id, game_id, place, result, plan, date FROM sessions WHERE game_id = ? ORDER BY id DESC",
        arrayOf(gameId.toString())
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(Session(c.getLong(0), c.getLong(1), c.getString(2),
                c.getString(3), c.getString(4), c.getLong(5)))
        }
    }

    fun saveSession(session: Session) {
        require(Diary.validSession(session.place, session.result))
        val db = writableDatabase
        // Запись и обновление времени прохождения выполняются вместе.
        db.beginTransaction()
        try {
            val values = sessionValues(session)
            if (session.id == 0L) db.insertOrThrow("sessions", null, values)
            else db.update("sessions", values, "id = ? AND game_id = ?",
                arrayOf(session.id.toString(), session.gameId.toString()))
            db.execSQL("UPDATE games SET updated = ? WHERE id = ?",
                arrayOf(System.currentTimeMillis(), session.gameId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteSession(id: Long) {
        writableDatabase.delete("sessions", "id = ?", arrayOf(id.toString()))
    }
}
