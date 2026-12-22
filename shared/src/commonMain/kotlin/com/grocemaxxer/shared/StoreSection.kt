package com.grocemaxxer.shared

/**
 * A section (aisle/department) of a typical supermarket, ordered by [order]
 * to match a low-backtracking walking path through the store: floral and
 * produce near the entrance, bakery, perimeter departments (deli, meat,
 * dairy), then the center aisles, then personal care / pharmacy / household,
 * and frozen last.
 *
 * Frozen goes at the end for the same reason every named store in [Store]
 * puts it there: anything picked up before the dry aisles spends the rest of
 * the trip thawing in the trolley. This order is also what [Store.DEFAULT]
 * walks, so the generic store follows the same rule as the named ones rather
 * than its own.
 */
enum class StoreSection(val displayName: String, val order: Int) {
    FLORAL("Flowers & Plants", 0),
    PRODUCE("Produce", 1),
    BAKERY("Bakery", 2),
    DELI("Deli", 3),
    MEAT_SEAFOOD("Meat & Seafood", 4),
    DAIRY_EGGS("Dairy & Eggs", 5),
    PANTRY_CANNED("Pantry & Canned Goods", 6),
    BREAKFAST_CEREAL("Breakfast & Cereal", 7),
    BAKING("Baking Supplies", 8),
    SNACKS("Snacks & Candy", 9),
    BEVERAGES("Beverages", 10),
    CONDIMENTS_SAUCES("Condiments & Sauces", 11),
    INTERNATIONAL("International Foods", 12),
    PERSONAL_CARE("Personal Care & Beauty", 13),
    PHARMACY("Pharmacy & Wellness", 14),
    HOUSEHOLD("Household & Cleaning", 15),
    PET("Pet Supplies", 16),
    FROZEN("Frozen", 17),
    OTHER("Other", 18),
}
