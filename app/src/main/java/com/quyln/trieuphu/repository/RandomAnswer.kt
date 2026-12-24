package com.quyln.trieuphu.repository

import java.util.Random
import kotlin.math.max

class RandomAnswer : ArrayList<Int>() {

    companion object {
        private val random = Random()

        @JvmStatic
        fun generateCorrect(trueCaseIndex: Int): RandomAnswer {
            val percents = RandomAnswer()
            for (i in 0..3) {
                percents.add(0)
            }

            val correctPercent: Int = 30 + random.nextInt(16)
            percents[trueCaseIndex] = correctPercent

            val wrongIndexes: MutableList<Int> = ArrayList()
            for (i in 0..3) {
                if (i != trueCaseIndex) {
                    wrongIndexes.add(i)
                }
            }
            wrongIndexes.shuffle()

            val closeIndex: Int = wrongIndexes[0]
            val closePercent: Int = correctPercent - (5 + random.nextInt(10))
            percents[closeIndex] = closePercent

            val remainingPercent = 100 - correctPercent - closePercent
            val index2: Int = wrongIndexes[1]
            val index3: Int = wrongIndexes[2]
            val cap = closePercent - 1
            var part1 = 5 + random.nextInt(max(1, minOf(remainingPercent - 10, cap - 5)))
            var part2 = remainingPercent - part1

            if (part2 < 5) {
                part2 = 5
                part1 = remainingPercent - part2
            }

            percents[index2] = part1
            percents[index3] = part2

            var currentSum = 0
            for (p in percents) currentSum += p

            if (currentSum != 100) {
                val diff = 100 - currentSum
                percents[closeIndex] = percents[closeIndex] + diff
            }

            return percents
        }
    }
}