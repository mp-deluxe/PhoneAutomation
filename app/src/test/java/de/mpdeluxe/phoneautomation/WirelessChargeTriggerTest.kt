package de.mpdeluxe.phoneautomation

import de.mpdeluxe.phoneautomation.WirelessChargeTrigger.Event
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WirelessChargeTriggerTest {

    private val trigger = WirelessChargeTrigger()

    @Test
    fun firstReportOnlySetsBaseline() {
        assertNull(trigger.update(true))
        assertNull(trigger.update(true))
    }

    @Test
    fun startsOncePerChargingSession() {
        trigger.update(false)
        assertEquals(Event.STARTED, trigger.update(true))
        assertNull(trigger.update(true))
    }

    @Test
    fun stopsAndCanStartAgain() {
        trigger.update(false)
        trigger.update(true)
        assertEquals(Event.STOPPED, trigger.update(false))
        assertNull(trigger.update(false))
        assertEquals(Event.STARTED, trigger.update(true))
    }
}
