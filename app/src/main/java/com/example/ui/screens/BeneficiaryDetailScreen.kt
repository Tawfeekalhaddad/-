package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.BeneficiaryDocumentEntity
import com.example.data.local.entity.FamilyMemberEntity
import com.example.ui.components.*
import com.example.ui.model.AppScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BeneficiaryDetailScreen(
    viewModel: CharityViewModel
) {
    val beneficiary by viewModel.currentBeneficiary.collectAsState()
    val familyMembers by viewModel.currentBeneficiaryFamily.collectAsState()
    val aidRecords by viewModel.currentBeneficiaryAids.collectAsState()
    val documents by viewModel.currentBeneficiaryDocs.collectAsState()
    val isMasked by viewModel.maskSensitiveData.collectAsState()
    val aiAssessment by viewModel.aiAssessment.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "البيانات الشاملة",
        "أفراد الأسرة (${familyMembers.size})",
        "سجل المساعدات (${aidRecords.size})",
        "المستندات (${documents.size})",
        "التقييم الذكي (AI)"
    )

    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale("ar", "EG")) }
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    var showAddDocDialog by remember { mutableStateOf(false) }

    if (beneficiary == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Emerald800)
        }
        return
    }

    val ben = beneficiary!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // Top Profile Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PureWhite,
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Back bar and actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.BENEFICIARIES) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة للقائمة",
                            tint = Emerald800
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = { viewModel.openAddAid(ben) },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold600),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("صرف مساعدة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        FilledTonalIconButton(
                            onClick = { viewModel.openAddBeneficiary(ben) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "تعديل البيانات", tint = Emerald800)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Profile identity row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (ben.gender == "FEMALE") listOf(Gold400, Gold600) else listOf(Emerald600, Emerald800)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (ben.gender == "FEMALE") Icons.Default.Woman else Icons.Default.Man,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = ben.fullName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            BeneficiaryStatusBadge(status = ben.status)
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "رقم الملف: ${ben.beneficiaryNumber}",
                                color = Emerald800,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("•", color = Slate400)
                            Text(
                                text = ben.needType,
                                color = Gold800,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sensitive Mask row with fast eye toggle
                Surface(
                    color = Slate50,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MaskedDataText(
                            label = "الرقم القومي",
                            value = ben.nationalId,
                            isMasked = isMasked,
                            isNationalId = true,
                            fontSize = 12
                        )

                        MaskedDataText(
                            label = "الهاتف",
                            value = ben.phone,
                            isMasked = isMasked,
                            fontSize = 12
                        )
                    }
                }
            }

            // Scrollable Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = PureWhite,
                contentColor = Emerald800,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Emerald700
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == index) Emerald800 else Slate600
                            )
                        }
                    )
                }
            }
        }

        // Tab Content Pages
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            when (selectedTab) {
                0 -> BasicInfoTab(ben, currencyFormatter, dateFormatter)
                1 -> FamilyMembersTab(familyMembers, onAddMember = { viewModel.openAddFamily() }, onDeleteMember = { viewModel.deleteFamilyMember(it) })
                2 -> AidHistoryTab(aidRecords, currencyFormatter, dateFormatter, onAddAid = { viewModel.openAddAid(ben) }, onUpdateStatus = { r, s -> viewModel.updateAidStatus(r, s) })
                3 -> DocumentsTab(documents, onOpenDoc = { doc -> viewModel.openLightbox(doc.title, doc.docType, doc.docType, doc.fileUriOrPath) }, onAddDoc = { showAddDocDialog = true }, onDeleteDoc = { viewModel.deleteDocument(it) })
                4 -> AiAssessmentTab(ben, familyMembers, aiAssessment, isAiLoading, onGenerate = { viewModel.requestAiAssessment(ben, familyMembers) })
            }
        }
    }

    // Add Document Dialog
    if (showAddDocDialog) {
        var docTitle by remember { mutableStateOf("") }
        var docType by remember { mutableStateOf("ID_FRONT") }

        AlertDialog(
            onDismissRequest = { showAddDocDialog = false },
            title = {
                Text("إرفاق مستند أو صورة للمستفيد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("عنوان / اسم المستند") },
                        placeholder = { Text("مثال: بطاقة الرقم القومي (وجه)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("نوع المستند:", fontSize = 12.sp, color = Slate700)
                    Spacer(modifier = Modifier.height(4.dp))
                    val types = listOf(
                        "ID_FRONT" to "بطاقة الرقم القومي (وجه)",
                        "ID_BACK" to "بطاقة الرقم القومي (ظهر)",
                        "MEDICAL_REPORT" to "تقرير طبي / كشف",
                        "INCOME_PROOF" to "إثبات دخل / معاش",
                        "HOUSING_PHOTO" to "صورة المسكن / البحث الميداني"
                    )
                    types.forEach { (type, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { docType = type }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = docType == type, onClick = { docType = type })
                            Text(label, fontSize = 12.sp, color = Slate800)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (docTitle.isNotBlank()) {
                            viewModel.uploadDocument(
                                BeneficiaryDocumentEntity(
                                    beneficiaryId = ben.id,
                                    title = docTitle,
                                    docType = docType,
                                    fileUriOrPath = "khair_secure_store://docs/${ben.beneficiaryNumber}/${System.currentTimeMillis()}.pdf"
                                )
                            )
                            showAddDocDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                ) {
                    Text("حفظ المستند المشفر")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDocDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun BasicInfoTab(
    ben: com.example.data.local.entity.BeneficiaryEntity,
    currencyFormatter: NumberFormat,
    dateFormatter: SimpleDateFormat
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Social & Housing Details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("البيانات الاجتماعية والسكنية", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                    DetailRow("الحالة الاجتماعية", ben.maritalStatus)
                    DetailRow("عدد أفراد الأسرة", "${ben.familyCount} أفراد")
                    DetailRow("عدد الأبناء المعالين", "${ben.childrenCount} أطفال")
                    DetailRow("الحالة السكنية", ben.livingCondition)
                    DetailRow("العنوان بالتفصيل", "${ben.governorate} - ${ben.cityDistrict} - ${ben.region}\n${ben.detailedAddress}")
                }
            }
        }

        // 2. Financial & Income Details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("الوضع المالي ومصادر الدخل", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                    DetailRow("مصدر الدخل", ben.incomeSource)
                    DetailRow("متوسط الدخل الشهري", "${currencyFormatter.format(ben.averageIncome)} جنيه مصري")
                    DetailRow("نصيب الفرد التقديري", "${currencyFormatter.format(if (ben.familyCount > 0) ben.averageIncome / ben.familyCount else ben.averageIncome)} ج / شهرياً")
                    DetailRow("نوع الاحتياج الأساسي", ben.needType)
                }
            }
        }

        // 3. Social Research Notes & Audit
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("تقرير البحث الاجتماعي والملاحظات", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                    Text(
                        text = ben.notes.ifEmpty { "لا توجد ملاحظات بحث إضافية مسجلة." },
                        fontSize = 12.5.sp,
                        color = Slate700,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Slate100)
                    Spacer(modifier = Modifier.height(6.dp))

                    DetailRow("مسؤول التسجيل", ben.registeredBy)
                    DetailRow("تاريخ التسجيل بالمنظومة", dateFormatter.format(Date(ben.createdAt)))
                    DetailRow("آخر تحديث بواسطة", "${ben.lastModifiedBy} (${dateFormatter.format(Date(ben.updatedAt))})")
                }
            }
        }
    }
}

