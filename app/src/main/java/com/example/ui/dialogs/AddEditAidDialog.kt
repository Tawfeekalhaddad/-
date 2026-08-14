package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.AidRecordEntity
import com.example.data.local.entity.AidSectionEntity
import com.example.data.local.entity.BeneficiaryEntity
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Gold700
import kotlinx.coroutines.launch

@Composable
fun AddEditAidDialog(
    isOpen: Boolean,
    preSelectedBeneficiary: BeneficiaryEntity?,
    beneficiaries: List<BeneficiaryEntity>,
    sections: List<AidSectionEntity>,
    onCheckWarning: suspend (Long, Long) -> String?,
    onSave: (AidRecordEntity) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val coroutineScope = rememberCoroutineScope()

    var selectedBeneficiary by remember {
        mutableStateOf(preSelectedBeneficiary ?: beneficiaries.firstOrNull())
    }
    var selectedSection by remember {
        mutableStateOf(sections.firstOrNull())
    }

    var amount by remember { mutableStateOf("1500") }
    var aidType by remember { mutableStateOf("مساعدة نقدية شهرية") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var status by remember { mutableStateOf("DISBURSED") }
    var receiptNumber by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var warningMessage by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // Run duplicate check whenever beneficiary or section changes
    LaunchedEffect(selectedBeneficiary?.id, selectedSection?.id) {
        val bId = selectedBeneficiary?.id
        val sId = selectedSection?.id
        if (bId != null && sId != null) {
            warningMessage = onCheckWarning(bId, sId)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AddCard,
                        contentDescription = null,
                        tint = Emerald700
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تسجيل وصرف مساعدة جديدة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Beneficiary Info
                    Text("1. المستفيد الموجه له المساعدة:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Emerald700)
                    if (preSelectedBeneficiary != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = preSelectedBeneficiary.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "رقم الملف: ${preSelectedBeneficiary.beneficiaryNumber} • الرقم القومي: ${preSelectedBeneficiary.nationalId}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // Dropdown or list chips for selection
                        Text("اختر المستفيد من القائمة:", fontSize = 11.sp)
                        beneficiaries.take(6).forEach { ben ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedBeneficiary?.id == ben.id) Emerald700 else Color.LightGray
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedBeneficiary?.id == ben.id,
                                        onClick = { selectedBeneficiary = ben }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${ben.fullName} (${ben.beneficiaryNumber})",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 2. Aid Section Selection
                    Text("2. القسم التنموي المانح:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Emerald700)
                    sections.take(8).chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            row.forEach { sec ->
                                FilterChip(
                                    selected = selectedSection?.id == sec.id,
                                    onClick = { selectedSection = sec },
                                    label = { Text(sec.nameAr, fontSize = 10.5.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 30-Day Duplicate Warning Alert
                    if (warningMessage != null) {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Gold700),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Gold700,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = warningMessage!!,
                                    color = Color(0xFF78350F),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 3. Amount & Type
                    Text("3. تفاصيل وقيمة المساعدة:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Emerald700)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("المبلغ (جنيه مصري) *") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = receiptNumber,
                            onValueChange = { receiptNumber = it },
                            label = { Text("رقم إيصال الصرف") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = aidType,
                        onValueChange = { aidType = it },
                        label = { Text("نوع / بند المساعدة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Payment Method & Status
                    Text("طريقة الصرف:", fontSize = 11.5.sp)
                    val methods = listOf(
                        "CASH" to "نقدي (خزينة)",
                        "BANK_TRANSFER" to "تحويل بنكي",
                        "VODAFONE_CASH" to "فودافون كاش",
                        "IN_KIND" to "عيني (سلع/مواد)"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        methods.forEach { (m, label) ->
                            FilterChip(
                                selected = paymentMethod == m,
                                onClick = { paymentMethod = m },
                                label = { Text(label, fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("حالة المساعدة:", fontSize = 11.5.sp)
                    val statuses = listOf(
                        "DISBURSED" to "تم الصرف فوراً",
                        "APPROVED" to "معتمدة للصرف لاحقاً",
                        "UNDER_REVIEW" to "قيد مراجعة اللجنة"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        statuses.forEach { (st, label) ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(label, fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات وقرار لجنة الصرف") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val ben = selectedBeneficiary
                            val sec = selectedSection
                            if (ben == null) {
                                errorText = "يرجى تحديد المستفيد"
                                return@Button
                            }
                            if (sec == null) {
                                errorText = "يرجى تحديد القسم التنموي"
                                return@Button
                            }
                            val amt = amount.toDoubleOrNull()
                            if (amt == null || amt <= 0) {
                                errorText = "يرجى إدخال مبلغ صحيح أكبر من الصفر"
                                return@Button
                            }

                            onSave(
                                AidRecordEntity(
                                    recordNumber = "",
                                    beneficiaryId = ben.id,
                                    beneficiaryName = ben.fullName,
                                    sectionId = sec.id,
                                    sectionName = sec.nameAr,
                                    aidType = aidType.trim(),
                                    description = if (receiptNumber.isNotBlank()) "إيصال: ${receiptNumber.trim()} - ${notes.trim()}" else notes.trim().ifEmpty { "صرف مساعدة ${aidType.trim()}" },
                                    amount = amt,
                                    paymentMethod = paymentMethod,
                                    notes = notes.trim(),
                                    status = status
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                    ) {
                        Text("تأكيد وحفظ سجل المساعدة")
                    }
                }
            }
        }
    }
}
