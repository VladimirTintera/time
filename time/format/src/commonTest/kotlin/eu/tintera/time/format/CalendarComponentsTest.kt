package eu.tintera.time.format

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarComponentsTest {

    @Test
    fun testBuilderDefaultValues() {
        val components = CalendarComponentsBuilder().build()
        assertNull(components.years)
        assertNull(components.months)
        assertNull(components.days)
    }

    @Test
    fun testBuilderDsl() {
        val components = CalendarComponents {
            years = UnitVisibility.Required
            months = UnitVisibility.Auto
            days = UnitVisibility.Required
        }
        assertEquals(UnitVisibility.Required, components.years)
        assertEquals(UnitVisibility.Auto, components.months)
        assertEquals(UnitVisibility.Required, components.days)
    }

    @Test
    fun testFromCopy() {
        val original = CalendarComponents {
            years = UnitVisibility.Required
            months = UnitVisibility.Auto
        }
        val copied = CalendarComponents {
            from(original)
        }
        assertEquals(UnitVisibility.Required, copied.years)
        assertEquals(UnitVisibility.Auto, copied.months)
        assertNull(copied.days)
    }

    @Test
    fun testFullFunctions() {
        val fullAuto = CalendarComponents {
            full(UnitVisibility.Auto)
        }
        assertEquals(UnitVisibility.Auto, fullAuto.years)
        assertEquals(UnitVisibility.Auto, fullAuto.months)
        assertEquals(UnitVisibility.Auto, fullAuto.days)

        val fullAuto2 = CalendarComponents {
            fullAuto()
        }
        assertEquals(UnitVisibility.Auto, fullAuto2.years)
        assertEquals(UnitVisibility.Auto, fullAuto2.months)
        assertEquals(UnitVisibility.Auto, fullAuto2.days)

        val fullRequired = CalendarComponents {
            fullRequired()
        }
        assertEquals(UnitVisibility.Required, fullRequired.years)
        assertEquals(UnitVisibility.Required, fullRequired.months)
        assertEquals(UnitVisibility.Required, fullRequired.days)
    }
}
