package de.quizassistent.kahoot.core

object AppLog {
    private val events = mutableListOf<ScanEvent>()
    private val listeners = mutableListOf<(List<ScanEvent>) -> Unit>()

    @Synchronized
    fun add(level: LogLevel, message: String) {
        events.add(0, ScanEvent(System.currentTimeMillis(), level, message))
        while (events.size > 80) events.removeAt(events.size - 1)
        val snapshot = events.toList()
        listeners.forEach { it(snapshot) }
    }

    @Synchronized
    fun snapshot(): List<ScanEvent> = events.toList()

    @Synchronized
    fun addListener(listener: (List<ScanEvent>) -> Unit) {
        listeners.add(listener)
        listener(events.toList())
    }

    @Synchronized
    fun removeListener(listener: (List<ScanEvent>) -> Unit) {
        listeners.remove(listener)
    }

    @Synchronized
    fun clear() {
        events.clear()
        listeners.forEach { it(emptyList()) }
    }
}
