package com.sidmansolution.probashirhisab.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.MainViewModel
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.ui.components.ToastData
import com.sidmansolution.probashirhisab.ui.components.ToastHost
import com.sidmansolution.probashirhisab.ui.components.ToastType
import com.sidmansolution.probashirhisab.ui.dashboard.DashboardScreen
import com.sidmansolution.probashirhisab.ui.forms.ExpenseScreen
import com.sidmansolution.probashirhisab.ui.forms.IncomeScreen
import com.sidmansolution.probashirhisab.ui.forms.RemitScreen
import com.sidmansolution.probashirhisab.ui.onboarding.OnboardingScreen
import com.sidmansolution.probashirhisab.ui.printreport.PrintReportScreen
import com.sidmansolution.probashirhisab.ui.profile.ProfileScreen
import com.sidmansolution.probashirhisab.ui.report.ReportScreen
import com.sidmansolution.probashirhisab.ui.theme.DarkPalette
import com.sidmansolution.probashirhisab.ui.theme.HindSiliguri
import com.sidmansolution.probashirhisab.ui.theme.LightPalette
import com.sidmansolution.probashirhisab.ui.theme.Nunito
import com.sidmansolution.probashirhisab.ui.transactions.EditTxnModal
import com.sidmansolution.probashirhisab.ui.transactions.TransactionsScreen

enum class Page { DASHBOARD, INCOME, EXPENSE, REMIT, TRANSACTIONS, REPORT, PRINT_REPORT, PROFILE }

