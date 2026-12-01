package dev.kevin.palabre.domain.awale

import kotlin.jvm.JvmInline

/** Un camp de l'awalé : 0 = Sud (cases 0 à 5), 1 = Nord (cases 6 à 11). */
@JvmInline
value class Player(
    val index: Int,
) {
    init {
        require(index == 0 || index == 1) { "Camp inconnu : $index" }
    }

    val other: Player get() = if (index == 0) NORTH else SOUTH

    companion object {
        val SOUTH = Player(0)
        val NORTH = Player(1)

        fun of(index: Int): Player = if (index == 0) SOUTH else NORTH
    }
}
