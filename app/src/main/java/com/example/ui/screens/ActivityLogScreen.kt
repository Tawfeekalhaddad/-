package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ActivityLogEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityLogScreen(
    viewModel: CharityViewModel
) {
    val logs by viewModel.activityLogs.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "سجل العمليات والرقابة الإدارية",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Emerald900
                )
                Text(
                    text = "توثيق فوري لجميع حركات الإدخال والتعديل والصرف والأرشفة",
                    fontSize = 11.5.sp,
                    color = Gold700
                )
            }

            Surface(
                color = Emerald100,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${logs.size} حركة مسجلة",
                    color = Emerald800,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("لا توجد حركات مسجلة في الأرشيف الرقابي", color = Slate500, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    ActivityLogItemCard(log = log, dateFormatter = dateFormatter)
                }
            }
        }
    }
}

@Composable
fun ActivityLogItemCard(
    log: ActivityLogEntity,
    dateFormatter: SimpleDateFormat
) {
    val (actionLabel, actionColor, icon) = when (log.actionType) {
        "CREATE" -> Triple("إضافة جديدة", Emerald700, Icons.Default.AddCircle)
        "UPDATE" -> Triple("تعديل بيانات", Color(0xFF2563EB), Icons.Default.Edit)
        "DISBURSE" -> Triple("صرف مساعدة", Gold700, Icons.Default.Paid)
        "ARCHIVE" -> Triple("أرشفة ملف", Color(0xFFD97706), Icons.Default.Archive)
        "RESTORE" -> Triple("استعادة ملف", Emerald700, Icons.Default.Unarchive)
        "DELETE" -> Triple("حذف", Color(0xFFDC2626), Icons.Default.Delete)
        "LOGIN" -> Triple("تسجيل دخول", Emerald800, Icons.Default.Login)
        "STATUS_CHANGE" -> Triple("تغيير حالة", Color(0xFF7C3AED), Icons.Default.SyncAlt)
        "BACKUP" -> Triple("نسخ احتياطي", Emerald800, Icons.Default.Backup)
        else -> Triple(log.actionType, Slate700, Icons.Default.Info)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(actionColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = actionColor, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = actionColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            color = actionColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = dateFormatter.format(Date(log.timestamp)),
                    fontSize = 10.5.sp,
                    color = Slate500
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = log.description,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Slate900
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "المستخدم المسؤول: ${log.userName} (${log.userRole})",
                fontSize = 11.sp,
                color = Slate600
            )

            if (log.newValue.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Slate50,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "تفاصيل الإجراء: ${log.newValue}",
                        fontSize = 11.sp,
                        color = Slate700,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        }
    }
}
