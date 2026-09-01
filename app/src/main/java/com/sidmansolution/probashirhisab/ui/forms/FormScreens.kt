package com.sidmansolution.probashirhisab.ui.forms

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.ui.components.GradientButton
import com.sidmansolution.probashirhisab.ui.theme.AppPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import com.sidmansolution.probashirhisab.util.BanglaDigits
import com.sidmansolution.probashirhisab.util.DateUtil

/** The white form card with icon header, like the demo's .form-card. */
@Composable
fun FormCard(palette: AppPalette, icon: ImageVector, iconBg: Color, iconTint: Color, title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.text)
                Text(subtitle, fontSize = 12.sp, color = palette.text3, fontFamily = HindSiliguri)
            }
        }
        Spacer(Modifier.height(22.dp))
        content()
    }
}

@Composable
fun FieldLabel(text: String, color: Color, icon: ImageVector? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = color, fontFamily = HindSiliguri)
    }
}

@Composable
fun AppTextField(
    palette: AppPalette,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    numeric: Boolean = false,
    isDate: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = palette.text3, fontFamily = HindSiliguri, fontSize = 15.sp) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        textStyle = androidx.compose.ui.text.TextStyle(
            color = palette.text, fontSize = 15.sp, fontFamily = HindSiliguri
        ),
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Decimal)
        else if (isDate) KeyboardOptions(keyboardType = KeyboardType.Number)
        else KeyboardOptions.Default,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface2,
            cursorColor = palette.primary
        )
    )
}

/** Dropdown styled like the demo's select. */
@Composable
fun AppDropdown(
    palette: AppPalette,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    placeholder: String
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(placeholder, color = palette.text3, fontFamily = HindSiliguri, fontSize = 15.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = palette.text, fontSize = 15.sp, fontFamily = HindSiliguri
            ),
            trailingIcon = {
                Text("▾", color = palette.text3, fontSize = 14.sp)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface2
            )
        )
        // Transparent click-catcher: a readOnly text field swallows taps,
        // so .clickable on the field's own modifier never fires.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { open = true }
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontFamily = HindSiliguri, fontSize = 14.sp) },
                    onClick = { onSelect(opt); open = false }
                )
            }
        }
    }
}

@Composable
fun FooterText(palette: AppPalette) {
    val year = BanglaDigits.to(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR))
    Text(
        "© $year প্রবাসীর হিসাব | Developed by: SidMan Solution",
        fontSize = 11.sp,
        color = palette.text3,
        fontFamily = Nunito,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}

// ════════════════ INCOME ════════════════

@Composable
fun IncomeScreen(
    palette: AppPalette,
    currency: String,
    onSave: (amount: Double, source: String, date: String, note: String) -> Unit,
    onToast: (String, com.sidmansolution.probashirhisab.ui.components.ToastType) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtil.todayIso()) }
    var source by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        FormCard(
            palette = palette,
            icon = Icons.Filled.ArrowDownward,
            iconBg = palette.greenBg, iconTint = palette.greenD,
            title = "নতুন আয় যোগ করুন", subtitle = "আপনার আয়ের তথ্য লিখুন"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("পরিমাণ", palette.greenD, Icons.Filled.AttachMoney)
                    AppTextField(palette, amount, { amount = it }, "০.০০", numeric = true)
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("তারিখ", palette.greenD, Icons.Filled.DateRange)
                    AppTextField(palette, date, { date = it }, "", isDate = true)
                }
            }
            Spacer(Modifier.height(16.dp))
            FieldLabel("আয়ের উৎস", palette.greenD, Icons.Filled.Label)
            AppTextField(palette, source, { source = it }, "যেমন: বেতন, ওভারটাইম, বোনাস...")
            Spacer(Modifier.height(16.dp))
            FieldLabel("নোট (ঐচ্ছিক)", palette.greenD, Icons.Filled.Edit)
            AppTextField(palette, note, { note = it }, "অতিরিক্ত তথ্য...")
            Spacer(Modifier.height(22.dp))
            GradientButton(
                "✓ আয় সংরক্ষণ করুন",
                listOf(palette.green, palette.greenD)
            ) {
                val amt = amount.toDoubleOrNull()
                when {
                    amt == null || amt <= 0 -> onToast("পরিমাণ সঠিকভাবে লিখুন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    source.isBlank() -> onToast("আয়ের উৎস লিখুন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    date.isBlank() -> onToast("তারিখ বেছে নিন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    else -> onSave(amt, source.trim(), date, note.trim())
                }
            }
        }
        FooterText(palette)
    }
}

// ════════════════ EXPENSE ════════════════

