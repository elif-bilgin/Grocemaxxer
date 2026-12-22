package com.grocemaxxer.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StoreOrderTest {

    private fun item(name: String, checked: Boolean = false): GroceryItem =
        GroceryItem(id = name, name = name, section = ItemCategorizer.categorize(name), isChecked = checked)

    @Test
    fun safewayPutsPantryFirstAndBakeryDeliLast() {
        val items = listOf(item("bread"), item("apples"), item("pasta"), item("milk"), item("frozen pizza"))
        val sections = GroceryListOrganizer.organize(items, Store.SAFEWAY).map { it.section }

        assertEquals(StoreSection.PANTRY_CANNED, sections.first())
        assertEquals(StoreSection.BAKERY, sections.last())
        assertTrue(sections.indexOf(StoreSection.PRODUCE) < sections.indexOf(StoreSection.DAIRY_EGGS))
        assertTrue(sections.indexOf(StoreSection.DAIRY_EGGS) < sections.indexOf(StoreSection.FROZEN))
    }

    @Test
    fun traderJoesStartsWithProduce() {
        val items = listOf(item("pasta"), item("apples"), item("ice cream"))
        val sections = GroceryListOrganizer.organize(items, Store.TRADER_JOES).map { it.section }

        assertEquals(StoreSection.PRODUCE, sections.first())
        assertEquals(StoreSection.FROZEN, sections.last())
    }

    @Test
    fun costcoDoesDryGoodsFirstThenTheFreshWallThenFrozen() {
        val items = listOf(
            item("pasta"), item("apples"), item("chicken breast"),
            item("milk"), item("frozen pizza"), item("sourdough bread"),
        )
        val sections = GroceryListOrganizer.organize(items, Store.COSTCO).map { it.section }

        // Pallet aisles of dry goods are at the front of the warehouse.
        assertEquals(StoreSection.PANTRY_CANNED, sections.first())
        // Frozen bunkers are the last stop before the checkout runway.
        assertEquals(StoreSection.FROZEN, sections.last())
        // The fresh wall, loaded so nothing gets crushed: proteins, then
        // dairy, then produce on top, then the bakery.
        assertTrue(sections.indexOf(StoreSection.MEAT_SEAFOOD) < sections.indexOf(StoreSection.DAIRY_EGGS))
        assertTrue(sections.indexOf(StoreSection.DAIRY_EGGS) < sections.indexOf(StoreSection.PRODUCE))
        assertTrue(sections.indexOf(StoreSection.PRODUCE) < sections.indexOf(StoreSection.BAKERY))
    }

    @Test
    fun defaultOrderMatchesSectionWalkOrder() {
        val items = listOf(item("milk"), item("apples"), item("bread"), item("tulips"))
        val sections = GroceryListOrganizer.organize(items, Store.DEFAULT).map { it.section }

        assertEquals(
            listOf(StoreSection.FLORAL, StoreSection.PRODUCE, StoreSection.BAKERY, StoreSection.DAIRY_EGGS),
            sections,
        )
    }

    /**
     * A tester asked whether the generic fallback is a real walk or a plausible
     * looking one. Frozen was the giveaway: it used to sit seventh of nineteen,
     * so a generic-store shopper carried ice cream past eleven more departments.
     */
    @Test
    fun everyStoreIncludingGenericCollectsFrozenAfterTheDryAisles() {
        for (store in Store.entries) {
            val walk = StoreSection.entries.sortedBy { sectionRank(store, it) }
            assertTrue(
                walk.indexOf(StoreSection.FROZEN) > walk.indexOf(StoreSection.PANTRY_CANNED),
                "$store sends frozen food round the dry aisles",
            )
        }
    }

    @Test
    fun genericWalkEndsOnFrozen() {
        val items = listOf(item("apples"), item("ice cream"), item("pasta"), item("milk"))
        val sections = GroceryListOrganizer.organize(items, Store.DEFAULT).map { it.section }

        assertEquals(StoreSection.FROZEN, sections.last())
    }

    /**
     * Remembering the milk halfway round must not rewrite the rest of the trip:
     * the departments still to come have to stay in the order the shopper was
     * already walking, with the new one slotted into its own place.
     */
    @Test
    fun addingAnItemMidShopDoesNotReorderTheRemainingWalk() {
        val before = listOf(item("apples"), item("pasta"), item("chicken breast"), item("ice cream"))
        val sectionsBefore = GroceryListOrganizer.organize(before, Store.SAFEWAY).map { it.section }

        val sectionsAfter = GroceryListOrganizer
            .organize(before + item("milk"), Store.SAFEWAY)
            .map { it.section }

        assertEquals(
            sectionsBefore,
            sectionsAfter.filter { it in sectionsBefore },
            "departments already on the walk must keep their order",
        )
        assertTrue(StoreSection.DAIRY_EGGS in sectionsAfter, "the new item's department must appear")
    }

    /** Checking things off reorders within a department, never the departments. */
    @Test
    fun checkingItemsOffDoesNotReorderDepartments() {
        val items = listOf(item("apples"), item("pasta"), item("milk"), item("ice cream"))
        val before = GroceryListOrganizer.organize(items, Store.TARGET).map { it.section }

        val halfDone = items.map { it.copy(isChecked = it.name in setOf("pasta", "apples")) }
        val after = GroceryListOrganizer.organize(halfDone, Store.TARGET).map { it.section }

        assertEquals(before, after)
    }

    @Test
    fun everyStoreRanksEverySectionUniquely() {
        for (store in Store.entries) {
            val ranks = StoreSection.entries.map { sectionRank(store, it) }
            assertEquals(ranks.size, ranks.toSet().size, "duplicate ranks for $store")
        }
    }

    @Test
    fun checkedItemsSinkToBottomOfTheirSection() {
        val items = listOf(
            item("banana", checked = true),
            item("apple", checked = false),
            item("cherry", checked = false),
        )
        val group = GroceryListOrganizer.organize(items).single()

        assertEquals(listOf("apple", "cherry", "banana"), group.items.map { it.name })
    }
}
