package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.UserEntity
import com.example.data.security.SecurityHelper
import com.example.ui.model.AppScreen
import com.example.ui.model.LightboxState
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharityTopBar(
    currentUser: UserEntity?,
    unreadCount: Int,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMaskToggleClick: () -> Unit,
    isMasked: Boolean,
    onLogoutClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Emerald800,
        tonalElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "القائمة الرئيسية",
                            tint = PureWhite
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Brand Emblem & Title
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Gold500, Gold700)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolunteerActivism,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "خيرر بلدنا للتنمية المستدامة",
                            color = PureWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "منصة المساعدات والتوثيق المركزية",
                            color = Gold400,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Action Icons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Privacy Mask toggle
                    IconButton(onClick = onMaskToggleClick) {
                        Icon(
                            imageVector = if (isMasked) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "حجب/إظهار الأرقام القومية",
                            tint = if (isMasked) Gold400 else PureWhite
                        )
                    }

                    // Notifications with badge
                    IconButton(onClick = onNotificationsClick) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFFDC2626),
                                        contentColor = PureWhite
                                    ) {
                                        Text(unreadCount.toString(), fontSize = 10.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "الإشعارات",
                                tint = PureWhite
                            )
                        }
                    }

                    // User Profile / Logout
                    if (currentUser != null) {
                        IconButton(onClick = onLogoutClick) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "تسجيل الخروج",
                                tint = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // User Role Bar (Sub-header)
            if (currentUser != null) {
                Surface(
                    color = Emerald900,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = Gold400,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentUser.name,
                                color = Emerald100,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        UserRoleBadge(role = currentUser.role)
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerContent(
    currentScreen: AppScreen,
    currentUser: UserEntity?,
    onSelectScreen: (AppScreen) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = Slate50
    ) {
        // Drawer Header with Emerald & Gold theme
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Emerald800, Emerald900)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Gold500),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Handshake,
                        contentDescription = null,
                        tint = Emerald900,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "خيرر بلدنا للتنمية المستدامة",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "نظام إدارة المستفيدين والمساعدات",
                    color = Gold400,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Navigation Items
        val items = listOf(
            AppScreen.DASHBOARD,
            AppScreen.BENEFICIARIES,
            AppScreen.AID_RECORDS,
            AppScreen.SECTIONS,
            AppScreen.STAFF_AND_MEMBERS,
            AppScreen.REPORTS,
            AppScreen.ACTIVITY_LOG,
            AppScreen.AI_ASSISTANT,
            AppScreen.SETTINGS_BACKUP
        )

        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            items.forEach { screen ->
                val isSelected = currentScreen == screen
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = getScreenIcon(screen),
                            contentDescription = null,
                            tint = if (isSelected) Emerald700 else Slate600
                        )
                    },
                    label = {
                        Text(
                            text = screen.titleAr,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.5.sp,
                            color = if (isSelected) Emerald800 else Slate800
                        )
                    },
                    selected = isSelected,
                    onClick = {
                        onSelectScreen(screen)
                        onCloseDrawer()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Emerald100,
                        unselectedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // App Footer info
        Surface(
            color = Slate100,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "الإصدار 1.0 • جمعية مشهرة رسمياً",
                color = Slate500,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

fun getScreenIcon(screen: AppScreen): ImageVector {
    return when (screen) {
        AppScreen.DASHBOARD -> Icons.Default.Dashboard
        AppScreen.BENEFICIARIES, AppScreen.BENEFICIARY_DETAIL -> Icons.Default.People
        AppScreen.AID_RECORDS -> Icons.Default.ReceiptLong
        AppScreen.SECTIONS -> Icons.Default.Category
        AppScreen.STAFF_AND_MEMBERS -> Icons.Default.Badge
        AppScreen.REPORTS -> Icons.Default.Assessment
        AppScreen.ACTIVITY_LOG -> Icons.Default.History
        AppScreen.AI_ASSISTANT -> Icons.Default.AutoAwesome
        AppScreen.SETTINGS_BACKUP -> Icons.Default.Settings
    }
}

@Composable
fun UserRoleBadge(role: String) {
    val (label, bg, text) = when (role) {
        "SUPER_ADMIN" -> Triple("مدير عام النظام", Gold100, Gold800)
        "MANAGER" -> Triple("مدير مساعدات", Emerald100, Emerald800)
        "DATA_ENTRY" -> Triple("مسؤول إدخال", Color(0xFFEFF6FF), Color(0xFF1D4ED8))
        "VIEWER" -> Triple("مشاهد فقط", Slate200, Slate700)
        else -> Triple(role, Slate200, Slate700)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, text.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            color = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BeneficiaryStatusBadge(status: String) {
    val (label, bg, text) = when (status) {
        "NEW" -> Triple("جديد", StatusNewBg, StatusNew)
        "UNDER_REVIEW" -> Triple("قيد المراجعة", StatusReviewBg, StatusReview)
        "APPROVED" -> Triple("معتمد", StatusApprovedBg, StatusApproved)
        "ACTIVE" -> Triple("نشط ومستمر", StatusApprovedBg, StatusApproved)
        "SUSPENDED" -> Triple("موقوف مؤقتاً", StatusSuspendedBg, StatusSuspended)
        "REJECTED" -> Triple("مرفوض", StatusRejectedBg, StatusRejected)
        "COMPLETED" -> Triple("مكتمل", StatusCompletedBg, StatusCompleted)
        else -> Triple(status, Slate100, Slate700)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, text.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            color = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AidStatusBadge(status: String) {
    val (label, bg, text) = when (status) {
        "DISBURSED" -> Triple("تم الصرف", StatusDisbursedBg, StatusDisbursed)
        "APPROVED" -> Triple("معتمدة للصرف", StatusApprovedBg, StatusApproved)
        "UNDER_REVIEW" -> Triple("قيد المراجعة", StatusReviewBg, StatusReview)
        "REJECTED" -> Triple("مرفوضة", StatusRejectedBg, StatusRejected)
        "CANCELLED" -> Triple("ملغاة", StatusSuspendedBg, StatusSuspended)
        else -> Triple(status, Slate100, Slate700)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, text.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            color = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String = "",
    icon: ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Slate600,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    color = Slate900,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = Slate500,
                        fontSize = 10.5.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun MaskedDataText(
    label: String,
    value: String,
    isMasked: Boolean,
    isNationalId: Boolean = false,
    fontSize: Int = 13
) {
    val displayValue = when {
        isNationalId -> SecurityHelper.maskNationalId(value, reveal = !isMasked)
        else -> SecurityHelper.maskPhone(value, reveal = !isMasked)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label: ",
            color = Slate600,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = displayValue,
            color = Slate900,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun LightboxDialog(
    state: LightboxState,
    onDismiss: () -> Unit
) {
    if (!state.isOpen) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black.copy(alpha = 0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .systemBarsPadding()
            ) {
                // Lightbox Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title,
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.subtitle,
                            color = Gold400,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق",
                            tint = PureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Lightbox Preview Canvas (Card representation with secure viewer)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate900)
                        .border(1.dp, Gold500.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = when (state.docType) {
                                "ID_FRONT", "ID_BACK" -> Icons.Default.CreditCard
                                "MEDICAL_REPORT" -> Icons.Default.MedicalServices
                                "INCOME_PROOF" -> Icons.Default.Receipt
                                else -> Icons.Default.Description
                            },
                            contentDescription = null,
                            tint = Gold400,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = state.title,
                            color = PureWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مستند مشفر ومحمي داخل قاعدة بيانات الجمعية",
                            color = Emerald100,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "مسار التخزين: ${state.uriOrPath}",
                            color = Slate400,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Lightbox Footer controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تمت المعاينة والتدقيق")
                    }
                }
            }
        }
    }
}

@Composable
fun ForcePasswordChangeDialog(
    isOpen: Boolean,
    isForced: Boolean,
    error: String?,
    onSubmit: (oldPass: String, newPass: String, confirmPass: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isForced) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LockReset,
                    contentDescription = null,
                    tint = Gold700
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isForced) "إلزامية تغيير كلمة المرور الافتراضية" else "تغيير كلمة المرور",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column {
                if (isForced) {
                    Surface(
                        color = Gold50,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Gold400),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لأسباب أمنية، يجب عليك تغيير كلمة المرور الافتراضية (admin123) قبل متابعة استخدام المنظومة.",
                            color = Gold800,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = oldPass,
                    onValueChange = { oldPass = it },
                    label = { Text("كلمة المرور الحالية") },
                    placeholder = { Text("admin123") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("كلمة المرور الجديدة (6 خانات على الأقل)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = { Text("تأكيد كلمة المرور الجديدة") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(oldPass, newPass, confirmPass) },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
            ) {
                Text("حفظ كلمة المرور")
            }
        },
        dismissButton = {
            if (!isForced) {
                TextButton(onClick = onDismiss) {
                    Text("إلغاء")
                }
            }
        }
    )
}

@Composable
fun DuplicateConflictDialog(
    isOpen: Boolean,
    message: String,
    existingBeneficiaryId: Long,
    onOpenExisting: (Long) -> Unit,
    onForceSave: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "تنبيه: الرقم القومي مسجل مسبقاً",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column {
                Text(
                    text = message,
                    fontSize = 13.sp,
                    color = Slate700
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "يمنع النظام تكرار المستفيدين حفاظاً على دقة التوزيع وعدالة المساعدات.",
                    fontSize = 11.sp,
                    color = Slate500
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onOpenExisting(existingBeneficiaryId)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
            ) {
                Text("فتح ملف المستفيد المسجل")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDismiss) {
                    Text("إلغاء")
                }
                TextButton(
                    onClick = {
                        onForceSave()
                        onDismiss()
                    }
                ) {
                    Text("موافقة المدير والاستثناء", color = Gold700)
                }
            }
        }
    )
}

@Composable
fun NotificationsDrawer(
    notifications: List<NotificationEntity>,
    onNotificationClick: (NotificationEntity) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Emerald700
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "مركز الإشعارات والتنبيهات",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    TextButton(onClick = onMarkAllRead) {
                        Text("قراءة الكل", fontSize = 11.sp, color = Gold700)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد إشعارات جديدة حالياً",
                            color = Slate500,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        notifications.take(6).forEach { notif ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNotificationClick(notif) },
                                color = if (notif.isRead) Slate50 else Emerald50,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (notif.isRead) Slate200 else Emerald600.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = notif.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (notif.isRead) Slate800 else Emerald900
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = notif.message,
                                        fontSize = 11.5.sp,
                                        color = Slate600
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
