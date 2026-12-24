package com.bugenzhao.mnga.ui.screens.topicdetails

import com.bugenzhao.mnga.storage.TopicResumeFrom

internal data class ReadingPosition(val current: Int, val highest: Int) {
    fun after(previous: ReadingPosition?): ReadingPosition =
        copy(highest = maxOf(highest, previous?.highest ?: 0))
}

internal fun resumeFloor(mode: TopicResumeFrom, last: Int, highest: Int, replies: Int): Int? {
    val target = when (mode) {
        TopicResumeFrom.NONE -> return null
        TopicResumeFrom.LAST -> last
        TopicResumeFrom.HIGHEST -> if (highest > 0 && highest < replies) highest + 1 else highest
    }
    return minOf(target, replies).takeIf { it > 0 }
}

internal fun viewportPosition(keys: List<Any>, hasMainPost: Boolean): ReadingPosition? {
    val floors = keys.mapNotNull { key ->
        when {
            key == "header" && hasMainPost -> 0
            key is String && key.startsWith("floor_") -> key.substringAfter('_').toIntOrNull()
            else -> null
        }
    }
    return ReadingPosition(floors.firstOrNull() ?: return null, floors.maxOrNull() ?: return null)
}
