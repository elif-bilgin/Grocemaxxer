package com.grocemaxxer.shared

/**
 * Builds the message a shopper sends when the walking order did not match the
 * shop they were standing in.
 *
 * Two stores on the same chain are rarely laid out identically, so "the order
 * was wrong" on its own is not a bug report -- it cannot be acted on without
 * knowing which store, which item, and where the item actually was. This
 * assembles exactly those three things into something readable.
 *
 * It produces text and nothing else. The message travels by whatever the
 * shopper chooses to send it with, the same way a shared list does, so the app
 * keeps needing no network access and collecting nothing.
 */
object AisleReportCodec {

    /** One item that was somewhere other than where the app filed it. */
    data class Correction(
        val itemName: String,
        val filedUnder: StoreSection,
        val actuallyIn: StoreSection,
    )

    fun encode(
        store: Store,
        dateLabel: String,
        corrections: List<Correction>,
    ): String {
        // A correction that agrees with the app is not a correction. Dropping
        // them here means the caller can hand over its whole working set
        // without filtering first.
        val wrong = corrections.filter { it.filedUnder != it.actuallyIn }

        val storeLabel = when (store) {
            Store.DEFAULT -> "none selected (generic order)"
            else -> store.displayName
        }

        return buildString {
            appendLine("GroceMaxxer aisle report")
            appendLine("Store: $storeLabel")
            appendLine("Date: $dateLabel")
            appendLine()
            if (wrong.isEmpty()) {
                append("The walking order matched this store.")
                return@buildString
            }
            appendLine(
                if (wrong.size == 1) "1 item was in the wrong place:"
                else "${wrong.size} items were in the wrong place:",
            )
            wrong.forEachIndexed { index, c ->
                append("- ${c.itemName}: app said ${c.filedUnder.displayName}, ")
                append("actually ${c.actuallyIn.displayName}")
                if (index < wrong.lastIndex) appendLine()
            }
        }
    }
}
