package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AidRecordEntity
import com.example.data.local.entity.AidSectionEntity
import com.example.ui.components.AidStatusBadge
import com.example.ui.dialogs.AddSectionDialog
import com.example.ui.model.AidFilterState
import com.example.ui.model.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AidRecordsScreen(
    viewModel: CharityViewModel
) {
    val aids by viewModel.allAidRecords.collectAsState()
    val sections by viewModel.allSections.collectAsState()
    val filter by viewModel.aidFilter.collectAsState()

    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale("ar", "EG")) }
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    var showFilterSheet by remember { mutableStateOf(false) }

    val filteredAids = remember(aids, filter) {
        aids.filter { a ->
            val matchQuery = filter.searchQuery.isBlank() ||
                a.beneficiaryName.contains(filter.searchQuery, ignoreCase = true) ||
                a.recordNumber.contains(filter.searchQuery, ignoreCase = true) ||
                a.description.contains(filter.searchQuery, ignoreCase = true) ||
                a.aidType.contains(filter.searchQuery, ignoreCase = true)

            val matchSection = filter.selectedSectionId == null || a.sectionId == filter.selectedSectionId
            val matchStatus = filter.selectedStatus == null || a.status == filter.selectedStatus
            val matchPayment = filter.selectedPaymentMethod == null || a.paymentMethod == filter.selectedPaymentMethod

            matchQuery && matchSection && matchStatus && matchPayment
        }
    }

    val totalDisbursedFiltered = filteredAids
        .filter { it.status == "DISBURSED" }
        .sumOf { it.amount }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddAid() },
                containerColor = Gold600,
                contentColor = PureWhite,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.AddCard, contentDescription = null) },
                text = { Text("تسجيل وصرف مساعدة", fontWeight = FontWeight.Bold) }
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
            // Search & Filter Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = { q -> viewModel.updateAidFilter { copy(searchQuery = q) } },
                    placeholder = { Text("ابحث برقم السجل، اسم المستفيد، البند...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Emerald700) },
                    trailingIcon = {
                        if (filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateAidFilter { copy(searchQuery = "") } }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = Slate500)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                FilledTonalIconButton(
                    onClick = { showFilterSheet = !showFilterSheet },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "فلاتر", tint = Emerald800)
                }
            }

            // Expandable Filter Bar
            AnimatedVisibility(visible = showFilterSheet) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("فلترة حسب حالة المساعدة:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        val statuses = listOf(
                            null to "الكل",
                            "DISBURSED" to "تم الصرف",
                            "APPROVED" to "معتمدة",
                            "UNDER_REVIEW" to "قيد المراجعة"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(statuses) { (st, label) ->
                                FilterChip(
                                    selected = filter.selectedStatus == st,
                                    onClick = { viewModel.updateAidFilter { copy(selectedStatus = st) } },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("فلترة حسب القسم:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = filter.selectedSectionId == null,
                                    onClick = { viewModel.updateAidFilter { copy(selectedSectionId = null) } },
                                    label = { Text("جميع الأقسام", fontSize = 11.sp) }
                                )
                            }
                            items(sections) { sec ->
                                FilterChip(
                                    selected = filter.selectedSectionId == sec.id,
                                    onClick = { viewModel.updateAidFilter { copy(selectedSectionId = sec.id) } },
                                    label = { Text(sec.nameAr, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("عدد السجلات", fontSize = 11.sp, color = Slate600)
                        Text("${filteredAids.size} مساعدة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    }
                    VerticalDivider(modifier = Modifier.height(24.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("إجمالي المصروف المصفى", fontSize = 11.sp, color = Slate600)
                        Text(
                            "${currencyFormatter.format(totalDisbursedFiltered)} ج",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold700
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Aid List
            if (filteredAids.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد سجلات مساعدة مطابقة", color = Slate500, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredAids, key = { it.id }) { aid ->
                        AidRecordCard(
                            aid = aid,
                            currencyFormatter = currencyFormatter,
                            dateFormatter = dateFormatter,
                            onOpenBeneficiary = { viewModel.openBeneficiaryDetail(aid.beneficiaryId) },
                            onUpdateStatus = { s -> viewModel.updateAidStatus(aid, s) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AidRecordCard(
    aid: AidRecordEntity,
    currencyFormatter: NumberFormat,
    dateFormatter: SimpleDateFormat,
    onOpenBeneficiary: () -> Unit,
    onUpdateStatus: (String) -> Unit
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Emerald100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Emerald800, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = aid.beneficiaryName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900,
                            modifier = Modifier.clickable { onOpenBeneficiary() }
                        )
                        Text(
                            text = "${aid.sectionName} • ${aid.recordNumber}",
                            fontSize = 11.sp,
                            color = Slate600
                        )
                    }
                }

                AidStatusBadge(status = aid.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = Slate50,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("القيمة المصروفة:", fontSize = 10.5.sp, color = Slate500)
                        Text(
                            "${currencyFormatter.format(aid.amount)} جنيه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Gold800
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("طريقة الصرف:", fontSize = 10.5.sp, color = Slate500)
                        Text(
                            when (aid.paymentMethod) {
                                "CASH" -> "نقدي"
                                "BANK_TRANSFER" -> "تحويل بنكي"
                                "VODAFONE_CASH" -> "فودافون كاش"
                                "IN_KIND" -> "عيني"
                                else -> aid.paymentMethod
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Slate800
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التاريخ: ${dateFormatter.format(Date(aid.aidDate))} • المسؤول: ${aid.responsibleStaff}",
                    fontSize = 10.5.sp,
                    color = Slate500
                )

                if (aid.status == "UNDER_REVIEW") {
                    TextButton(onClick = { onUpdateStatus("DISBURSED") }) {
                        Text("صرف الآن", color = Emerald700, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
