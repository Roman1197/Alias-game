package com.aliasgame.hebrew.words

data class Category(val name: String, val emoji: String, val words: List<String>)

object WordBank {
    val categories: List<Category> = listOf(
        category01,
        category02,
        category03,
        category04,
        category05,
        category06,
        category07,
        category08,
        category09,
        category10,
        category11,
        category12,
        category13,
        category14,
    )
}
