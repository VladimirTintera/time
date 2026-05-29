package eu.tintera.time.format

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DateTimePeriodFormatTest {

    @Test
    fun testBuilderDefaultValues() {
        val format = DateTimePeriodFormatBuilder().build()
        assertEquals(FormatStyle.Full, format.style)
        assertNull(format.maxUnitsCount)
        assertNull(format.years)
        assertNull(format.months)
        assertNull(format.days)
        assertNull(format.hours)
        assertNull(format.minutes)
        assertNull(format.seconds)
    }

    @Test
    fun testBuilderDsl() {
        val format = DateTimePeriodFormat {
            style = FormatStyle.Narrow
            maxUnitsCount = 3
            calendar {
                years = UnitVisibility.Required
                days = UnitVisibility.Auto
            }
            clock {
                hours = UnitVisibility.Required
            }
        }
        assertEquals(FormatStyle.Narrow, format.style)
        assertEquals(3, format.maxUnitsCount)
        assertEquals(UnitVisibility.Required, format.years)
        assertEquals(UnitVisibility.Auto, format.days)
        assertEquals(UnitVisibility.Required, format.hours)
        assertNull(format.months)
        assertNull(format.minutes)
        assertNull(format.seconds)
    }

    @Test
    fun testFullFunctions() {
        val fullAuto = DateTimePeriodFormat {
            full(UnitVisibility.Auto)
        }
        assertEquals(UnitVisibility.Auto, fullAuto.years)
        assertEquals(UnitVisibility.Auto, fullAuto.months)
        assertEquals(UnitVisibility.Auto, fullAuto.days)
        assertEquals(UnitVisibility.Auto, fullAuto.hours)
        assertEquals(UnitVisibility.Auto, fullAuto.minutes)
        assertEquals(UnitVisibility.Auto, fullAuto.seconds)

        val fullAuto2 = DateTimePeriodFormat {
            fullAuto()
        }
        assertEquals(UnitVisibility.Auto, fullAuto2.years)
        assertEquals(UnitVisibility.Auto, fullAuto2.months)
        assertEquals(UnitVisibility.Auto, fullAuto2.days)
        assertEquals(UnitVisibility.Auto, fullAuto2.hours)
        assertEquals(UnitVisibility.Auto, fullAuto2.minutes)
        assertEquals(UnitVisibility.Auto, fullAuto2.seconds)

        val fullRequired = DateTimePeriodFormat {
            fullRequired()
        }
        assertEquals(UnitVisibility.Required, fullRequired.years)
        assertEquals(UnitVisibility.Required, fullRequired.months)
        assertEquals(UnitVisibility.Required, fullRequired.days)
        assertEquals(UnitVisibility.Required, fullRequired.hours)
        assertEquals(UnitVisibility.Required, fullRequired.minutes)
        assertEquals(UnitVisibility.Required, fullRequired.seconds)
    }
}
