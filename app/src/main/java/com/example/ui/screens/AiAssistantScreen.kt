package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel

@Composable
fun AiAssistantScreen(
    viewModel: CharityViewModel
) {
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    var selectedBeneficiaryId by remember { mutableStateOf<Long?>(beneficiaries.firstOrNull()?.id) }

    val aiAssessment by viewModel.aiAssessment.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Gold600,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "المساعد الذكي لبحث الحالات والتمكين (Gemini AI)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Emerald900
                )
                Text(
                    text = "تقييم درجات الاستحقاق، اقتراح موازنات المساعدات، وخطط التمكين المستدام",
                    fontSize = 11.sp,
                    color = Gold700
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Case Selector Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "اختر المستفيد للتحليل الاجتماعي الشامل:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate800
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        beneficiaries.take(5).forEach { ben ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedBeneficiaryId == ben.id,
                                    onClick = { selectedBeneficiaryId = ben.id }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "${ben.fullName} (${ben.beneficiaryNumber})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Slate900
                                    )
                                    Text(
                                        text = "${ben.needType} • الدخل: ${ben.averageIncome} ج • الأسرة: ${ben.familyCount} أفراد",
                                        fontSize = 11.sp,
                                        color = Slate500
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val targetBen = beneficiaries.find { it.id == selectedBeneficiaryId }
                                if (targetBen != null) {
                                    viewModel.requestAiAssessment(targetBen, emptyList())
                                }
                            },
                            enabled = !isAiLoading && selectedBeneficiaryId != null,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isAiLoading) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Analytics, contentDescription = null, tint = Gold400)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إجراء التقييم التلقائي وتوليد التقرير", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Results Card
            if (aiAssessment != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Emerald50),
                        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تقرير التقييم الصادر عن المساعد الذكي",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Emerald900
                                )
                                Button(
                                    onClick = { viewModel.showToast("تم نسخ التقييم لمذكرة مجلس الإدارة") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("نسخ التقرير", fontSize = 11.sp)
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Emerald200)

                            Text(
                                text = aiAssessment!!,
                                fontSize = 13.sp,
                                color = Slate800,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