val EXPENSE_CATEGORIES = listOf(
    "🍽️ খাবার", "🏠 ভাড়া", "🚗 যানবাহন", "💊 চিকিৎসা",
    "💡 ইউটিলিটি", "📱 মোবাইল", "👕 পোশাক", "📦 অন্যান্য"
)

@Composable
fun ExpenseScreen(
    palette: AppPalette,
    currency: String,
    onSave: (amount: Double, category: String, date: String, note: String) -> Unit,
    onToast: (String, com.sidmansolution.probashirhisab.ui.components.ToastType) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtil.todayIso()) }
    var cat by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        FormCard(
            palette = palette,
            icon = Icons.Filled.ArrowUpward,
            iconBg = palette.redBg, iconTint = palette.redD,
            title = "নতুন খরচ যোগ করুন", subtitle = "আপনার খরচের তথ্য লিখুন"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("পরিমাণ", palette.redD, Icons.Filled.AttachMoney)
                    AppTextField(palette, amount, { amount = it }, "০.০০", numeric = true)
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("তারিখ", palette.redD, Icons.Filled.DateRange)
                    AppTextField(palette, date, { date = it }, "", isDate = true)
                }
            }
            Spacer(Modifier.height(16.dp))
            FieldLabel("খরচের ধরন", palette.redD, Icons.Filled.Category)
            AppDropdown(
                palette = palette,
                options = EXPENSE_CATEGORIES,
                selected = cat,
                onSelect = { cat = it },
                placeholder = "-- ধরন বেছে নিন --"
            )
            Spacer(Modifier.height(16.dp))
            FieldLabel("নোট (ঐচ্ছিক)", palette.redD, Icons.Filled.Edit)
            AppTextField(palette, note, { note = it }, "অতিরিক্ত তথ্য...")
            Spacer(Modifier.height(22.dp))
            GradientButton(
                "✓ খরচ সংরক্ষণ করুন",
                listOf(palette.red, palette.redD)
            ) {
                val amt = amount.toDoubleOrNull()
                when {
                    amt == null || amt <= 0 -> onToast("পরিমাণ সঠিকভাবে লিখুন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    cat.isBlank() -> onToast("খরচের ধরন বেছে নিন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    date.isBlank() -> onToast("তারিখ বেছে নিন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    else -> onSave(amt, cat, date, note.trim())
                }
            }
        }
        FooterText(palette)
    }
}

// ════════════════ REMITTANCE ════════════════

val REMIT_METHODS = listOf("🏦 ব্যাংক", "📱 bKash", "📱 Nagad", "📱 Rocket", "💱 Western Union", "📦 অন্যান্য")

@Composable
fun RemitScreen(
    palette: AppPalette,
    currency: String,
    onSave: (amount: Double, receiver: String, method: String, date: String, note: String) -> Unit,
    onToast: (String, com.sidmansolution.probashirhisab.ui.components.ToastType) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtil.todayIso()) }
    var receiver by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(REMIT_METHODS.first()) }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        FormCard(
            palette = palette,
            icon = Icons.Filled.Send,
            iconBg = palette.blueBg, iconTint = palette.primary,
            title = "দেশে টাকা পাঠান", subtitle = "রেমিট্যান্সের তথ্য লিখুন"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("পরিমাণ", palette.primary, Icons.Filled.AttachMoney)
                    AppTextField(palette, amount, { amount = it }, "০.০০", numeric = true)
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("তারিখ", palette.primary, Icons.Filled.DateRange)
                    AppTextField(palette, date, { date = it }, "", isDate = true)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("প্রাপকের নাম", palette.primary, Icons.Filled.Person)
                    AppTextField(palette, receiver, { receiver = it }, "নাম লিখুন")
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("মাধ্যম", palette.primary, Icons.Filled.AccountBalance)
                    AppDropdown(palette, REMIT_METHODS, method, { method = it }, "")
                }
            }
            Spacer(Modifier.height(16.dp))
            FieldLabel("নোট (ঐচ্ছিক)", palette.primary, Icons.Filled.Edit)
            AppTextField(palette, note, { note = it }, "অতিরিক্ত তথ্য...")
            Spacer(Modifier.height(22.dp))
            GradientButton(
                "✈ রেমিট্যান্স সংরক্ষণ করুন",
                listOf(palette.primaryLight, palette.primaryDark)
            ) {
                val amt = amount.toDoubleOrNull()
                when {
                    amt == null || amt <= 0 -> onToast("পরিমাণ সঠিকভাবে লিখুন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    receiver.isBlank() -> onToast("প্রাপকের নাম লিখুন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    date.isBlank() -> onToast("তারিখ বেছে নিন!", com.sidmansolution.probashirhisab.ui.components.ToastType.ERROR)
                    else -> onSave(amt, receiver.trim(), method, date, note.trim())
                }
            }
        }
        FooterText(palette)
    }
}
