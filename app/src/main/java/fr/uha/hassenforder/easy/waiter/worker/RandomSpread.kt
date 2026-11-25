package fr.uha.hassenforder.easy.waiter.worker

import kotlin.random.Random

class RandomSpread (
    private val granularity : Int = 250
) {
    private val size = 1000 / granularity

    fun getLong (from : Int, until : Int) : Long {
        return (Random.nextInt(from*size, until*size) * granularity).toLong()
    }

}