package com.cubyy.timer.data

import java.util.UUID

enum class Penalty {
    NONE,
    PLUS_TWO,
    DNF
}

data class Solve(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val timeMillis: Long,
    val scramble: String,
    val penalty: Penalty = Penalty.NONE,
    val moveCount: Int? = null,
    val reconstruction: String? = null,
    val cubeName: String? = null,
    val sessionName: String = "Default",
    val sessionId: String = "",
    val eventId: String = "333",
    val multiBlindAttempted: Int? = null,
    val multiBlindSolved: Int? = null
) {
    val effectiveTimeMillis: Long
        get() = when (penalty) {
            Penalty.NONE -> timeMillis
            Penalty.PLUS_TWO -> timeMillis + 2000
            Penalty.DNF -> Long.MAX_VALUE
        }

    val turnsPerSecond: Double?
        get() {
            if (moveCount == null || moveCount <= 0 || timeMillis <= 0) return null
            return (moveCount.toDouble() / (timeMillis.toDouble() / 1000.0))
        }

    fun formattedTime(includePenalty: Boolean = true): String {
        if (eventId == "333mbf" && multiBlindAttempted != null && multiBlindSolved != null) {
            if (penalty == Penalty.DNF) return "DNF (${multiBlindSolved}/${multiBlindAttempted})"
            val difference = 2 * multiBlindSolved - multiBlindAttempted
            if (difference < 0 || multiBlindSolved == 1) return "DNF (${multiBlindSolved}/${multiBlindAttempted})"
            val recordedTime = timeMillis + if (penalty == Penalty.PLUS_TWO) 2_000L else 0L
            val plus = if (penalty == Penalty.PLUS_TWO && includePenalty) "+" else ""
            return "${multiBlindSolved}/${multiBlindAttempted} in ${formatMillis(recordedTime)}$plus"
        }
        return when (penalty) {
            Penalty.DNF -> if (includePenalty) "DNF (${formatMillis(timeMillis)})" else "DNF"
            Penalty.PLUS_TWO -> if (includePenalty) "${formatMillis(timeMillis + 2000)}+" else formatMillis(timeMillis + 2000)
            Penalty.NONE -> formatMillis(timeMillis)
        }
    }

    companion object {
        fun formatMillis(millis: Long): String {
            if (millis == Long.MAX_VALUE) return "DNF"
            val totalSeconds = millis / 1000
            val fractionHundredths = (millis % 1000) / 10
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60

            if (millis < 0) return String.format("%d.%02d", seconds, fractionHundredths)
            return buildString(12) {
                if (minutes > 0) {
                    append(minutes)
                    append(':')
                    if (seconds < 10) append('0')
                }
                append(seconds)
                append('.')
                if (fractionHundredths < 10) append('0')
                append(fractionHundredths)
            }
        }
    }
}

data class SessionStats(
    val solveCount: Int = 0,
    val bestSingle: Long? = null,
    val worstSingle: Long? = null,
    val currentAo5: Long? = null,
    val bestAo5: Long? = null,
    val currentAo12: Long? = null,
    val bestAo12: Long? = null,
    val sessionMean: Long? = null,
    val averageTps: Double? = null
)

object StatisticsCalculator {

    fun calculateAo3(solves: List<Solve>): Long? = calculateRollingAverage(solves, 3, 1)

    fun calculateAo100(solves: List<Solve>): Long? = calculateRollingAverage(solves, 100, 5)

    fun calculateAo500(solves: List<Solve>): Long? = calculateRollingAverage(solves, 500, 25)

    fun calculateAo1000(solves: List<Solve>): Long? = calculateRollingAverage(solves, 1000, 50)

    fun calculateAo5(solves: List<Solve>): Long? {
        return calculateRollingAverage(solves, 5, 1)
    }

    fun calculateAo12(solves: List<Solve>): Long? {
        return calculateRollingAverage(solves, 12, 1)
    }

    fun calculateAverage(solves: List<Solve>, count: Int): Long? {
        require(count >= 3)
        val trimCount = if (count < 50) 1 else (count + 19) / 20
        return calculateRollingAverage(solves, count, trimCount)
    }

    private fun calculateRollingAverage(solves: List<Solve>, count: Int, trimCount: Int): Long? {
        if (solves.size < count) return null
        return calculateTrimmedAverage(solves.takeLast(count), trimCount)
    }

    private fun calculateTrimmedAverage(solves: List<Solve>, trimCount: Int): Long? {
        val dnfCount = solves.count { it.penalty == Penalty.DNF }
        if (dnfCount > trimCount) return Long.MAX_VALUE // DNF

        val times = solves.map { it.effectiveTimeMillis }.sorted()
        // Trim best and worst
        val trimmed = times.subList(trimCount, times.size - trimCount)
        if (trimmed.any { it == Long.MAX_VALUE }) return Long.MAX_VALUE

        return trimmed.average().toLong()
    }

    // Ao5 and Ao12 discard one best and one worst result from each window.
    private fun bestTrimmedWindow(solves: List<Solve>, size: Int): Long? {
        var best: Long? = null
        for (start in 0..(solves.size - size)) {
            var minimum = Long.MAX_VALUE
            var maximum = Long.MIN_VALUE
            var sum = 0.0
            var dnfs = 0
            for (index in start until start + size) {
                val time = solves[index].effectiveTimeMillis
                if (time == Long.MAX_VALUE) {
                    dnfs++
                    continue
                }
                if (time < minimum) minimum = time
                if (time > maximum) maximum = time
                sum += time
            }
            if (dnfs > 1) continue
            val average = if (dnfs == 1) {
                ((sum - minimum) / (size - 2)).toLong()
            } else {
                ((sum - minimum - maximum) / (size - 2)).toLong()
            }
            if (best == null || average < best) best = average
        }
        return best
    }

    fun calculateSessionStats(solves: List<Solve>): SessionStats {
        if (solves.isEmpty()) return SessionStats()

        var bestSingle: Long? = null
        var worstSingle: Long? = null
        var timeSum = 0.0
        var validCount = 0
        var tpsSum = 0.0
        var tpsCount = 0
        for (solve in solves) {
            if (solve.penalty != Penalty.DNF) {
                val time = solve.effectiveTimeMillis
                if (bestSingle == null || time < bestSingle) bestSingle = time
                if (worstSingle == null || time > worstSingle) worstSingle = time
                timeSum += time
                validCount++
            }
            solve.turnsPerSecond?.let {
                tpsSum += it
                tpsCount++
            }
        }
        val sessionMean = if (validCount > 0) (timeSum / validCount).toLong() else null
        val avgTps = if (tpsCount > 0) tpsSum / tpsCount else null
        val currentAo5 = calculateAo5(solves)
        val currentAo12 = calculateAo12(solves)
        val bestAo5 = bestTrimmedWindow(solves, 5)
        val bestAo12 = bestTrimmedWindow(solves, 12)

        return SessionStats(
            solveCount = solves.size,
            bestSingle = bestSingle,
            worstSingle = worstSingle,
            currentAo5 = currentAo5,
            bestAo5 = bestAo5,
            currentAo12 = currentAo12,
            bestAo12 = bestAo12,
            sessionMean = sessionMean,
            averageTps = avgTps
        )
    }
}

