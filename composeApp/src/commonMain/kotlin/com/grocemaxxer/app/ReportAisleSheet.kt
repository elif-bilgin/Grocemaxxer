package com.grocemaxxer.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grocemaxxer.shared.AisleReportCodec
import com.grocemaxxer.shared.GroceryItem
import com.grocemaxxer.shared.Store
import com.grocemaxxer.shared.StoreSection

/**
 * Collects "this was in a different aisle" into something that can be acted on.
 *
 * A shopper reporting that the order was wrong is not yet a bug report: branches
 * of one chain differ, so the useful facts are which store, which item, and
 * where the item actually was. Two pickers and an Add button gather exactly
 * those, for as many items as the trip turned up.
 *
 * The finished report goes out through the same share mechanism as a shared
 * list -- the shopper's own messaging app, chosen by them, at the moment they
 * send it. The app gains no network access and stores nothing about the report.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReportAisleSheet(
    items: List<GroceryItem>,
    store: Store,
    dateLabel: String,
    onDismiss: () -> Unit,
) {
    var corrections by remember { mutableStateOf(emptyList<AisleReportCodec.Correction>()) }
    var pickedItem by remember { mutableStateOf<GroceryItem?>(null) }
    var pickedSection by remember { mutableStateOf<StoreSection?>(null) }
    var itemMenuOpen by remember { mutableStateOf(false) }
    var sectionMenuOpen by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
        ) {
            Text(
                text = "Report a wrong aisle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Two branches of the same chain are rarely laid out alike, so it " +
                    "helps to know which item was where. The report opens in your " +
                    "messaging app for you to send -- the app sends nothing itself.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))

            if (items.isEmpty()) {
                Text(
                    text = "There is nothing on your list to report yet.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                return@Column
            }

            ExposedDropdownMenuBox(
                expanded = itemMenuOpen,
                onExpandedChange = { itemMenuOpen = it },
            ) {
                OutlinedTextField(
                    value = pickedItem?.name ?: "Which item?",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = itemMenuOpen)
                    },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = themedTextFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = itemMenuOpen,
                    onDismissRequest = { itemMenuOpen = false },
                ) {
                    items.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text("${sectionStyle(item.section).emoji} ${item.name}")
                            },
                            onClick = {
                                pickedItem = item
                                itemMenuOpen = false
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            ExposedDropdownMenuBox(
                expanded = sectionMenuOpen,
                onExpandedChange = { sectionMenuOpen = it },
            ) {
                OutlinedTextField(
                    value = pickedSection?.let { "${sectionStyle(it).emoji} ${it.displayName}" }
                        ?: "Where was it actually?",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionMenuOpen)
                    },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = themedTextFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = sectionMenuOpen,
                    onDismissRequest = { sectionMenuOpen = false },
                ) {
                    StoreSection.entries.forEach { section ->
                        DropdownMenuItem(
                            text = {
                                Text("${sectionStyle(section).emoji} ${section.displayName}")
                            },
                            onClick = {
                                pickedSection = section
                                sectionMenuOpen = false
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val item = pickedItem
                    val section = pickedSection
                    if (item != null && section != null) {
                        corrections = corrections +
                            AisleReportCodec.Correction(item.name, item.section, section)
                        pickedItem = null
                        pickedSection = null
                    }
                },
                enabled = pickedItem != null &&
                    pickedSection != null &&
                    pickedSection != pickedItem?.section,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp),
            ) {
                Text("Add to report", fontWeight = FontWeight.Bold)
            }

            if (corrections.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = if (corrections.size == 1) "1 item in this report"
                    else "${corrections.size} items in this report",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(6.dp))
                corrections.forEach { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${c.itemName}: ${c.filedUnder.displayName} " +
                                "-> ${c.actuallyIn.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { corrections = corrections - c }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove ${c.itemName}")
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    shareListText(AisleReportCodec.encode(store, dateLabel, corrections))
                    onDismiss()
                },
                enabled = corrections.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
            ) {
                Text("Send report", fontWeight = FontWeight.Bold)
            }
        }
    }
}
