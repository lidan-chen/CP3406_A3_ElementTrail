package com.example.elementtrail.model

import kotlin.math.abs
import kotlin.random.Random

data class Element(val number: Int, val symbol: String, val name: String)

enum class Mode(val label: String) {
    SYMBOL("Symbol recall"),
    NEIGHBOUR("Atomic neighbours")
}

data class Question(
    val element: Element,
    val cue: String,
    val prompt: String,
    val choices: List<String>,
    val explanation: String
)

val starterDeck = listOf(
    Element(1, "H", "Hydrogen"), Element(2, "He", "Helium"),
    Element(3, "Li", "Lithium"), Element(4, "Be", "Beryllium"),
    Element(5, "B", "Boron"), Element(6, "C", "Carbon"),
    Element(7, "N", "Nitrogen"), Element(8, "O", "Oxygen"),
    Element(9, "F", "Fluorine"), Element(10, "Ne", "Neon")
)

object QuizEngine {
    fun next(
        deck: List<Element>,
        mode: Mode,
        previousNumber: Int? = null,
        random: Random = Random.Default
    ): Question {
        require(deck.size >= 4 && deck.map { it.name }.distinct().size == deck.size)
        val byNumber = deck.associateBy { it.number }
        val eligible = deck.filter {
            mode == Mode.SYMBOL || byNumber.containsKey(it.number - 1)
        }
        require(eligible.isNotEmpty())
        val fresh = eligible.filter { it.number != previousNumber }
        val target = fresh.ifEmpty { eligible }.random(random)
        val nearby = deck.filter { it != target }.sortedBy { abs(it.number - target.number) }
        val distractors = nearby.take(6).shuffled(random).take(3)
        val options = (distractors + target).map { it.name }.shuffled(random)

        return when (mode) {
            Mode.SYMBOL -> Question(
                target, target.symbol, "Which element has this symbol?", options,
                "${target.symbol} is ${target.name}. Its atomic number is ${target.number}."
            )
            Mode.NEIGHBOUR -> {
                val before = byNumber.getValue(target.number - 1)
                Question(
                    target, "${before.symbol} · ${before.number}",
                    "Which element comes immediately after ${before.name} by atomic number?",
                    options,
                    "${target.name} (${target.symbol}) has ${target.number} protons, " +
                        "one more than ${before.name}."
                )
            }
        }
    }
}
