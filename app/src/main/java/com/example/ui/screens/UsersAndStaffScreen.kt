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
import com.example.data.local.entity.MembershipRequestEntity
import com.example.data.local.entity.UserEntity
import com.example.ui.components.UserRoleBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UsersAndStaffScreen(
    viewModel: CharityViewModel
) {
    val users by viewModel.allUsers.collectAsState()
    val membershipRequests by viewModel.membershipRequests.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("فريق العمل ومجلس الإدارة (${users.size})", "طلبات الانضمام والتطوع (${membershipRequests.size})")

    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    Scaffold(
        floatingActionButton = {
            if (selectedTab == 0 && currentUser?.role == "SUPER_ADMIN") {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddUser() },
                    containerColor = Emerald800,
                    contentColor = PureWhite,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Gold400) },
                    text = { Text("إضافة موظف / مستخدم", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceCanvas)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                contentColor = Emerald800,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                // Users list
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(users, key = { it.id }) { user ->
                        UserCard(
                            user = user,
                            isSelf = user.id == currentUser?.id,
                            canManage = currentUser?.role == "SUPER_ADMIN",
                            onToggleStatus = { viewModel.toggleUserStatus(user) }
                        )
                    }
                }
            } else {
                // Membership requests list
                if (membershipRequests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("لا توجد طلبات انضمام جديدة حالياً", color = Slate500, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(membershipRequests, key = { it.id }) { req ->
                            MembershipRequestCard(
                                req = req,
                                dateFormatter = dateFormatter,
                                onUpdateStatus = { s -> viewModel.updateMembershipRequestStatus(req, s) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserCard(
    user: UserEntity,
    isSelf: Boolean,
    canManage: Boolean,
    onToggleStatus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (user.status == "ACTIVE") Emerald100 else Slate200),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = if (user.status == "ACTIVE") Emerald800 else Slate600,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                        if (isSelf) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(color = Gold100, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = "أنت",
                                    color = Gold800,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = user.email,
                        fontSize = 11.5.sp,
                        color = Slate600
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    UserRoleBadge(role = user.role)
                }
            }

            if (canManage && !isSelf) {
                Button(
                    onClick = onToggleStatus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.status == "ACTIVE") Color(0xFFFEF2F2) else Emerald100,
                        contentColor = if (user.status == "ACTIVE") Color(0xFFDC2626) else Emerald800
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(if (user.status == "ACTIVE") "إيقاف" else "تفعيل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MembershipRequestCard(
    req: MembershipRequestEntity,
    dateFormatter: SimpleDateFormat,
    onUpdateStatus: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = req.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Text(text = "${req.email} • ${req.phone}", fontSize = 11.5.sp, color = Slate600)
                }
                Surface(
                    color = when (req.status) {
                        "PENDING" -> Gold100
                        "APPROVED" -> Emerald100
                        else -> Color(0xFFFEF2F2)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = when (req.status) {
                            "PENDING" -> "قيد المراجعة"
                            "APPROVED" -> "تم القبول"
                            else -> "مرفوض"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (req.status) {
                            "PENDING" -> Gold800
                            "APPROVED" -> Emerald800
                            else -> Color(0xFFDC2626)
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (req.reason.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Slate50,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "الخبرات ومجال الرغبة: ${req.reason}",
                        fontSize = 11.5.sp,
                        color = Slate700,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            if (req.status == "PENDING") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onUpdateStatus("REJECTED") }) {
                        Text("رفض الطلب", color = Color(0xFFDC2626), fontSize = 11.5.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { onUpdateStatus("APPROVED") },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("موافقة واعتماد العضوية", fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}
