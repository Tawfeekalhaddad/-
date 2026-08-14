package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AidSectionEntity
import com.example.ui.components.AidStatusBadge
import com.example.ui.components.BeneficiaryStatusBadge
import com.example.ui.components.StatCard
import com.example.ui.model.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: CharityViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val aids by viewModel.allAidRecords.collectAsState()
    val sections by viewModel.allSections.collectAsState()
    val logs by viewModel.activityLogs.collectAsState()
    val totalDisbursed by viewModel.totalDisbursedSum.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val currencyFormatter = remember {
        NumberFormat.getNumberInstance(Locale("ar", "EG"))
    }

    val totalBeneficiariesCount = beneficiaries.size
    val activeCount = beneficiaries.count { it.status == "ACTIVE" || it.status == "APPROVED" }
    val underReviewCount = beneficiaries.count { it.status == "UNDER_REVIEW" || it.status == "NEW" }
    val totalAidsCount = aids.size
    val disbursedTotal = totalDisbursed ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome & Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Emerald800),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Emerald800, Emerald900)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "مرحباً بك، ${currentUser?.name?.substringBefore("(") ?: "المسؤول"}",
                                    color = PureWhite,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "لوحة المتابعة الشاملة لجمعية خيرر بلدنا للتنمية المستدامة",
                                    color = Gold400,
                                    fontSize = 12.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Gold500),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolunteerActivism,
                                    contentDescription = null,
                                    tint = Emerald900,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick stats pill inside hero
                        Surface(
                            color = PureWhite.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("إجمالي المساعدات المصروفة", color = Emerald100, fontSize = 11.sp)
                                    Text(
                                        text = "${currencyFormatter.format(disbursedTotal)} ج",
                                        color = Gold400,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                VerticalDivider(
                                    modifier = Modifier.height(28.dp),
                                    color = PureWhite.copy(alpha = 0.2f)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("عدد المستفيدين المعتمدين", color = Emerald100, fontSize = 11.sp)
                                    Text(
                                        text = "$activeCount أسرة",
                                        color = PureWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick Action Shortcuts
        item {
            Text(
                text = "الإجراءات السريعة والعمليات",
                color = Slate800,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.openAddBeneficiary() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة مستفيد", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.openAddAid() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold600),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تسجيل مساعدة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = { viewModel.navigateTo(AppScreen.AI_ASSISTANT) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Emerald800, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("المساعد الذكي", fontSize = 11.5.sp, color = Emerald900, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. 4 Key Stat Metric Cards
        item {
            Text(
                text = "المؤشرات الإحصائية العامة",
                color = Slate800,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "إجمالي ملفات الأسر",
                        value = totalBeneficiariesCount.toString(),
                        subtitle = "منها $activeCount أسرة نشطة",
                        icon = Icons.Default.Groups,
                        gradientColors = listOf(Color(0xFF15803D), Color(0xFF166534)),
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = "طلبات قيد المراجعة",
                        value = underReviewCount.toString(),
                        subtitle = "تحتاج فحصاً وبحثاً ميدانياً",
                        icon = Icons.Default.PendingActions,
                        gradientColors = listOf(Color(0xFFD97706), Color(0xFFB45309)),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "إجمالي المساعدات المسجلة",
                        value = totalAidsCount.toString(),
                        subtitle = "سجل تتبع ومتابعة",
                        icon = Icons.Default.ReceiptLong,
                        gradientColors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = "الأقسام التنموية الفعالة",
                        value = "${sections.count { it.isActive }} / ${sections.size}",
                        subtitle = "16 قسماً معتمداً",
                        icon = Icons.Default.Category,
                        gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9)),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Aid Sections Overview (Horizontal Scroll / Quick Look)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأقسام التنموية والميزانيات (${sections.size} قسم)",
                    color = Slate800,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { viewModel.navigateTo(AppScreen.SECTIONS) }) {
                    Text("عرض الكل", color = Emerald700, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sections.take(8)) { section ->
                    SectionQuickCard(section = section, currencyFormatter = currencyFormatter) {
                        viewModel.navigateTo(AppScreen.SECTIONS)
                    }
                }
            }
        }

        // 5. Recent Activity Logs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخر العمليات والرقابة الإدارية",
                    color = Slate800,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { viewModel.navigateTo(AppScreen.ACTIVITY_LOG) }) {
                    Text("سجل الرقابة الكامل", color = Emerald700, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (logs.isEmpty()) {
                        Text(
                            text = "لا توجد عمليات مسجلة حتى الآن",
                            color = Slate500,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    } else {
                        logs.take(5).forEach { log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (log.actionType) {
                                                "CREATE" -> Emerald100
                                                "DISBURSE" -> Gold100
                                                "UPDATE" -> Color(0xFFEFF6FF)
                                                else -> Slate100
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (log.actionType) {
                                            "CREATE" -> Icons.Default.Add
                                            "DISBURSE" -> Icons.Default.Check
                                            "UPDATE" -> Icons.Default.Edit
                                            "LOGIN" -> Icons.Default.Login
                                            else -> Icons.Default.Info
                                        },
                                        contentDescription = null,
                                        tint = when (log.actionType) {
                                            "CREATE" -> Emerald800
                                            "DISBURSE" -> Gold800
                                            "UPDATE" -> Color(0xFF1D4ED8)
                                            else -> Slate700
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.description,
                                        color = Slate800,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${log.userName} • ${formatDateAgo(log.timestamp)}",
                                        color = Slate500,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                            if (log != logs.take(5).last()) {
                                HorizontalDivider(color = Slate100)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionQuickCard(
    section: AidSectionEntity,
    currencyFormatter: NumberFormat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(170.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Emerald50),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolunteerActivism,
                        contentDescription = null,
                        tint = Emerald700,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    color = if (section.isActive) Emerald100 else Slate200,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (section.isActive) "نشط" else "معطل",
                        color = if (section.isActive) Emerald800 else Slate600,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = section.nameAr,
                color = Slate900,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "المصروف: ${currencyFormatter.format(section.disbursedAmount)} ج",
                color = Gold700,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            val progress = if (section.allocatedBudget > 0) {
                (section.disbursedAmount / section.allocatedBudget).toFloat().coerceIn(0f, 1f)
            } else 0f

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Emerald700,
                trackColor = Slate100
            )
        }
    }
}

private fun formatDateAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / (1000 * 60)
    val hours = diff / (1000 * 60 * 60)
    val days = diff / (1000 * 60 * 60 * 24)

    return when {
        minutes < 1 -> "الآن"
        minutes < 60 -> "منذ $minutes دقيقة"
        hours < 24 -> "منذ $hours ساعة"
        days < 30 -> "منذ $days يوم"
        else -> "منذ فترة"
    }
}
