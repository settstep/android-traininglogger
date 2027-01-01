package com.settekorn.traininglogger.ui

import com.settekorn.traininglogger.ui.screens.formatDateTime
import com.settekorn.traininglogger.ui.screens.formatWeight
import com.settekorn.traininglogger.ui.screens.parseRepetitions
import com.settekorn.traininglogger.ui.screens.parseWeight
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrainingFormatTest {

    @Test
    fun parseWeight_acceptsCommaAndPoint() {
        assertEquals(62.5, parseWeight("62,5")!!, 0.0)
        assertEquals(62.5, parseWeight(" 62.5 ")!!, 0.0)
        assertNull(parseWeight(""))
        assertNull(parseWeight("-5"))
        assertNull(parseWeight("1e3"))
    }

    @Test
    fun parseRepetitions_rejectsInvalidValues() {
        assertEquals(12, parseRepetitions("12"))
        assertNull(parseRepetitions("0"))
        assertNull(parseRepetitions("8,5"))
    }

    @Test
    fun format_usesGermanNotation() {
        assertEquals("62,5", formatWeight(62.5))
        assertEquals("1000", formatWeight(1000.0))
        assertEquals(
            "01.01.1970, 01:00 Uhr",
            formatDateTime(0, ZoneId.of("Europe/Berlin"))
        )
    }
}
