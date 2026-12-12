package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AssetArtworkType
import com.example.data.AssetCategory
import com.example.data.CropSpec
import com.example.data.EvoSubCategory
import com.example.data.ImageEncodingUtils
import com.example.data.RarityTier
import com.example.data.VaultAsset
import com.example.data.VaultCategoryUi
import com.example.data.VaultCloudRepository
import com.example.data.colorToHex
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AdminPinDialog(
    pinError: String?,
    onSubmitPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .cyberGlassCard(borderColor = ElectricPurple, cornerRadius = 22.dp, borderWidth = 1.6.dp)
                .padding(20.dp)
                .testTag("admin_pin_dialog"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ElectricPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SECRET ADMIN ACCESS",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close PIN dialog",
                        tint = TextSecondary
                    )
                }
            }

            Text(
                text = "Enter the Admin PIN to open the dynamic catalog & cloud control panel.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            OutlinedTextField(
                value = pinInput,
                onValueChange = { raw ->
                    pinInput = raw.filter { it.isDigit() }.take(8)
                },
                label = { Text("Admin PIN") },
                placeholder = { Text("Enter 4-digit PIN") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = pinError != null,
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_pin_input")
            )

            if (pinError != null) {
                Text(
                    text = pinError,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCrimson,
                    modifier = Modifier.testTag("admin_pin_error")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("CANCEL", color = TextSecondary)
                }
                Button(
                    onClick = { onSubmitPin(pinInput) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricPurple,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_pin_submit")
                ) {
                    Text("UNLOCK", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private enum class AdminTab {
    CATEGORIES,
    ITEMS
}

private val NEON_COLOR_PRESETS = listOf(
    "#00F3FF" to Color(0xFF00F3FF),
    "#BC13FE" to Color(0xFFBC13FE),
    "#FFD700" to Color(0xFFFFD700),
    "#FF003C" to Color(0xFFFF003C),
    "#39FF14" to Color(0xFF39FF14),
    "#FF5500" to Color(0xFFFF5500)
)

@Composable
fun AdminDashboardDialog(
    isAdmin: Boolean,
    hasCloudCatalog: Boolean,
    isBusy: Boolean,
    statusMessage: String?,
    categories: List<VaultCategoryUi>,
    items: List<VaultAsset>,
    onSeedDefaultCatalog: () -> Unit,
    onSaveCategory: (
        existingId: String?,
        name: String,
        shortTag: String,
        logoBase64: String?,
        sortOrder: Int
    ) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveItem: (
        existingId: String?,
        categoryId: String,
        name: String,
        subtitle: String,
        pointCost: Int,
        rarity: RarityTier,
        evoSubCategory: EvoSubCategory?,
        imageBase64: String?,
        primaryColorHex: String,
        secondaryColorHex: String
    ) -> Unit,
    onDeleteItem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AdminTab.CATEGORIES) }
    var editingCategory by remember { mutableStateOf<VaultCategoryUi?>(null) }
    var isAddingCategory by remember { mutableStateOf(false) }

    var editingItem by remember { mutableStateOf<VaultAsset?>(null) }
    var isAddingItem by remember { mutableStateOf(false) }
    var filterCategoryId by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .padding(horizontal = 14.dp, vertical = 16.dp)
                .cyberGlassCard(borderColor = NeonCyan, cornerRadius = 22.dp, borderWidth = 1.6.dp)
                .padding(16.dp)
                .testTag("admin_dashboard_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ADMIN CONTROL PANEL",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (hasCloudCatalog) "Cloud Real-Time Sync Active" else "Local Fallback Mode (Seed Cloud to Edit)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasCloudCatalog) CyberGreen else LegendaryGold
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("admin_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Admin Dashboard",
                        tint = TextPrimary
                    )
                }
            }

            // Admin Verification Status Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isAdmin) CyberGreen.copy(alpha = 0.10f) else CyberCrimson.copy(alpha = 0.14f))
                    .border(
                        1.dp,
                        if (isAdmin) CyberGreen.copy(alpha = 0.45f) else CyberCrimson.copy(alpha = 0.55f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isAdmin) Icons.Filled.VerifiedUser else Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = if (isAdmin) CyberGreen else CyberCrimson,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isAdmin) {
                        "Verified Admin Role • All edits sync live to every user."
                    } else {
                        "Read-only preview: Sign in as ${VaultCloudRepository.BOOTSTRAPPED_ADMIN_EMAIL} for Firestore write access."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    modifier = Modifier.testTag("admin_status_message")
                )
            }

            // Seed Default Catalog CTA (when cloud isn't seeded or anytime admin wants defaults)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onSeedDefaultCatalog,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_seed_catalog_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint = LegendaryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasCloudCatalog) "RE-SYNC DEFAULT 38 ITEMS TO CLOUD" else "INITIALIZE CLOUD CATALOG (38 ITEMS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = LegendaryGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Tab Switcher: Categories | Items
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.25f), ElectricPurple.copy(alpha = 0.25f)))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xFF141828), Color(0xFF10131F)))
                                }
                            )
                            .border(
                                width = if (selected) 1.4.dp else 1.dp,
                                color = if (selected) NeonCyan else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                activeTab = tab
                                editingCategory = null
                                isAddingCategory = false
                                editingItem = null
                                isAddingItem = false
                            }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("admin_tab_${tab.name}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (tab == AdminTab.CATEGORIES) Icons.Filled.Category else Icons.Filled.Inventory2,
                            contentDescription = null,
                            tint = if (selected) NeonCyan else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (tab == AdminTab.CATEGORIES) "CATEGORIES (${categories.size})" else "ITEMS (${items.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tab Content
            when (activeTab) {
                AdminTab.CATEGORIES -> {
                    if (isAddingCategory || editingCategory != null) {
                        CategoryFormEditor(
                            existing = editingCategory,
                            defaultSortOrder = categories.size,
                            isBusy = isBusy,
                            onSave = { name, tag, logoBase64, sortOrder ->
                                onSaveCategory(editingCategory?.id, name, tag, logoBase64, sortOrder)
                                editingCategory = null
                                isAddingCategory = false
                            },
                            onCancel = {
                                editingCategory = null
                                isAddingCategory = false
                            }
                        )
                    } else {
                        Button(
                            onClick = { isAddingCategory = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = CyberObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_add_category_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ADD NEW CATEGORY", fontWeight = FontWeight.Bold)
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories, key = { it.id }) { cat ->
                                val thumb = remember(cat.logoBase64) {
                                    ImageEncodingUtils.decodeBase64ToImageBitmap(cat.logoBase64)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ElectricPurple.copy(alpha = 0.2f))
                                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (thumb != null) {
                                            Image(
                                                bitmap = thumb,
                                                contentDescription = cat.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Category,
                                                contentDescription = cat.name,
                                                tint = NeonCyan,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Tag: ${cat.shortTag} • Order: ${cat.sortOrder}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingCategory = cat },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("admin_edit_category_${cat.id}")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${cat.name}", tint = NeonCyan)
                                    }
                                    IconButton(
                                        onClick = { onDeleteCategory(cat.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("admin_delete_category_${cat.id}")
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete ${cat.name}", tint = CyberCrimson)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.ITEMS -> {
                    if (isAddingItem || editingItem != null) {
                        ItemFormEditor(
                            existing = editingItem,
                            categories = categories,
                            isBusy = isBusy,
                            onSave = { catId, name, subtitle, vpCost, rarity, evoSub, imgBase64, pHex, sHex ->
                                onSaveItem(
                                    editingItem?.id,
                                    catId,
                                    name,
                                    subtitle,
                                    vpCost,
                                    rarity,
                                    evoSub,
                                    imgBase64,
                                    pHex,
                                    sHex
                                )
                                editingItem = null
                                isAddingItem = false
                            },
                            onCancel = {
                                editingItem = null
                                isAddingItem = false
                            }
                        )
                    } else {
                        Button(
                            onClick = { isAddingItem = true },
                            enabled = categories.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricPurple,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_add_item_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ADD NEW ITEM TO CATEGORY", fontWeight = FontWeight.Bold)
                        }

                        // Filter by Category Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChipPill(
                                label = "All (${items.size})",
                                selected = filterCategoryId == null,
                                onClick = { filterCategoryId = null }
                            )
                            categories.forEach { cat ->
                                FilterChipPill(
                                    label = cat.shortTag,
                                    selected = filterCategoryId == cat.id,
                                    onClick = { filterCategoryId = cat.id }
                                )
                            }
                        }

                        val visibleItems = if (filterCategoryId == null) {
                            items
                        } else {
                            items.filter { it.categoryId == filterCategoryId }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visibleItems, key = { it.id }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .border(1.dp, item.primaryThemeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ItemArtworkBox(
                                        artwork = item.artwork,
                                        primaryColor = item.primaryThemeColor,
                                        secondaryColor = item.secondaryThemeColor,
                                        imageBase64 = item.imageBase64,
                                        contentDesc = item.name,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.pointCost} VP • ${item.rarity.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LegendaryGold
                                        )
                                    }
                                    IconButton(
                                        onClick = { editingItem = item },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("admin_edit_item_${item.id}")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${item.name}", tint = NeonCyan)
                                    }
                                    IconButton(
                                        onClick = { onDeleteItem(item.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("admin_delete_item_${item.id}")
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete ${item.name}", tint = CyberCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFormEditor(
    existing: VaultCategoryUi?,
    defaultSortOrder: Int,
    isBusy: Boolean,
    onSave: (name: String, shortTag: String, logoBase64: String?, sortOrder: Int) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var shortTag by remember(existing) { mutableStateOf(existing?.shortTag ?: "") }
    var sortOrderText by remember(existing) { mutableStateOf((existing?.sortOrder ?: defaultSortOrder).toString()) }
    var logoBase64 by remember(existing) { mutableStateOf(existing?.logoBase64) }
    var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val loaded = ImageEncodingUtils.loadUriBitmapForCrop(context, uri)
                if (loaded != null) {
                    pendingCropBitmap = loaded
                    validationError = null
                } else {
                    validationError = "Could not read selected image."
                }
            }
        }
    }

    val previewBitmap = remember(logoBase64) {
        ImageEncodingUtils.decodeBase64ToImageBitmap(logoBase64)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (existing == null) "CREATE NEW CATEGORY" else "EDIT CATEGORY",
            style = MaterialTheme.typography.labelLarge,
            color = NeonCyan
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(40); validationError = null },
            label = { Text("Category Name (e.g. Dress Up, Emotes)") },
            singleLine = true,
            colors = adminTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_category_name_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = shortTag,
                onValueChange = { shortTag = it.uppercase().take(20) },
                label = { Text("Tab Label") },
                singleLine = true,
                colors = adminTextFieldColors(),
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = sortOrderText,
                onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text("Order") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = adminTextFieldColors(),
                modifier = Modifier.weight(0.6f)
            )
        }

        // Gallery Photo Picker + Crop Row (1:1 Menu Logo Standard)
        Text(
            text = "Menu Logo (${CropSpec.CATEGORY_MENU_LOGO.specBadge})",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF101524))
                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "Selected logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = TextSecondary)
                }
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_category_pick_logo")
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (logoBase64 == null) "UPLOAD & CROP LOGO" else "CHANGE & CROP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (logoBase64 != null) {
                IconButton(
                    onClick = { logoBase64 = null },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove logo", tint = CyberCrimson)
                }
            }
        }

        if (validationError != null) {
            Text(text = validationError ?: "", style = MaterialTheme.typography.labelSmall, color = CyberCrimson)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("CANCEL", color = TextSecondary)
            }
            Button(
                onClick = {
                    if (name.isBlank()) {
                        validationError = "Category name is required."
                        return@Button
                    }
                    onSave(
                        name.trim(),
                        shortTag.trim().ifBlank { name.trim().uppercase().take(16) },
                        logoBase64,
                        sortOrderText.toIntOrNull() ?: defaultSortOrder
                    )
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberObsidian),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_category_save_button")
            ) {
                Text("SAVE", fontWeight = FontWeight.Bold)
            }
        }
    }

    val cropSource = pendingCropBitmap
    if (cropSource != null) {
        ImageCropDialog(
            sourceBitmap = cropSource,
            cropSpec = CropSpec.CATEGORY_MENU_LOGO,
            onCropped = { croppedBase64 ->
                logoBase64 = croppedBase64
                pendingCropBitmap = null
            },
            onCancel = {
                pendingCropBitmap = null
            }
        )
    }
}

