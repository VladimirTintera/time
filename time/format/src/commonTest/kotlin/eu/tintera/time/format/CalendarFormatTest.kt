package eu.tintera.time.format

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarFormatTest {

    @Test
    fun testBuilderDefaultValues() {
        val components = CalendarFormatScope().build()
        assertNull(components.years)
        assertNull(components.months)
        assertNull(components.days)
    }

    @Test
    fun testBuilderDsl() {
        val components = CalendarFormat {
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
        val original = CalendarFormat {
            years = UnitVisibility.Required
            months = UnitVisibility.Auto
        }
        val copied = CalendarFormat {
            from(original)
        }
        assertEquals(UnitVisibility.Required, copied.years)
        assertEquals(UnitVisibility.Auto, copied.months)
        assertNull(copied.days)
    }

    @Test
    fun testFullFunctions() {
        val fullAuto = CalendarFormat {
            full(UnitVisibility.Auto)
        }
        assertEquals(UnitVisibility.Auto, fullAuto.years)
        assertEquals(UnitVisibility.Auto, fullAuto.months)
        assertEquals(UnitVisibility.Auto, fullAuto.days)

        val fullAuto2 = CalendarFormat {
            fullAuto()
        }
        assertEquals(UnitVisibility.Auto, fullAuto2.years)
        assertEquals(UnitVisibility.Auto, fullAuto2.months)
        assertEquals(UnitVisibility.Auto, fullAuto2.days)

        val fullRequired = CalendarFormat {
            fullRequired()
        }
        assertEquals(UnitVisibility.Required, fullRequired.years)
        assertEquals(UnitVisibility.Required, fullRequired.months)
        assertEquals(UnitVisibility.Required, fullRequired.days)
    }
}
