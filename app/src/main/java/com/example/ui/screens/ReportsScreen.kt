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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.CharityViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: CharityViewModel
) {
    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val aids by viewModel.allAidRecords.collectAsState()
    val sections by viewModel.allSections.collectAsState()
    val totalDisbursed by viewModel.totalDisbursedSum.collectAsState()

    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale("ar", "EG")) }

    val totalFamilies = beneficiaries.size
    val totalPeople = beneficiaries.sumOf { it.familyCount }
    val totalChildren = beneficiaries.sumOf { it.childrenCount }
    val totalAidsDisbursed = aids.count { it.status == "DISBURSED" }
    val disbursedTotal = totalDisbursed ?: 0.0

    // Grouping stats
    val governorateDistribution = remember(beneficiaries) {
        beneficiaries.groupBy { it.governorate }.mapValues { it.value.size }
    }

    val needTypeDistribution = remember(beneficiaries) {
        beneficiaries.groupBy { it.needType }.mapValues { it.value.size }
    }

    val sectionAidDisbursements = remember(aids) {
        aids.filter { it.status == "DISBURSED" }
            .groupBy { it.sectionName }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "التقارير والإحصائيات الدورية",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Emerald900
                )
                Text(
                    text = "مؤشرات الأداء التنموي وشمولية الدعم المجتمعي",
                    fontSize = 11.5.sp,
                    color = Gold700
                )
            }

            Button(
                onClick = {
                    viewModel.showToast("تم توليد تقرير الأداء الشامل بنجاح بصيغة رقمية")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = Gold400)
                Spacer(modifier = Modifier.width(4.dp))
                Text("تصدير التقرير", fontSize = 11.5.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Core Summary Metrics
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("الملخص الإجمالي للجمعية", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            ReportStatPill("إجمالي الأسر", "$totalFamilies أسرة", Emerald700)
                            ReportStatPill("إجمالي الأفراد", "$totalPeople فرداً", Gold700)
                            ReportStatPill("الأطفال المعالين", "$totalChildren طفلاً", Color(0xFF2563EB))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            color = Slate50,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("إجمالي المبالغ المصروفة فعلياً", fontSize = 11.sp, color = Slate600)
                                    Text(
                                        "${currencyFormatter.format(disbursedTotal)} جنيه مصري",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Gold800
                                    )
                                }
                                Surface(
                                    color = Emerald100,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "$totalAidsDisbursed عملية صرف",
                                        color = Emerald800,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Aid Disbursed by Section Breakdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("توزيع المساعدات المصروفة حسب الأقسام التنموية", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                        sectionAidDisbursements.forEach { (secName, amount) ->
                            val percent = if (disbursedTotal > 0) (amount / disbursedTotal).toFloat() else 0f
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(secName, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Slate800)
                                    Text(
                                        "${currencyFormatter.format(amount)} ج (${String.format("%.0f%%", percent * 100)})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Gold800
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { percent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Emerald700,
                                    trackColor = Slate100
                                )
                            }
                        }
                    }
                }
            }

            // 3. Geographic Distribution
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("التغطية الجغرافية ومراكز المستفيدين", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald900)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Slate100)

                        governorateDistribution.forEach { (gov, count) ->
                            val percent = if (totalFamilies > 0) (count.toFloat() / totalFamilies) else 0f
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(gov, fontSize = 12.sp, color = Slate800, fontWeight = FontWeight.Medium)
                                Text("$count أسرة (${String.format("%.0f%%", percent * 100)})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Emerald800)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportStatPill(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 11.sp, color = Slate500)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