@Composable
private fun ItemFormEditor(
    existing: VaultAsset?,
    categories: List<VaultCategoryUi>,
    isBusy: Boolean,
    onSave: (
        categoryId: String,
        name: String,
        subtitle: String,
        pointCost: Int,
        rarity: RarityTier,
        evoSubCategory: EvoSubCategory?,
        imageBase64: String?,
        primaryColorHex: String,
        secondaryColorHex: String
    ) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategoryId by remember(existing, categories) {
        mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id.orEmpty())
    }
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var subtitle by remember(existing) { mutableStateOf(existing?.subtitle ?: "") }
    var costText by remember(existing) { mutableStateOf((existing?.pointCost ?: 500).toString()) }
    var selectedRarity by remember(existing) { mutableStateOf(existing?.rarity ?: RarityTier.MYTHIC) }
    var selectedEvoSub by remember(existing) { mutableStateOf(existing?.evoSubCategory) }
    var selectedColorHex by remember(existing) {
        mutableStateOf(existing?.let { colorToHex(it.primaryThemeColor) } ?: "#00F3FF")
    }
    var secondaryColorHex by remember(existing) {
        mutableStateOf(existing?.let { colorToHex(it.secondaryThemeColor) } ?: "#BC13FE")
    }
    var imageBase64 by remember(existing) { mutableStateOf(existing?.imageBase64) }
    var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val loaded = ImageEncodingUtils.loadUriBitmapForCrop(context, uri)
                if (loaded != null) {
                    pendingCropBitmap = loaded
                    validationError = null
                } else {
                    validationError = "Could not process selected image."
                }
            }
        }
    }

    val previewBitmap = remember(imageBase64) {
        ImageEncodingUtils.decodeBase64ToImageBitmap(imageBase64)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 430.dp)
            .verticalScroll(rememberScrollState())
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, ElectricPurple.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (existing == null) "CREATE NEW ITEM" else "EDIT ITEM",
            style = MaterialTheme.typography.labelLarge,
            color = ElectricPurple
        )

        Text("Select Category", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChipPill(
                    label = cat.name,
                    selected = selectedCategoryId == cat.id,
                    onClick = { selectedCategoryId = cat.id }
                )
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(60); validationError = null },
            label = { Text("Item Name (e.g. M1014 Green Flame)") },
            singleLine = true,
            colors = adminTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_item_name_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it.take(60) },
                label = { Text("Subtitle (e.g. AR • Max Lv.7)") },
                singleLine = true,
                colors = adminTextFieldColors(),
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = costText,
                onValueChange = { costText = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("Cost (VP)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .weight(0.7f)
                    .testTag("admin_item_cost_input")
            )
        }

        Text("Rarity Tier", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RarityTier.entries.forEach { tier ->
                FilterChipPill(
                    label = tier.label,
                    selected = selectedRarity == tier,
                    onClick = { selectedRarity = tier }
                )
            }
        }

        if (selectedCategoryId == AssetCategory.EVO_GUNS.name) {
            Text("Evo Gun Sub-Category", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EvoSubCategory.entries.filter { it != EvoSubCategory.ALL }.forEach { sub ->
                    FilterChipPill(
                        label = sub.label,
                        selected = selectedEvoSub == sub,
                        onClick = { selectedEvoSub = sub }
                    )
                }
            }
        }

        Text("Card Glow Color", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NEON_COLOR_PRESETS.forEach { (hex, color) ->
                val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { selectedColorHex = hex },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Gallery Image Upload + Crop Row (16:10 Standard Item Frame)
        Text(
            text = "Item Card Image (${CropSpec.CATALOG_ITEM_ART.specBadge})",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF101524))
                    .border(1.dp, ElectricPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "Item artwork preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = TextSecondary)
                }
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_item_pick_image")
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (imageBase64 == null) "UPLOAD & CROP" else "CHANGE & CROP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (imageBase64 != null) {
                IconButton(
                    onClick = { imageBase64 = null },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove image", tint = CyberCrimson)
                }
            }
        }

        if (validationError != null) {
            Text(text = validationError ?: "", style = MaterialTheme.typography.labelSmall, color = CyberCrimson)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("CANCEL", color = TextSecondary)
            }
            Button(
                onClick = {
                    if (name.isBlank()) {
                        validationError = "Item name is required."
                        return@Button
                    }
                    if (selectedCategoryId.isBlank()) {
                        validationError = "Please select a category."
                        return@Button
                    }
                    onSave(
                        selectedCategoryId,
                        name.trim(),
                        subtitle.trim().ifBlank { selectedRarity.label },
                        (costText.toIntOrNull() ?: 500).coerceIn(0, 100000),
                        selectedRarity,
                        selectedEvoSub,
                        imageBase64,
                        selectedColorHex,
                        secondaryColorHex
                    )
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple, contentColor = TextPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("admin_item_save_button")
            ) {
                Text("SAVE ITEM", fontWeight = FontWeight.Bold)
            }
        }
    }

    val cropSource = pendingCropBitmap
    if (cropSource != null) {
        ImageCropDialog(
            sourceBitmap = cropSource,
            cropSpec = CropSpec.CATALOG_ITEM_ART,
            onCropped = { croppedBase64 ->
                imageBase64 = croppedBase64
                pendingCropBitmap = null
            },
            onCancel = {
                pendingCropBitmap = null
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) NeonCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f))
            .border(
                width = if (selected) 1.3.dp else 1.dp,
                color = if (selected) NeonCyan else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NeonCyan else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun adminTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = TextMuted.copy(alpha = 0.5f),
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextSecondary,
    cursorColor = NeonCyan
)