@Composable
fun AppRoot(vm: MainViewModel) {
    val user by vm.user.collectAsState()
    val txns by vm.txns.collectAsState()

    var dark by rememberSaveable { mutableStateOf(false) }
    val palette = if (dark) DarkPalette else LightPalette
    val cur = user?.let { com.sidmansolution.probashirhisab.util.CurrencyUtil.symbol(it.currency) } ?: "৳"

    val toasts = remember { mutableStateListOf<ToastData>() }
    val showToast: (String, ToastType) -> Unit = { msg, type ->
        toasts.add(ToastData(msg, type))
    }

    var page by rememberSaveable { mutableStateOf(Page.DASHBOARD) }
    var sidebarOpen by rememberSaveable { mutableStateOf(false) }
    var editTxn by remember { mutableStateOf<Txn?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        if (user == null) {
            OnboardingScreen(onStart = { name, country, currency ->
                if (name.isBlank()) {
                    showToast("আপনার নাম লিখুন!", ToastType.ERROR)
                } else if (country.isBlank()) {
                    showToast("দেশ বেছে নিন!", ToastType.ERROR)
                } else {
                    vm.saveUser(name, country, currency)
                    showToast("স্বাগতম, $name! 👋", ToastType.SUCCESS)
                }
            })
        } else {
            val u = user!!

            Column(Modifier.fillMaxSize()) {
                AppHeader(
                    palette = palette,
                    userName = u.name,
                    onMenu = { sidebarOpen = true },
                    onReport = { page = Page.REPORT }
                )

                Box(Modifier.weight(1f)) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = page == Page.DASHBOARD,
                        enter = fadeIn() + slideInHorizontally { it / 12 },
                        exit = fadeOut()
                    ) {
                        DashboardScreen(
                            palette = palette, txns = txns, currency = cur, user = u,
                            onNav = { page = it },
                            onDelete = { vm.deleteTxn(it) }
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.INCOME, enter = fadeIn(), exit = fadeOut()) {
                        IncomeScreen(
                            palette = palette, currency = cur,
                            onSave = { amount, source, date, note ->
                                vm.addTxn("income", amount, source, null, note, date)
                                showToast("✅ আয় সফলভাবে যোগ হয়েছে!", ToastType.SUCCESS)
                                page = Page.DASHBOARD
                            },
                            onToast = showToast
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.EXPENSE, enter = fadeIn(), exit = fadeOut()) {
                        ExpenseScreen(
                            palette = palette, currency = cur,
                            onSave = { amount, cat, date, note ->
                                vm.addTxn("expense", amount, cat, null, note, date)
                                showToast("✅ খরচ সফলভাবে যোগ হয়েছে!", ToastType.SUCCESS)
                                page = Page.DASHBOARD
                            },
                            onToast = showToast
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.REMIT, enter = fadeIn(), exit = fadeOut()) {
                        RemitScreen(
                            palette = palette, currency = cur,
                            onSave = { amount, receiver, method, date, note ->
                                vm.addTxn("remittance", amount, receiver, method, note, date)
                                showToast("✅ রেমিট্যান্স সফলভাবে যোগ হয়েছে!", ToastType.SUCCESS)
                                page = Page.DASHBOARD
                            },
                            onToast = showToast
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.TRANSACTIONS, enter = fadeIn(), exit = fadeOut()) {
                        TransactionsScreen(
                            palette = palette, txns = txns, currency = cur,
                            onEdit = { editTxn = it },
                            onDelete = {
                                vm.deleteTxn(it)
                                showToast("🗑️ লেনদেন মুছে ফেলা হয়েছে", ToastType.INFO)
                            }
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.REPORT, enter = fadeIn(), exit = fadeOut()) {
                        ReportScreen(
                            palette = palette, txns = txns, currency = cur,
                            onClearAll = {
                                vm.clearTxns()
                                showToast("🗑️ সব লেনদেন মুছে ফেলা হয়েছে", ToastType.INFO)
                            },
                            onToast = showToast
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.PRINT_REPORT, enter = fadeIn(), exit = fadeOut()) {
                        PrintReportScreen(
                            palette = palette, txns = txns, user = u, currency = cur,
                            onToast = showToast
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = page == Page.PROFILE, enter = fadeIn(), exit = fadeOut()) {
                        ProfileScreen(
                            palette = palette, user = u,
                            onSave = { name, country, currencyCode ->
                                vm.saveUser(name, country, currencyCode)
                                showToast("✅ প্রোফাইল সফলভাবে আপডেট হয়েছে!", ToastType.SUCCESS)
                                page = Page.DASHBOARD
                            },
                            onToast = showToast
                        )
                    }
                }

                BottomNav(palette = palette, page = page, onNav = { page = it }, onMenu = { sidebarOpen = true })
            }

            // Sidebar
            AnimatedVisibility(
                visible = sidebarOpen,
                enter = slideInHorizontally { -it },
                exit = slideOutHorizontally { -it }
            ) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { sidebarOpen = false }) {
                    Sidebar(
                        palette = palette,
                        user = u,
                        dark = dark,
                        page = page,
                        onNav = { sidebarOpen = false; page = it },
                        onClose = { sidebarOpen = false },
                        onToggleDark = { dark = !dark }
                    )
                }
            }

            // Edit modal
            editTxn?.let { t ->
                EditTxnModal(
                    palette = palette,
                    txn = t,
                    onSave = { updated ->
                        vm.updateTxn(updated)
                        editTxn = null
                        showToast("✅ লেনদেন সফলভাবে আপডেট হয়েছে!", ToastType.SUCCESS)
                    },
                    onDelete = {
                        vm.deleteTxn(it.id)
                        editTxn = null
                        showToast("🗑️ লেনদেন মুছে ফেলা হয়েছে", ToastType.INFO)
                    },
                    onDismiss = { editTxn = null }
                )
            }
        }

        // Toasts on top
        Box(Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
            ToastHost(toasts = toasts, onExpire = { toasts.remove(it) })
        }
    }
}

@Composable
private fun AppHeader(palette: com.sidmansolution.probashirhisab.ui.theme.AppPalette, userName: String, onMenu: () -> Unit, onReport: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(palette.primaryDark, palette.primary)))
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .clickable(onClick = onMenu),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Menu, contentDescription = "মেনু", tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "স্বাগতম, $userName",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontFamily = HindSiliguri
            )
            Text(
                "প্রবাসীর হিসাব",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = Color.White
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .clickable(onClick = onReport),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PieChart, contentDescription = "রিপোর্ট", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun Sidebar(
    palette: com.sidmansolution.probashirhisab.ui.theme.AppPalette,
    user: com.sidmansolution.probashirhisab.data.UserRow,
    dark: Boolean,
    page: Page,
    onNav: (Page) -> Unit,
    onClose: () -> Unit,
    onToggleDark: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(palette.surface)
    ) {
        // Head
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(palette.primaryDark, palette.primary)))
        ) {
            Column(Modifier.padding(top = 40.dp, start = 24.dp, end = 24.dp, bottom = 28.dp)) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(user.name, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White)
                Spacer(Modifier.height(3.dp))
                Text(
                    "📍 ${user.country}  •  💰 ${user.currency}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = HindSiliguri
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, contentDescription = "বন্ধ", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }

        // Nav items
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 20.dp)
        ) {
            Text("মেনু", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.text3, modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
            NavItem(palette, page == Page.DASHBOARD, Icons.Filled.Home, "ড্যাশবোর্ড", palette.blueBg, palette.primary) { onNav(Page.DASHBOARD) }
            NavItem(palette, page == Page.INCOME, Icons.Filled.ArrowDownward, "নতুন আয় যোগ করুন", palette.greenBg, palette.greenD) { onNav(Page.INCOME) }
            NavItem(palette, page == Page.EXPENSE, Icons.Filled.ArrowUpward, "নতুন খরচ যোগ করুন", palette.redBg, palette.redD) { onNav(Page.EXPENSE) }
            NavItem(palette, page == Page.REMIT, Icons.Filled.Send, "দেশে টাকা পাঠান", palette.blueBg, palette.primary) { onNav(Page.REMIT) }
            NavItem(palette, page == Page.REPORT, Icons.Filled.BarChart, "রিপোর্ট দেখুন", palette.goldBg, palette.gold) { onNav(Page.REPORT) }
            NavItem(palette, page == Page.PRINT_REPORT, Icons.Filled.Print, "রিপোর্ট প্রিন্ট করুন", Color(0xFFF3E5F5), Color(0xFF7B1FA2)) { onNav(Page.PRINT_REPORT) }

            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
            Spacer(Modifier.height(10.dp))

            Text("লেনদেন", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.text3, modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
            NavItem(palette, page == Page.TRANSACTIONS, Icons.Filled.List, "সব লেনদেন", palette.surface2, palette.text2) { onNav(Page.TRANSACTIONS) }

            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
            Spacer(Modifier.height(10.dp))

            Text("সেটিংস", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.text3, modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
            NavItem(palette, page == Page.PROFILE, Icons.Filled.Edit, "প্রোফাইল সম্পাদনা", palette.blueBg, palette.primary) { onNav(Page.PROFILE) }
        }

        // Footer — dark mode toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface2)
                .clickable(onClick = onToggleDark)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.DarkMode, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("ডার্ক মোড", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.text2, fontFamily = HindSiliguri, modifier = Modifier.weight(1f))
            // Toggle switch
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (dark) palette.primary else palette.border),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = if (dark) 23.dp else 3.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    palette: com.sidmansolution.probashirhisab.ui.theme.AppPalette,
    active: Boolean,
    icon: ImageVector,
    label: String,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) palette.blueBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = HindSiliguri, color = if (active) palette.primary else palette.text2)
    }
}

