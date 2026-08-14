package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.AidSectionEntity
import com.example.data.local.entity.BeneficiaryEntity
import com.example.ui.theme.Emerald700

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBeneficiaryDialog(
    isOpen: Boolean,
    editingBeneficiary: BeneficiaryEntity?,
    sections: List<AidSectionEntity>,
    onSave: (BeneficiaryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val isEdit = editingBeneficiary != null

    var fullName by remember { mutableStateOf(editingBeneficiary?.fullName ?: "") }
    var nationalId by remember { mutableStateOf(editingBeneficiary?.nationalId ?: "") }
    var phone by remember { mutableStateOf(editingBeneficiary?.phone ?: "") }
    var secondPhone by remember { mutableStateOf(editingBeneficiary?.altPhone ?: "") }
    var gender by remember { mutableStateOf(editingBeneficiary?.gender ?: "MALE") }
    var maritalStatus by remember { mutableStateOf(editingBeneficiary?.maritalStatus ?: "متزوج") }

    var governorate by remember { mutableStateOf(editingBeneficiary?.governorate ?: "الفيوم") }
    var cityDistrict by remember { mutableStateOf(editingBeneficiary?.cityDistrict ?: "مركز إطسا") }
    var region by remember { mutableStateOf(editingBeneficiary?.region ?: "قرية قصر الباسل") }
    var detailedAddress by remember { mutableStateOf(editingBeneficiary?.detailedAddress ?: "") }

    var familyCount by remember { mutableStateOf((editingBeneficiary?.familyCount ?: 4).toString()) }
    var childrenCount by remember { mutableStateOf((editingBeneficiary?.childrenCount ?: 2).toString()) }
    var averageIncome by remember { mutableStateOf((editingBeneficiary?.averageIncome ?: 1500.0).toString()) }
    var incomeSource by remember { mutableStateOf(editingBeneficiary?.incomeSource ?: "عمالة يومية غير منتظمة") }
    var livingCondition by remember { mutableStateOf(editingBeneficiary?.livingCondition ?: "إيجار قديم - سقف يحتاج ترميم") }

    var needType by remember { mutableStateOf(editingBeneficiary?.needType ?: "كفالة شهرية ودعم غذائي") }
    var selectedSectionId by remember { mutableStateOf(editingBeneficiary?.primarySectionId ?: (sections.firstOrNull()?.id ?: 1L)) }
    var status by remember { mutableStateOf(editingBeneficiary?.status ?: "UNDER_REVIEW") }
    var notes by remember { mutableStateOf(editingBeneficiary?.notes ?: "") }

    var validationError by remember { mutableStateOf<String?>(null) }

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
                // Dialog Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Emerald700
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEdit) "تعديل ملف المستفيد: ${editingBeneficiary?.fullName}" else "تسجيل ملف مستفيد وأسرة جديدة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Personal Identifiers
                    Text("1. البيانات الشخصية والتعريفية", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald700)

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("الاسم رباعي *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = nationalId,
                        onValueChange = { if (it.length <= 14) nationalId = it },
                        label = { Text("الرقم القومي (14 رقماً) *") },
                        supportingText = { Text("${nationalId.length} / 14 رقماً") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("رقم الهاتف الأساسي *") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = secondPhone,
                            onValueChange = { secondPhone = it },
                            label = { Text("هاتف إضافي / بديل") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Gender & Marital Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("النوع:", fontSize = 11.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = gender == "MALE", onClick = { gender = "MALE" })
                                Text("ذكر", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                RadioButton(selected = gender == "FEMALE", onClick = { gender = "FEMALE" })
                                Text("أنثى", fontSize = 12.sp)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("الحالة الاجتماعية:", fontSize = 11.sp)
                            // Quick chips for marital status
                            val maritalOptions = listOf("متزوج", "أرمل/ة", "مطلق/ة", "أعزب")
                            Row {
                                maritalOptions.take(2).forEach { opt ->
                                    FilterChip(
                                        selected = maritalStatus == opt,
                                        onClick = { maritalStatus = opt },
                                        label = { Text(opt, fontSize = 10.sp) },
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 2. Address & Geography
                    Text("2. العنوان والموقع الجغرافي", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald700)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = governorate,
                            onValueChange = { governorate = it },
                            label = { Text("المحافظة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = cityDistrict,
                            onValueChange = { cityDistrict = it },
                            label = { Text("المركز / المدينة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text("القرية / الحي / المنطقة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = detailedAddress,
                        onValueChange = { detailedAddress = it },
                        label = { Text("العنوان بالتفصيل وأقرب علامة مميزة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 3. Family & Financial
                    Text("3. بيانات الأسرة والوضع الاقتصادي", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald700)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = familyCount,
                            onValueChange = { familyCount = it },
                            label = { Text("عدد أفراد الأسرة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = childrenCount,
                            onValueChange = { childrenCount = it },
                            label = { Text("عدد الأبناء المعالين") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = averageIncome,
                            onValueChange = { averageIncome = it },
                            label = { Text("متوسط الدخل الشهري (ج)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = incomeSource,
                            onValueChange = { incomeSource = it },
                            label = { Text("مصدر الدخل") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = livingCondition,
                        onValueChange = { livingCondition = it },
                        label = { Text("الحالة السكنية (ملك، إيجار، سقف، مرافق)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 4. Need & Charity Category
                    Text("4. تصنيف المساعدة والبحث الميداني", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald700)

                    OutlinedTextField(
                        value = needType,
                        onValueChange = { needType = it },
                        label = { Text("نوع الاحتياج الأساسي") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Section Dropdown / Chips
                    Text("القسم التنموي المخصص:", fontSize = 11.5.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sections.take(4).forEach { sec ->
                            FilterChip(
                                selected = selectedSectionId == sec.id,
                                onClick = { selectedSectionId = sec.id },
                                label = { Text(sec.nameAr, fontSize = 10.5.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات الباحث الاجتماعي ولجنة المساعدات") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (fullName.isBlank()) {
                                validationError = "يرجى كتابة اسم المستفيد"
                                return@Button
                            }
                            if (nationalId.length != 14) {
                                validationError = "الرقم القومي يجب أن يتكون من 14 رقماً بالضبط"
                                return@Button
                            }
                            if (phone.isBlank()) {
                                validationError = "يرجى كتابة رقم الهاتف"
                                return@Button
                            }

                            val selectedSec = sections.find { it.id == selectedSectionId }
                            val secName = selectedSec?.nameAr ?: "كفالة الأسر الأولى بالرعاية"

                            val benToSave = (editingBeneficiary ?: BeneficiaryEntity(
                                beneficiaryNumber = "",
                                fullName = fullName,
                                nationalId = nationalId
                            )).copy(
                                fullName = fullName.trim(),
                                nationalId = nationalId.trim(),
                                phone = phone.trim(),
                                altPhone = secondPhone.trim(),
                                gender = gender,
                                maritalStatus = maritalStatus,
                                governorate = governorate.trim(),
                                cityDistrict = cityDistrict.trim(),
                                region = region.trim(),
                                detailedAddress = detailedAddress.trim(),
                                familyCount = familyCount.toIntOrNull() ?: 1,
                                childrenCount = childrenCount.toIntOrNull() ?: 0,
                                averageIncome = averageIncome.toDoubleOrNull() ?: 0.0,
                                incomeSource = incomeSource.trim(),
                                livingCondition = livingCondition.trim(),
                                needType = needType.trim(),
                                primarySectionId = selectedSectionId,
                                status = status,
                                notes = notes.trim()
                            )

                            onSave(benToSave)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                    ) {
                        Text(if (isEdit) "حفظ التعديلات" else "تسجيل المستفيد")
                    }
                }
            }
        }
    }
}
