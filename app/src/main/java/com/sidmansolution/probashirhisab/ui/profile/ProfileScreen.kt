package com.sidmansolution.probashirhisab.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sidmansolution.probashirhisab.data.UserRow
import com.sidmansolution.probashirhisab.ui.components.GradientButton
import com.sidmansolution.probashirhisab.ui.components.ToastType
import com.sidmansolution.probashirhisab.ui.forms.AppDropdown
import com.sidmansolution.probashirhisab.ui.forms.AppTextField
import com.sidmansolution.probashirhisab.ui.forms.FieldLabel
import com.sidmansolution.probashirhisab.ui.forms.FooterText
import com.sidmansolution.probashirhisab.ui.forms.FormCard
import com.sidmansolution.probashirhisab.ui.onboarding.COUNTRIES
import com.sidmansolution.probashirhisab.ui.onboarding.CURRENCIES
import com.sidmansolution.probashirhisab.ui.theme.AppPalette

@Composable
fun ProfileScreen(
    palette: AppPalette,
    user: UserRow,
    onSave: (name: String, country: String, currency: String) -> Unit,
    onToast: (String, ToastType) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var country by remember { mutableStateOf(user.country) }
    var currency by remember {
        mutableStateOf(CURRENCIES.firstOrNull { it.first == user.currency }?.second ?: CURRENCIES.first().second)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 24.dp)
    ) {
        FormCard(
            palette = palette,
            icon = Icons.Filled.Edit,
            iconBg = palette.blueBg, iconTint = palette.primary,
            title = "প্রোফাইল সম্পাদনা", subtitle = "আপনার তথ্য আপডেট করুন"
        ) {
            FieldLabel("আপনার নাম", palette.primary, Icons.Filled.Person)
            AppTextField(palette, name, { name = it }, "নাম লিখুন...")
            Spacer(Modifier.height(16.dp))
            FieldLabel("আপনি এখন কোন দেশে আছেন?", palette.primary)
            AppDropdown(palette, COUNTRIES, country, { country = it }, "-- দেশ বেছে নিন --")
            Spacer(Modifier.height(16.dp))
            FieldLabel("মুদ্রা (Currency)", palette.primary)
            AppDropdown(
                palette = palette,
                options = CURRENCIES.map { it.second },
                selected = currency,
                onSelect = { currency = it },
                placeholder = ""
            )
            Spacer(Modifier.height(22.dp))
            GradientButton(
                "💾 প্রোফাইল সংরক্ষণ করুন",
                listOf(palette.primaryLight, palette.primaryDark)
            ) {
                val code = CURRENCIES.firstOrNull { it.second == currency }?.first ?: user.currency
                when {
                    name.isBlank() -> onToast("নাম লিখুন!", ToastType.ERROR)
                    country.isBlank() -> onToast("দেশ বেছে নিন!", ToastType.ERROR)
                    else -> onSave(name.trim(), country, code)
                }
            }
        }
        FooterText(palette)
    }
}
