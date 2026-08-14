package com.example.data.gemini

import com.example.BuildConfig
import com.example.data.local.entity.BeneficiaryEntity
import com.example.data.local.entity.FamilyMemberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAidAssistant {

    private const val MODEL = "gemini-3.5-flash"
    private const val API_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeBeneficiaryCase(
        beneficiary: BeneficiaryEntity,
        familyMembers: List<FamilyMemberEntity>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val prompt = """
            أنت خبير التقييم الاجتماعي والتنموي في جمعية (خيرر بلدنا للتنمية المستدامة).
            قم بتحليل ملف الحالة الاجتماعية التالي بدقة واحترافية:
            
            - اسم المستفيد: ${beneficiary.fullName}
            - الحالة الاجتماعية: ${beneficiary.maritalStatus}
            - عدد أفراد الأسرة: ${beneficiary.familyCount} (الأبناء: ${beneficiary.childrenCount})
            - مصدر الدخل: ${beneficiary.incomeSource}
            - متوسط الدخل الشهري: ${beneficiary.averageIncome} جنيه
            - الحالة السكنية: ${beneficiary.livingCondition}
            - العنوان: ${beneficiary.governorate} - ${beneficiary.cityDistrict} - ${beneficiary.region}
            - نوع الاحتياج المسجل: ${beneficiary.needType}
            - ملاحظات إضافية: ${beneficiary.notes}
            
            أفراد الأسرة التابعين:
            ${familyMembers.joinToString("\n") { "- ${it.name} (${it.relationship}) - سن: ${it.birthDate} - تعليم: ${it.educationLevel} - عمل: ${it.jobStatus} - صحة: ${it.healthNotes}" }}
            
            المطلوب:
            1. تقييم درجة الأولوية والاستحقاق (من 1 إلى 100).
            2. حزمة المساعدات التنموية والإغاثية الموصى بها مع التقدير المالي المقترح.
            3. خطة تمكين اقتصادي مستدامة للأسرة للخروج من دائرة العوز.
            4. ملخص رسمي موجز للعرض على لجنة المساعدات بمجلس الإدارة.
            
            اجعل الإجابة باللغة العربية الفصحى، منظمة في نقاط أنيقة مع إيموجي خفيفة.
        """.trimIndent()

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Heuristic fallback for offline/instant evaluation
            return@withContext generateHeuristicAssessment(beneficiary, familyMembers)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("$API_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseText = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext generateHeuristicAssessment(beneficiary, familyMembers)
            }

            val root = JSONObject(responseText)
            val candidates = root.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val content = candidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text")

            text ?: generateHeuristicAssessment(beneficiary, familyMembers)
        } catch (e: Exception) {
            generateHeuristicAssessment(beneficiary, familyMembers)
        }
    }

    private fun generateHeuristicAssessment(
        b: BeneficiaryEntity,
        f: List<FamilyMemberEntity>
    ): String {
        val perCapita = if (b.familyCount > 0) b.averageIncome / b.familyCount else b.averageIncome
        val priorityScore = when {
            perCapita < 250 -> 95
            perCapita < 500 -> 85
            perCapita < 800 -> 72
            else -> 60
        }

        return """
            📋 **تقرير التقييم الاجتماعي التلقائي (منظومة خيرر بلدنا)**
            
            🎯 **درجة أولوية الاستحقاق:** $priorityScore / 100 (${if (priorityScore > 80) "أولوية قصوى وعاجلة" else "أولوية متوسطة"})
            
            📊 **المؤشرات الاجتماعية والاقتصادية:**
            • نصيب الفرد الشهري من الدخل: ${String.format("%.1f", perCapita)} جنيه مصري (تحت خط الكفاية).
            • عدد المعالين: ${b.childrenCount} أطفال ضمن أسرة مكونة من ${b.familyCount} أفراد.
            • الحالة السكنية: ${b.livingCondition} - تحتاج متابعة ميدانية دورية.
            
            💡 **حزمة التدخل الموصى بها:**
            1. **مساعدة مالية دورية:** إدراج الحالة في كفالات الدعم النقدي الشهري بقيمة تقريبية (1,200 - 1,800 ج).
            2. **الدعم الغذائي:** صرف كرتونة مواد غذائية شهرية منتظمة.
            3. **الرعاية الصحية:** فحص طبي شامل لأفراد الأسرة وتغطية متطلبات الأدوية الشهرية.
            
            🚀 **مسار التمكين والتنمية المستدامة:**
            • استكشاف إمكانية تمويل مشروع متناهي الصغر (تربية دواجن أو ماكينة خياطة) بعد استقرار الوضع الصحي للأسرة.
            • كفالة مصروفات أبناء الأسرة بالمدارس لمنع التسرب من التعليم.
        """.trimIndent()
    }
}
