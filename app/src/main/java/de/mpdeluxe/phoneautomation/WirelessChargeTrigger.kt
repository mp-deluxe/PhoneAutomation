package de.mpdeluxe.phoneautomation

/** Erkennt aus den fortlaufenden Akkumeldungen Beginn und Ende des kabellosen Ladens. */
class WirelessChargeTrigger {

    enum class Event { STARTED, STOPPED }

    private var wasWireless: Boolean? = null

    /**
     * Die erste Meldung legt nur den Ausgangszustand fest: Liegt das Handy beim Start
     * der Überwachung schon auf der Ladeschale, wird nichts ausgelöst.
     */
    fun update(isWireless: Boolean): Event? {
        val previous = wasWireless
        wasWireless = isWireless
        return when {
            previous == null || previous == isWireless -> null
            isWireless -> Event.STARTED
            else -> Event.STOPPED
        }
    }
}
