package com.grocemaxxer.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AisleReportCodecTest {

    private fun correction(name: String, filed: StoreSection, actual: StoreSection) =
        AisleReportCodec.Correction(name, filed, actual)

    @Test
    fun namesTheStoreTheItemAndWhereItActuallyWas() {
        val text = AisleReportCodec.encode(
            store = Store.COSTCO,
            dateLabel = "26 Dec 2026",
            corrections = listOf(
                correction("Tortillas", StoreSection.INTERNATIONAL, StoreSection.BAKERY),
            ),
        )

        assertTrue("Store: Costco" in text, text)
        assertTrue("Date: 26 Dec 2026" in text, text)
        assertTrue("1 item was in the wrong place:" in text, text)
        assertTrue(
            "- Tortillas: app said International Foods, actually Bakery" in text,
            text,
        )
    }

    @Test
    fun countsSeveralItems() {
        val text = AisleReportCodec.encode(
            store = Store.SAFEWAY,
            dateLabel = "1 Jan 2027",
            corrections = listOf(
                correction("Tortillas", StoreSection.INTERNATIONAL, StoreSection.BAKERY),
                correction("Greek yogurt", StoreSection.DAIRY_EGGS, StoreSection.DELI),
            ),
        )

        assertTrue("2 items were in the wrong place:" in text, text)
        assertTrue("Greek yogurt" in text, text)
    }

    /** The caller hands over every item, so agreement has to be filtered out here. */
    @Test
    fun dropsItemsThatWereWhereTheAppSaid() {
        val text = AisleReportCodec.encode(
            store = Store.TARGET,
            dateLabel = "1 Jan 2027",
            corrections = listOf(
                correction("Milk", StoreSection.DAIRY_EGGS, StoreSection.DAIRY_EGGS),
                correction("Tortillas", StoreSection.INTERNATIONAL, StoreSection.BAKERY),
            ),
        )

        assertTrue("1 item was in the wrong place:" in text, text)
        assertFalse("Milk" in text, text)
    }

    @Test
    fun saysSoWhenNothingWasWrong() {
        val text = AisleReportCodec.encode(
            store = Store.WHOLE_FOODS,
            dateLabel = "1 Jan 2027",
            corrections = listOf(
                correction("Milk", StoreSection.DAIRY_EGGS, StoreSection.DAIRY_EGGS),
            ),
        )

        assertTrue(text.trimEnd().endsWith("The walking order matched this store."), text)
    }

    /** "No Store Selected" would read as a store name in a report. */
    @Test
    fun spellsOutThatNoStoreWasChosen() {
        val text = AisleReportCodec.encode(
            store = Store.DEFAULT,
            dateLabel = "1 Jan 2027",
            corrections = listOf(
                correction("Tortillas", StoreSection.INTERNATIONAL, StoreSection.BAKERY),
            ),
        )

        assertEquals("Store: none selected (generic order)", text.lines()[1])
    }
}
