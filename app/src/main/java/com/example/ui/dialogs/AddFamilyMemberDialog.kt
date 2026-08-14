package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.FamilyMemberEntity
import com.example.ui.theme.Emerald700

@Composable
fun AddFamilyMemberDialog(
    isOpen: Boolean,
    beneficiaryId: Long,
    onSave: (FamilyMemberEntity) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var name by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("ابن") }
    var nationalId by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("2014/05/10 (10 سنوات)") }
    var educationLevel by remember { mutableStateOf("ابتدائي") }
    var jobStatus by remember { mutableStateOf("طالب") }
    var healthNotes by remember { mutableStateOf("جيدة") }

    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GroupAdd, contentDescription = null, tint = Emerald700)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إضافة فرد أسرة تابع للمستفيد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("صلة القرابة:", fontSize = 11.5.sp)
                val relations = listOf("زوج/ة", "ابن", "ابنة", "والد/ة", "أخ/ت")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    relations.forEach { rel ->
                        FilterChip(
                            selected = relationship == rel,
                            onClick = { relationship = rel },
                            label = { Text(rel, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = nationalId,
                    onValueChange = { nationalId = it },
                    label = { Text("الرقم القومي / شهادة الميلاد") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text("تاريخ الميلاد / السن") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = educationLevel,
                        onValueChange = { educationLevel = it },
                        label = { Text("المستوى التعليمي") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = jobStatus,
                        onValueChange = { jobStatus = it },
                        label = { Text("العمل / الوظيفة") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = healthNotes,
                    onValueChange = { healthNotes = it },
                    label = { Text("الحالة الصحية / أمراض مزمنة إن وجدت") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorText = "يرجى كتابة اسم فرد الأسرة"
                        return@Button
                    }
                    onSave(
                        FamilyMemberEntity(
                            beneficiaryId = beneficiaryId,
                            name = name.trim(),
                            relationship = relationship,
                            nationalId = nationalId.trim(),
                            birthDate = birthDate.trim(),
                            educationLevel = educationLevel.trim(),
                            jobStatus = jobStatus.trim(),
                            healthNotes = healthNotes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
            ) {
                Text("إضافة الفرد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
