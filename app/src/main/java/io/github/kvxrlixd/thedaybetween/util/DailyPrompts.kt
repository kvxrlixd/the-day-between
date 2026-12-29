package io.github.kvxrlixd.thedaybetween.util

import java.time.LocalDate

object DailyPrompts {
    val all = listOf(
        "What is one small detail from today you don't want to forget?",
        "Who or what made today a little easier?",
        "What took most of your energy today?",
        "If today were a short chapter title, what would you call it?",
        "What is one thing you handled well today?",
        "Did anything surprise you today?",
        "What are you looking forward to tomorrow?",
        "What felt heavy today, and can you set it down for tonight?",
        "What is one ordinary moment that actually felt good?",
        "What did you learn or notice today?",
        "What would you do differently if you could replay this afternoon?",
        "What sound, place, or conversation stood out today?",
    )

    fun forDate(date: LocalDate = DayClock.today(), offset: Int = 0): String {
        val index = Math.floorMod(date.toEpochDay().toInt() + offset, all.size)
        return all[index]
    }
}
