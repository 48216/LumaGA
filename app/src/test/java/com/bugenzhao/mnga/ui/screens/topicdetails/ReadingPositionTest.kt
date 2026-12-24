package com.bugenzhao.mnga.ui.screens.topicdetails

import com.bugenzhao.mnga.storage.TopicResumeFrom.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadingPositionTest {
    @Test fun lastRestoresTheSameFloorEvenAfterScrollingBack() {
        for (floor in listOf(1, 2, 19, 20, 21, 40)) {
            assertEquals(floor, resumeFloor(LAST, floor, 60, 100))
        }
        assertEquals(18, resumeFloor(LAST, 21, 60, 18))
        assertNull(resumeFloor(LAST, 0, 60, 100))
        assertNull(resumeFloor(NONE, 21, 60, 100))
    }

    @Test fun overshootingByHundredsOfPagesDoesNotPinTheResumePoint() {
        val overshoot = ReadingPosition(10000, 10004)
        val back = ReadingPosition(3200, 3203).after(overshoot)
        assertEquals(10004, back.highest)
        assertEquals(3200, resumeFloor(LAST, back.current, back.highest, 12000))
        val top = ReadingPosition(0, 2).after(back)
        assertNull(resumeFloor(LAST, top.current, top.highest, 12000))
    }

    @Test fun highestContinuesWithoutRequestingANonexistentPage() {
        assertEquals(20, resumeFloor(HIGHEST, 1, 19, 21))
        assertEquals(19, resumeFloor(HIGHEST, 1, 19, 19))
        assertNull(resumeFloor(HIGHEST, 0, 0, 30))
    }

    @Test fun viewportIgnoresPlaceholderAndHotReplies() {
        val keys = listOf("loading-prev", "header", "hot_header", "hot_9", "floor_20", "floor_21")
        assertEquals(ReadingPosition(20, 21), viewportPosition(keys, false))
        assertEquals(ReadingPosition(0, 21), viewportPosition(keys, true))
        assertNull(viewportPosition(listOf("tail"), false))
    }
}
