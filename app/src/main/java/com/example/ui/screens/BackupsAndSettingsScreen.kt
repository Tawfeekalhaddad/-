package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel

@Composable
fun BackupsAndSettingsScreen(
    viewModel: CharityViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isMasked by viewModel.maskSensitiveData.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
            .padding(16.dp)
    ) {
        Text(
            text = "النسخ الاحتياطي وإعدادات المنظومة والأمان",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = Emerald900
        )
        Text(
            text = "إدارة البيانات، الأمان والتشفير، والنسخ الاحتياطي لقاعدة البيانات",
            fontSize = 11.5.sp,
            color = Gold700
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Charity Institutional Identity Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("بيانات الجمعية والترخيص الرسمي", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                        DetailRow("اسم المؤسسة", "جمعية خيرر بلدنا للتنمية المستدامة")
                        DetailRow("نطاق العمل", "الفيوم - جمهورية مصر العربية")
                        DetailRow("طبيعة النشاط", "تنموي، خيري، اجتماعي، تمكين اقتصادي")
                        DetailRow("المستخدم الحالي", "${currentUser?.name} (${currentUser?.role})")
                    }
                }
            }

            // 2. Backup & Export Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Backup, contentDescription = null, tint = Emerald700)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("النسخ الاحتياطي المشفر لقاعدة البيانات", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "يتيح النظام تصدير وتوليد نسخة احتياطية كاملة JSON تتضمن كافة سجلات المستفيدين والأقسام والمساعدات وسجلات الرقابة لاسترجاعها بأمان.",
                            fontSize = 12.sp,
                            color = Slate600,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.exportBackup() },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Gold400)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد وتصدير نسخة احتياطية فورية (JSON Backup)")
                        }
                    }
                }
            }

            // 3. Privacy & Security Settings Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("الأمان والخصوصية وحماية البيانات الحساسة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("حجب الأرقام القومية وأرقام الهواتف تلقائياً", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                Text("حماية خصوصية المستفيدين عند العرض أمام الزوار أو الشاشات المشتركة", fontSize = 11.sp, color = Slate500)
                            }
                            Switch(
                                checked = isMasked,
                                onCheckedChange = { viewModel.toggleSensitiveDataMask() },
                                colors = SwitchDefaults.colors(checkedThumbColor = Emerald700, checkedTrackColor = Emerald100)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.openChangePasswordDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold600),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.LockReset, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تغيير كلمة المرور الخاصة بحسابي")
                        }
                    }
                }
            }
        }
    }
}
