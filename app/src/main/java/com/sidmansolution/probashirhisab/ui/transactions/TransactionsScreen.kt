package com.sidmansolution.probashirhisab.ui.transactions

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.ui.components.EmptyState
import com.sidmansolution.probashirhisab.ui.components.SectionTitle
import com.sidmansolution.probashirhisab.ui.components.TxnItem
import com.sidmansolution.probashirhisab.ui.components.border1
import com.sidmansolution.probashirhisab.ui.forms.AppDropdown
import com.sidmansolution.probashirhisab.ui.forms.AppTextField
import com.sidmansolution.probashirhisab.ui.forms.FooterText
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito

@Composable
fun TransactionsScreen(
    palette: AppPalette,
    txns: List<Txn>,
    currency: String,
    onEdit: (Txn) -> Unit,
    onDelete: (Long) -> Unit
) {
    var filter by remember { mutableStateOf("all") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        SectionTitle("সব লেনদেন", palette)

        // Filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(palette, "সব", filter == "all") { filter = "all" }
            FilterPill(palette, "💰 আয়", filter == "income") { filter = "income" }
            FilterPill(palette, "💸 খরচ", filter == "expense") { filter = "expense" }
            FilterPill(palette, "🌍 রেমিট্যান্স", filter == "remittance") { filter = "remittance" }
        }

        val filtered = if (filter == "all") txns else txns.filter { it.type == filter }
        if (filtered.isEmpty()) {
            EmptyState(palette)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filtered.forEach { t ->
                    TxnItem(
                        txn = t, palette = palette, currency = currency,
                        showEdit = true,
                        onEdit = { onEdit(t) },
                        onDelete = { onDelete(t.id) }
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        FooterText(palette)
    }
}

@Composable
private fun FilterPill(palette: AppPalette, label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) palette.primary else palette.surface)
            .border1(palette)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else palette.text2,
            fontFamily = HindSiliguri
        )
    }
}

// ════════════════ EDIT MODAL ════════════════

@Composable
fun EditTxnModal(
    palette: AppPalette,
    txn: Txn,
    onSave: (Txn) -> Unit,
    onDelete: (Txn) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf(txn.amount.toString()) }
    var date by remember { mutableStateOf(txn.date) }
    var label by remember { mutableStateOf(txn.label) }
    var sub by remember { mutableStateOf(txn.sub ?: "") }
    var note by remember { mutableStateOf(txn.note ?: "") }

    val (iconBg, iconTint) = when (txn.type) {
        "income" -> palette.greenBg to palette.greenD
        "expense" -> palette.redBg to palette.redD
        else -> palette.blueBg to palette.primary
    }
    val title = when (txn.type) {
        "income" -> "আয় সম্পাদনা"
        "expense" -> "খরচ সম্পাদনা"
        else -> "রেমিট্যান্স সম্পাদনা"
    }
    val methods = com.sidmansolution.probashirhisab.ui.forms.REMIT_METHODS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surface)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {} // consume clicks so the overlay doesn't close
                )
                .verticalScroll(rememberScrollState())
                .padding(22.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when (txn.type) { "income" -> "↓"; "expense" -> "↑"; else -> "✈" },
                        color = iconTint, fontSize = 18.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.text)
                    Text("তথ্য পরিবর্তন করুন", fontSize = 12.sp, color = palette.text3, fontFamily = HindSiliguri)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.surface2)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ", tint = palette.text2, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("পরিমাণ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppTextField(palette, amount, { amount = it }, "", numeric = true)
                }
                Column(Modifier.weight(1f)) {
                    Text("তারিখ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppTextField(palette, date, { date = it }, "", isDate = true)
                }
            }
            Spacer(Modifier.height(14.dp))

            when (txn.type) {
                "income" -> {
                    Text("আয়ের উৎস", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppTextField(palette, label, { label = it }, "")
                    Spacer(Modifier.height(14.dp))
                }
                "expense" -> {
                    Text("খরচের ধরন", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                    AppDropdown(palette, com.sidmansolution.probashirhisab.ui.forms.EXPENSE_CATEGORIES, label, { label = it }, "")
                    Spacer(Modifier.height(14.dp))
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("প্রাপকের নাম", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                            AppTextField(palette, label, { label = it }, "")
                        }
                        Column(Modifier.weight(1f)) {
                            Text("মাধ্যম", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
                            AppDropdown(palette, methods, sub, { sub = it }, "")
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            Text("নোট (ঐচ্ছিক)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.padding(bottom = 6.dp))
            AppTextField(palette, note, { note = it }, "অতিরিক্ত তথ্য...")
            Spacer(Modifier.height(20.dp))

            // Buttons: cancel (1) + save (2) + delete
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border1(palette)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("বাতিল", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.text2)
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(palette.primaryLight, palette.primaryDark)
                            )
                        )
                        .clickable {
                            val amt = amount.toDoubleOrNull()
                            when {
                                amt == null || amt <= 0 -> {}
                                date.isBlank() -> {}
                                label.isBlank() -> {}
                                else -> onSave(txn.copy(amount = amt, date = date, label = label.trim(), sub = sub.ifBlank { null }, note = note.ifBlank { null }))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("💾 সংরক্ষণ করুন", color = Color.White, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}
