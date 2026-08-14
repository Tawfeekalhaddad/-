package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AidSectionEntity
import com.example.ui.theme.Emerald700

@Composable
fun AddSectionDialog(
    isOpen: Boolean,
    editingSection: AidSectionEntity?,
    onSave: (AidSectionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val isEdit = editingSection != null

    var nameAr by remember { mutableStateOf(editingSection?.nameAr ?: "") }
    var code by remember { mutableStateOf(editingSection?.code ?: "") }
    var description by remember { mutableStateOf(editingSection?.description ?: "") }
    var budget by remember { mutableStateOf((editingSection?.allocatedBudget ?: 50000.0).toString()) }

    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Category, contentDescription = null, tint = Emerald700)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEdit) "تعديل بيانات القسم التنموي" else "إضافة قسم تنموي / مساعدات جديد",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("اسم القسم باللغة العربية *") },
                    placeholder = { Text("مثال: قسم كفالة الأيتام") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("رمز القسم *") },
                        placeholder = { Text("ORPHAN") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text("الميزانية المخصصة (ج)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف أهداف القسم وشروط الصرف") },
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
                    if (nameAr.isBlank() || code.isBlank()) {
                        errorText = "يرجى تعبئة اسم القسم والرمز التعريفي"
                        return@Button
                    }
                    val sec = (editingSection ?: AidSectionEntity(
                        nameAr = nameAr,
                        code = code
                    )).copy(
                        nameAr = nameAr.trim(),
                        code = code.trim().uppercase(),
                        description = description.trim(),
                        allocatedBudget = budget.toDoubleOrNull() ?: 0.0
                    )
                    onSave(sec)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
            ) {
                Text(if (isEdit) "حفظ التعديلات" else "إضافة القسم")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun AddUserDialog(
    isOpen: Boolean,
    onSave: (name: String, email: String, phone: String, pass: String, role: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("DATA_ENTRY") }

    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Emerald700)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إنشاء حساب مستخدم / موظف جديد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم رباعي *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الهاتف") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Text("الدور والصلاحيات:", fontSize = 11.5.sp)
                val roles = listOf(
                    "SUPER_ADMIN" to "مدير عام",
                    "MANAGER" to "مدير مساعدات",
                    "DATA_ENTRY" to "مدخل بيانات",
                    "VIEWER" to "مشاهد فقط"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    roles.forEach { (r, label) ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(label, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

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
                    if (name.isBlank() || email.isBlank() || password.length < 6) {
                        errorText = "يرجى تعبئة كافة الحقول وكلمة المرور 6 خانات على الأقل"
                        return@Button
                    }
                    onSave(name.trim(), email.trim(), phone.trim(), password, role)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
            ) {
                Text("إنشاء الحساب")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