@Composable
private fun BottomNav(palette: com.sidmansolution.probashirhisab.ui.theme.AppPalette, page: Page, onNav: (Page) -> Unit, onMenu: () -> Unit) {
    val tabColor = palette.text3
    Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
        Row(
            Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavTab(palette, page == Page.DASHBOARD, Icons.Filled.Home, "হোম", tabColor) { onNav(Page.DASHBOARD) }
            NavTab(palette, page == Page.TRANSACTIONS, Icons.Filled.List, "লেনদেন", tabColor) { onNav(Page.TRANSACTIONS) }
            // FAB
            Box(
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(palette.primaryLight, palette.primaryDark)))
                    .clickable { onNav(Page.INCOME) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "আয় যোগ করুন", tint = Color.White, modifier = Modifier.size(22.dp))
            }
            NavTab(palette, page == Page.REPORT || page == Page.PRINT_REPORT, Icons.Filled.PieChart, "রিপোর্ট", tabColor) { onNav(Page.REPORT) }
            NavTab(palette, false, Icons.Filled.Menu, "মেনু", tabColor, onMenu)
        }
    }
}

@Composable
private fun NavTab(
    palette: com.sidmansolution.probashirhisab.ui.theme.AppPalette,
    active: Boolean,
    icon: ImageVector,
    label: String,
    inactive: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (active) palette.primary else inactive, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = HindSiliguri, color = if (active) palette.primary else inactive)
    }
}
