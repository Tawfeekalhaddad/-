package com.example.ui.model

import com.example.data.local.entity.*

enum class AppScreen(val titleAr: String, val iconName: String) {
    DASHBOARD("لوحة التحكم المركزية", "dashboard"),
    BENEFICIARIES("قاعدة بيانات المستفيدين", "people"),
    BENEFICIARY_DETAIL("ملف المستفيد الشامل", "person"),
    AID_RECORDS("سجل وتتبع المساعدات", "receipt_long"),
    SECTIONS("الأقسام التنموية (16+)", "category"),
    STAFF_AND_MEMBERS("أعضاء المجلس والموظفين", "badge"),
    REPORTS("التقارير والإحصائيات", "analytics"),
    ACTIVITY_LOG("سجل العمليات والرقابة", "history"),
    AI_ASSISTANT("المساعد الذكي (Gemini)", "auto_awesome"),
    SETTINGS_BACKUP("النسخ الاحتياطي والإعدادات", "settings")
}

data class BeneficiaryFilterState(
    val searchQuery: String = "",
    val selectedSectionId: Long? = null,
    val selectedStatus: String? = null,
    val selectedGovernorate: String? = null,
    val isArchived: Boolean = false,
    val itemsPerPage: Int = 10,
    val currentPage: Int = 1
)

data class AidFilterState(
    val searchQuery: String = "",
    val selectedSectionId: Long? = null,
    val selectedStatus: String? = null,
    val selectedPaymentMethod: String? = null
)

data class LightboxState(
    val isOpen: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val docType: String = "",
    val uriOrPath: String = ""
)

data class PasswordChangeDialogState(
    val isOpen: Boolean = false,
    val isForced: Boolean = false,
    val oldPass: String = "",
    val newPass: String = "",
    val confirmPass: String = "",
    val error: String? = null
)

data class DuplicateConflictDialogState(
    val isOpen: Boolean = false,
    val message: String = "",
    val existingBeneficiaryId: Long = 0L,
    val pendingBeneficiary: BeneficiaryEntity? = null
)