@Composable
fun FamilyMembersTab(
    members: List<FamilyMemberEntity>,
    onAddMember: () -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأفراد التابعين للأسرة المعالة (${members.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate800
                )

                Button(
                    onClick = onAddMember,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة فرد", fontSize = 11.sp)
                }
            }
        }

        if (members.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لم يتم تسجيل أفراد أسرة تابعين حتى الآن", color = Slate500, fontSize = 12.5.sp)
                }
            }
        } else {
            items(members) { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = member.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Emerald100,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = member.relationship,
                                        color = Emerald800,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "التعليم: ${member.educationLevel} • العمل: ${member.jobStatus}",
                                fontSize = 11.5.sp,
                                color = Slate600
                            )
                            if (member.healthNotes.isNotEmpty()) {
                                Text(
                                    text = "الحالة الصحية: ${member.healthNotes}",
                                    fontSize = 11.sp,
                                    color = Gold800
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteMember(member) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFDC2626))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AidHistoryTab(
    aids: List<com.example.data.local.entity.AidRecordEntity>,
    currencyFormatter: NumberFormat,
    dateFormatter: SimpleDateFormat,
    onAddAid: () -> Unit,
    onUpdateStatus: (com.example.data.local.entity.AidRecordEntity, String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سجل المساعدات المصروفة والمجدولة (${aids.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate800
                )

                Button(
                    onClick = onAddAid,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold600),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تسجيل مساعدة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (aids.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد سجلات مساعدة مسجلة لهذا المستفيد", color = Slate500, fontSize = 12.5.sp)
                }
            }
        } else {
            items(aids) { aid ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = aid.sectionName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Emerald900
                                )
                                Text(
                                    text = "رقم السجل: ${aid.recordNumber}",
                                    fontSize = 10.5.sp,
                                    color = Slate500
                                )
                            }
                            AidStatusBadge(status = aid.status)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Slate100)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "القيمة: ${currencyFormatter.format(aid.amount)} ج",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Gold800
                            )
                            Text(
                                text = "التاريخ: ${dateFormatter.format(Date(aid.aidDate))}",
                                fontSize = 11.5.sp,
                                color = Slate600
                            )
                        }

                        if (aid.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ملاحظات: ${aid.notes}",
                                fontSize = 11.sp,
                                color = Slate600
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Quick Status Update workflow
                        if (aid.status == "UNDER_REVIEW") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { onUpdateStatus(aid, "APPROVED") }) {
                                    Text("اعتماد للصرف", color = Emerald700, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { onUpdateStatus(aid, "DISBURSED") }) {
                                    Text("تم الصرف فوراً", color = Gold700, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else if (aid.status == "APPROVED") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { onUpdateStatus(aid, "DISBURSED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("تأكيد الصرف والتسليم", fontSize = 11.sp)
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
fun DocumentsTab(
    docs: List<BeneficiaryDocumentEntity>,
    onOpenDoc: (BeneficiaryDocumentEntity) -> Unit,
    onAddDoc: () -> Unit,
    onDeleteDoc: (BeneficiaryDocumentEntity) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأرشيف الرقمي والوثائق المشفرة (${docs.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate800
                )

                Button(
                    onClick = onAddDoc,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إرفاق وثيقة", fontSize = 11.sp)
                }
            }
        }

        if (docs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد مستندات أو صور مرفقة", color = Slate500, fontSize = 12.5.sp)
                }
            }
        } else {
            items(docs) { doc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDoc(doc) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Emerald50),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = null,
                                    tint = Emerald800,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = doc.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "نوع: ${doc.docType} • رفع بواسطة: ${doc.uploadedBy}",
                                    fontSize = 10.5.sp,
                                    color = Slate500
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onOpenDoc(doc) }) {
                                Icon(Icons.Default.Fullscreen, contentDescription = "معاينة", tint = Emerald700)
                            }
                            IconButton(onClick = { onDeleteDoc(doc) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiAssessmentTab(
    ben: com.example.data.local.entity.BeneficiaryEntity,
    family: List<FamilyMemberEntity>,
    assessment: String?,
    isLoading: Boolean,
    onGenerate: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Gold400.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Gold600,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "المساعد الذكي لتقييم الحالات (Gemini)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Emerald900
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "يقوم نموذج الذكاء الاصطناعي بتحليل البيانات الاجتماعية والاقتصادية للأسرة واحتساب درجة الأولوية واقتراح حزمة المساعدات التنموية الأنسب.",
                        fontSize = 12.sp,
                        color = Slate600,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onGenerate,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Default.Analytics, contentDescription = null, tint = Gold400)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (assessment == null) "بدء التقييم الذكي التلقائي للحالة" else "إعادة تقييم الحالة الآن",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }

        if (assessment != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Emerald50),
                    border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "نتائج وتوصيات التقييم الاجتماعي التلقائي",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = Emerald900
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Emerald200)

                        Text(
                            text = assessment,
                            fontSize = 12.5.sp,
                            color = Slate800,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Slate600, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(text = value, color = Slate900, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
    }
}
