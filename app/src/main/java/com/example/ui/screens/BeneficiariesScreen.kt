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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.data.local.entity.BeneficiaryEntity
import com.example.data.security.SecurityHelper
import com.example.ui.components.BeneficiaryStatusBadge
import com.example.ui.components.MaskedDataText
import com.example.ui.model.BeneficiaryFilterState
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel

@Composable
fun BeneficiariesScreen(
    viewModel: CharityViewModel
) {
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val archivedBeneficiaries by viewModel.archivedBeneficiaries.collectAsState()
    val sections by viewModel.allSections.collectAsState()
    val filter by viewModel.benFilter.collectAsState()
    val isMasked by viewModel.maskSensitiveData.collectAsState()

    var showFiltersSheet by remember { mutableStateOf(false) }

    val activeList = if (filter.isArchived) archivedBeneficiaries else beneficiaries

    // Filter Logic
    val filteredList = remember(activeList, filter) {
        activeList.filter { ben ->
            val matchQuery = filter.searchQuery.isBlank() ||
                ben.fullName.contains(filter.searchQuery, ignoreCase = true) ||
                ben.nationalId.contains(filter.searchQuery) ||
                ben.beneficiaryNumber.contains(filter.searchQuery, ignoreCase = true) ||
                ben.phone.contains(filter.searchQuery)

            val matchSection = filter.selectedSectionId == null || ben.primarySectionId == filter.selectedSectionId
            val matchStatus = filter.selectedStatus == null || ben.status == filter.selectedStatus
            val matchGov = filter.selectedGovernorate == null || ben.governorate == filter.selectedGovernorate

            matchQuery && matchSection && matchStatus && matchGov
        }
    }

    // Pagination
    val totalItems = filteredList.size
    val totalPages = ((totalItems - 1) / filter.itemsPerPage) + 1
    val safePage = filter.currentPage.coerceIn(1, totalPages.coerceAtLeast(1))
    val paginatedList = filteredList
        .drop((safePage - 1) * filter.itemsPerPage)
        .take(filter.itemsPerPage)

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddBeneficiary() },
                containerColor = Emerald800,
                contentColor = PureWhite,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Gold400) },
                text = { Text("إضافة مستفيد جديد", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceCanvas)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Search and Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = { q ->
                        viewModel.updateBenFilter { copy(searchQuery = q, currentPage = 1) }
                    },
                    placeholder = { Text("ابحث بالاسم، الرقم القومي، رقم الملف، الهاتف...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Emerald700)
                    },
                    trailingIcon = {
                        if (filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                viewModel.updateBenFilter { copy(searchQuery = "", currentPage = 1) }
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = Slate500)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                FilledTonalIconButton(
                    onClick = { showFiltersSheet = !showFiltersSheet },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (showFiltersSheet) Icons.Default.FilterListOff else Icons.Default.Tune,
                        contentDescription = "الفلاتر المتقدمة",
                        tint = Emerald800
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        viewModel.updateBenFilter { copy(isArchived = !isArchived, currentPage = 1) }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (filter.isArchived) Icons.Default.Inventory else Icons.Outlined.Inventory2,
                        contentDescription = "الأرشيف",
                        tint = if (filter.isArchived) Gold700 else Slate700
                    )
                }
            }

            // Expandable Filter Panel
            AnimatedVisibility(visible = showFiltersSheet) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "فلاتر التخصيص والبحث المتقدم:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Slate800
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Status Filter Chips
                        Text("حالة المستفيد:", fontSize = 11.sp, color = Slate600)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val statuses = listOf(
                                null to "الكل",
                                "ACTIVE" to "نشط",
                                "APPROVED" to "معتمد",
                                "UNDER_REVIEW" to "قيد المراجعة",
                                "NEW" to "جديد",
                                "SUSPENDED" to "موقوف"
                            )
                            items(statuses) { (st, label) ->
                                val selected = filter.selectedStatus == st
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        viewModel.updateBenFilter { copy(selectedStatus = st, currentPage = 1) }
                                    },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Emerald100,
                                        selectedLabelColor = Emerald900
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Section Filter
                        Text("القسم التنموي الرئيسي:", fontSize = 11.sp, color = Slate600)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = filter.selectedSectionId == null,
                                    onClick = {
                                        viewModel.updateBenFilter { copy(selectedSectionId = null, currentPage = 1) }
                                    },
                                    label = { Text("جميع الأقسام", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Emerald100,
                                        selectedLabelColor = Emerald900
                                    )
                                )
                            }
                            items(sections) { sec ->
                                val selected = filter.selectedSectionId == sec.id
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        viewModel.updateBenFilter { copy(selectedSectionId = sec.id, currentPage = 1) }
                                    },
                                    label = { Text(sec.nameAr, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Emerald100,
                                        selectedLabelColor = Emerald900
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.updateBenFilter {
                                        BeneficiaryFilterState()
                                    }
                                }
                            ) {
                                Text("إعادة تعيين الفلاتر", color = Gold700, fontSize = 11.5.sp)
                            }

                            // Items per page selector
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("عرض: ", fontSize = 11.sp, color = Slate600)
                                listOf(10, 25, 50).forEach { size ->
                                    TextButton(
                                        onClick = {
                                            viewModel.updateBenFilter { copy(itemsPerPage = size, currentPage = 1) }
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            size.toString(),
                                            fontSize = 11.sp,
                                            fontWeight = if (filter.itemsPerPage == size) FontWeight.Bold else FontWeight.Normal,
                                            color = if (filter.itemsPerPage == size) Emerald800 else Slate600
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Results count and archive badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (filter.isArchived) "سجلات الأرشيف ($totalItems ملف)" else "نتائج البحث: $totalItems أسرة مسجلة",
                    color = Slate700,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )

                if (filter.isArchived) {
                    Surface(
                        color = Gold100,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "وضع الأرشيف مفعل",
                            color = Gold800,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Beneficiaries List
            if (paginatedList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لم يتم العثور على أي مستفيدين يطابقون شروط البحث",
                            color = Slate600,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(paginatedList, key = { it.id }) { ben ->
                        BeneficiaryCard(
                            beneficiary = ben,
                            isMasked = isMasked,
                            onClick = { viewModel.openBeneficiaryDetail(ben.id) },
                            onEdit = { viewModel.openAddBeneficiary(ben) },
                            onAddAid = { viewModel.openAddAid(ben) },
                            onArchive = { viewModel.archiveBeneficiary(ben.id) },
                            onRestore = { viewModel.restoreBeneficiary(ben.id) }
                        )
                    }

                    // Pagination Control Bar at bottom of list
                    item {
                        if (totalPages > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (safePage > 1) {
                                            viewModel.updateBenFilter { copy(currentPage = safePage - 1) }
                                        }
                                    },
                                    enabled = safePage > 1
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "السابق")
                                }

                                Text(
                                    text = "صفحة $safePage من $totalPages",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate700,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )

                                IconButton(
                                    onClick = {
                                        if (safePage < totalPages) {
                                            viewModel.updateBenFilter { copy(currentPage = safePage + 1) }
                                        }
                                    },
                                    enabled = safePage < totalPages
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "التالي")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BeneficiaryCard(
    beneficiary: BeneficiaryEntity,
    isMasked: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onAddAid: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Name, File Number & Status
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (beneficiary.gender == "FEMALE") Gold100 else Emerald100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (beneficiary.gender == "FEMALE") Icons.Default.Woman else Icons.Default.Man,
                            contentDescription = null,
                            tint = if (beneficiary.gender == "FEMALE") Gold800 else Emerald800,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = beneficiary.fullName,
                            color = Slate900,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = Slate100,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = beneficiary.beneficiaryNumber,
                                color = Emerald800,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                BeneficiaryStatusBadge(status = beneficiary.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body: National ID, Phone, Address, Family & Need
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate50, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MaskedDataText(
                        label = "الرقم القومي",
                        value = beneficiary.nationalId,
                        isMasked = isMasked,
                        isNationalId = true,
                        fontSize = 12
                    )

                    MaskedDataText(
                        label = "الهاتف",
                        value = beneficiary.phone,
                        isMasked = isMasked,
                        fontSize = 12
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "العنوان: ${beneficiary.governorate} - ${beneficiary.cityDistrict}",
                        fontSize = 11.5.sp,
                        color = Slate700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "الأسرة: ${beneficiary.familyCount} أفراد (${beneficiary.childrenCount} أطفال)",
                        fontSize = 11.5.sp,
                        color = Emerald800,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "نوع الاحتياج: ${beneficiary.needType}",
                    fontSize = 11.5.sp,
                    color = Gold800,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = Emerald700)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("فتح الملف الشامل", fontSize = 11.5.sp, color = Emerald800, fontWeight = FontWeight.Bold)
                }

                Row {
                    if (!beneficiary.isArchived) {
                        IconButton(onClick = onAddAid, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.AddCard, contentDescription = "صرف مساعدة", tint = Gold600, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = Slate600, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onArchive, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Archive, contentDescription = "أرشفة", tint = Slate500, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        IconButton(onClick = onRestore, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Unarchive, contentDescription = "استعادة", tint = Emerald700, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
