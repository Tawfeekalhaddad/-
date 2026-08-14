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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AidSectionEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SectionsScreen(
    viewModel: CharityViewModel
) {
    val sections by viewModel.allSections.collectAsState()
    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale("ar", "EG")) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddSection() },
                containerColor = Emerald800,
                contentColor = PureWhite,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Gold400) },
                text = { Text("إضافة قسم تنموي جديد", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceCanvas)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header stats
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Emerald800),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("إجمالي الأقسام", color = Emerald100, fontSize = 11.5.sp)
                        Text("${sections.size} قسم", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    VerticalDivider(modifier = Modifier.height(28.dp), color = PureWhite.copy(alpha = 0.2f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الأقسام الفعالة", color = Emerald100, fontSize = 11.5.sp)
                        Text("${sections.count { it.isActive }} نشط", color = Gold400, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "قائمة الأقسام التنموية والمساعدات المعتمدة (16 قسم):",
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = Slate800
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sections, key = { it.id }) { section ->
                    SectionItemCard(
                        section = section,
                        currencyFormatter = currencyFormatter,
                        onEdit = { viewModel.openAddSection(section) },
                        onToggleActive = {
                            viewModel.saveSection(section.copy(isActive = !section.isActive))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SectionItemCard(
    section: AidSectionEntity,
    currencyFormatter: NumberFormat,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (section.isActive) Emerald100 else Slate200),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = null,
                            tint = if (section.isActive) Emerald800 else Slate600,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = section.nameAr,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "الرمز: ${section.code}",
                            fontSize = 10.5.sp,
                            color = Slate500
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = section.isActive,
                        onCheckedChange = { onToggleActive() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Emerald700,
                            checkedTrackColor = Emerald100
                        )
                    )
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = Slate600, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (section.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = section.description,
                    fontSize = 11.5.sp,
                    color = Slate600,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Budget vs Disbursed Progress
            Surface(
                color = Slate50,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "المصروف: ${currencyFormatter.format(section.disbursedAmount)} ج",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold800
                        )
                        Text(
                            text = "الميزانية: ${currencyFormatter.format(section.allocatedBudget)} ج",
                            fontSize = 11.5.sp,
                            color = Slate600
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val progress = if (section.allocatedBudget > 0) {
                        (section.disbursedAmount / section.allocatedBudget).toFloat().coerceIn(0f, 1f)
                    } else 0f

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Emerald700,
                        trackColor = Slate200
                    )
                }
            }
        }
    }
}
