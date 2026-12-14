package ru.lastsave.diary

import org.junit.Assert.*
import org.junit.Test

class DiaryTest {
    private val first = Game(1, "Terraria", "Город", "", Diary.PAUSED, 1)
    private val second = Game(2, "Project Zomboid", "Лес", "Дима", Diary.ACTIVE, 2)
    private val games = listOf(first, second)

    @Test fun gameNeedsTitleAndWorld() {
        assertFalse(Diary.validGame(" ", "Мир"))
        assertFalse(Diary.validGame("Игра", ""))
        assertTrue(Diary.validGame("Игра", "Мир"))
    }

    @Test fun sessionNeedsPlaceAndResult() {
        assertFalse(Diary.validSession("", "Нашли дом"))
        assertFalse(Diary.validSession("Дом", "  "))
        assertTrue(Diary.validSession("Дом", "Построили базу"))
    }

    @Test fun searchIgnoresCaseAndSpaces() {
        assertEquals(listOf(second), Diary.select(games, "  ZOM  ", Diary.ALL, false))
    }

    @Test fun searchRussianWorld() {
        assertEquals(listOf(first), Diary.select(games, "ГОРОД", Diary.ALL, false))
    }

    @Test fun filterAndQueryWorkTogether() {
        assertTrue(Diary.select(games, "лес", Diary.PAUSED, false).isEmpty())
        assertEquals(listOf(second), Diary.select(games, "", Diary.ACTIVE, false))
    }

    @Test fun recentFirst() {
        assertEquals(listOf(second, first), Diary.select(games, "", Diary.ALL, false))
    }

    @Test fun byTitleEvenWhenOlder() {
        val older = second.copy(updated = 0)
        assertEquals(listOf(older, first), Diary.select(listOf(first, older), "", Diary.ALL, true))
    }

    @Test fun emptyLibrary() {
        assertTrue(Diary.select(emptyList(), "", Diary.ALL, true).isEmpty())
    }
}
