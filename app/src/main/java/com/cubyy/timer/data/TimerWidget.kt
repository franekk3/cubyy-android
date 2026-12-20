package com.cubyy.timer.data

enum class TimerWidget(val label: String, val description: String) {
    AO5("Ao5", "Average of the last 5 solves"),
    AO12("Ao12", "Average of the last 12 solves"),
    BEST("Best", "Best single in the current session"),
    SOLVES("Solves", "Number of solves in the current session"),
    AO50("Ao50", "Average of the last 50 solves"),
    AO100("Ao100", "Average of the last 100 solves"),
    AO1000("Ao1000", "Average of the last 1000 solves"),
    MEAN("Mean", "Mean of all valid solves in the current session"),
    BEST_TODAY("Best today", "Best single today in the current session"),
    WORST("Worst", "Worst valid single in the current session"),
    LAST("Last", "Most recent solve in the current session");

    companion object {
        val defaults = listOf(AO5, AO12, BEST, SOLVES)

        fun normalize(values: List<String>): List<TimerWidget> {
            val selected = values.mapNotNull { name -> entries.firstOrNull { it.name == name } }
                .distinct().take(4).toMutableList()
            for (widget in defaults + entries) {
                if (selected.size == 4) break
                if (widget !in selected) selected.add(widget)
            }
            return selected
        }
    }
}
