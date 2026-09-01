package com.sidmansolution.probashirhisab.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.Nunito

// Country + currency choices, identical to the demo onboarding selects.
val COUNTRIES = listOf(
    "🇶🇦 Qatar", "🇸🇦 Saudi Arabia", "🇦🇪 UAE", "🇰🇼 Kuwait", "🇧🇭 Bahrain",
    "🇴🇲 Oman", "🇲🇾 Malaysia", "🇸🇬 Singapore", "🇬🇧 UK", "🇺🇸 USA",
    "🇨🇦 Canada", "🇦🇺 Australia", "🇮🇹 Italy", "🌐 অন্যান্য"
)

val CURRENCIES = listOf(
    "BDT" to "🇧🇩 BDT — বাংলাদেশি টাকা",
    "QAR" to "🇶🇦 QAR — কাতারি রিয়াল",
    "SAR" to "🇸🇦 SAR — সৌদি রিয়াল",
    "AED" to "🇦🇪 AED — দিরহাম",
    "KWD" to "🇰🇼 KWD — কুয়েতি দিনার",
    "MYR" to "🇲🇾 MYR — রিঙ্গিত",
    "SGD" to "🇸🇬 SGD — সিঙ্গাপুর ডলার",
    "GBP" to "🇬🇧 GBP — পাউন্ড",
    "USD" to "🇺🇸 USD — ডলার"
)

/**
 * Onboarding — same layout as the demo: navy gradient, glassmorphic card,
 * name / country / currency fields and a white "শুরু করুন" button.
 */
@Composable
fun OnboardingScreen(
    onStart: (name: String, country: String, currency: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf<String?>(null) }
    var currency by remember { mutableStateOf("BDT") }
    var countryOpen by remember { mutableStateOf(false) }
    var currencyOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0D47A1), Color(0xFF1565C0), Color(0xFF006064))
                )
            )
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo tile
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🌍", fontSize = 36.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "প্রবাসীর হিসাব",
                fontFamily = Nunito,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                color = Color.White
            )
            Text(
                "আপনার আয় ও খরচ সহজে ট্র্যাক করুন",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.75f),
                fontFamily = HindSiliguri
            )
            Spacer(Modifier.height(36.dp))

            // Glass card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Text(
                    "👋 আপনার তথ্য দিন",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(20.dp))

                FieldLabel("👤 আপনার নাম")
                GlassTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "নাম লিখুন..."
                )
                Spacer(Modifier.height(18.dp))

                FieldLabel("📍 আপনি এখন কোন দেশে আছেন?")
                GlassDropdown(
                    value = country ?: "",
                    placeholder = "-- দেশ বেছে নিন --",
                    options = COUNTRIES,
                    open = countryOpen,
                    onToggle = { countryOpen = !countryOpen },
                    onSelect = { country = it; countryOpen = false }
                )
                Spacer(Modifier.height(18.dp))

                FieldLabel("💰 মুদ্রা (Currency)")
                GlassDropdown(
                    value = CURRENCIES.firstOrNull { it.first == currency }?.second ?: "",
                    placeholder = "",
                    options = CURRENCIES.map { it.second },
                    open = currencyOpen,
                    onToggle = { currencyOpen = !currencyOpen },
                    onSelect = { sel ->
                        CURRENCIES.firstOrNull { it.second == sel }?.let { currency = it.first }
                        currencyOpen = false
                    }
                )
                Spacer(Modifier.height(22.dp))

                // Start button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(Color.White, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = { onStart(name.trim(), country ?: "", currency) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            Icons.Filled.RocketLaunch,
                            contentDescription = null,
                            tint = Color(0xFF0D47A1),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(
                            "শুরু করুন",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF0D47A1)
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = HindSiliguri,
        color = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(placeholder, color = Color.White.copy(alpha = 0.45f), fontFamily = HindSiliguri)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        textStyle = androidx.compose.ui.text.TextStyle(
            color = Color.White, fontSize = 15.sp, fontFamily = HindSiliguri
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color.White.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedContainerColor = Color.White.copy(alpha = 0.18f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
            cursorColor = Color.White
        )
    )
}

@Composable
private fun GlassDropdown(
    value: String,
    placeholder: String,
    options: List<String>,
    open: Boolean,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit
) {
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            placeholder = {
                Text(placeholder, color = Color.White.copy(alpha = 0.45f), fontFamily = HindSiliguri)
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color.White, fontSize = 15.sp, fontFamily = HindSiliguri
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedContainerColor = Color.White.copy(alpha = 0.18f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.12f)
            ),
            trailingIcon = {
                Text("▾", color = Color.White.copy(alpha = 0.7f))
            }
        )
        // Transparent click-catcher: a readOnly text field swallows taps,
        // so .clickable on the field's own modifier never fires.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { onToggle() }
        )
        DropdownMenu(expanded = open, onDismissRequest = { onToggle() }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontFamily = HindSiliguri, fontSize = 14.sp) },
                    onClick = { onSelect(opt) }
                )
            }
        }
    }
}
