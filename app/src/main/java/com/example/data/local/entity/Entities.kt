package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val passwordHash: String,
    val salt: String,
    val role: String, // SUPER_ADMIN, MANAGER, DATA_ENTRY, VIEWER
    val status: String = "ACTIVE", // ACTIVE, SUSPENDED, PENDING
    val mustChangePassword: Boolean = false,
    val lastLogin: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "aid_sections",
    indices = [
        Index(value = ["code"], unique = true)
    ]
)
data class AidSectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val nameAr: String,
    val description: String = "",
    val iconName: String = "category",
    val isActive: Boolean = true,
    val allocatedBudget: Double = 0.0,
    val disbursedAmount: Double = 0.0,
    val beneficiaryCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "beneficiaries",
    indices = [
        Index(value = ["beneficiaryNumber"], unique = true),
        Index(value = ["nationalId"], unique = true),
        Index(value = ["phone"]),
        Index(value = ["primarySectionId"]),
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class BeneficiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val beneficiaryNumber: String, // e.g. BEN-000001
    val fullName: String,
    val nationalId: String,
    val birthDate: String = "",
    val gender: String = "MALE", // MALE, FEMALE
    val phone: String = "",
    val altPhone: String = "",
    val maritalStatus: String = "MARRIED", // SINGLE, MARRIED, WIDOWED, DIVORCED
    val spouseName: String = "",
    val governorate: String = "القاهرة",
    val cityDistrict: String = "",
    val region: String = "",
    val detailedAddress: String = "",
    val familyCount: Int = 1,
    val childrenCount: Int = 0,
    val incomeSource: String = "بدون عمل دائم",
    val averageIncome: Double = 0.0,
    val livingCondition: String = "إيجار قديم",
    val needType: String = "مساعدات مالية وعلاجية",
    val primarySectionId: Long = 1,
    val status: String = "NEW", // NEW, UNDER_REVIEW, APPROVED, ACTIVE, SUSPENDED, REJECTED, COMPLETED
    val notes: String = "",
    val registeredBy: String = "مدير النظام",
    val lastModifiedBy: String = "مدير النظام",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "family_members",
    indices = [
        Index(value = ["beneficiaryId"]),
        Index(value = ["nationalId"])
    ]
)
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val beneficiaryId: Long,
    val name: String,
    val relationship: String, // زوج، زوجة، ابن، ابنة، والد، والدة، أخ، أخت، آخر
    val gender: String = "MALE",
    val birthDate: String = "",
    val nationalId: String = "",
    val educationLevel: String = "",
    val jobStatus: String = "",
    val healthNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "aid_records",
    indices = [
        Index(value = ["recordNumber"], unique = true),
        Index(value = ["beneficiaryId"]),
        Index(value = ["sectionId"]),
        Index(value = ["status"]),
        Index(value = ["aidDate"])
    ]
)
data class AidRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordNumber: String, // e.g. AID-000001
    val beneficiaryId: Long,
    val beneficiaryName: String = "",
    val sectionId: Long,
    val sectionName: String = "",
    val aidType: String, // نقدية، عينية، علاجية، غذائية، كفالة
    val description: String,
    val amount: Double,
    val aidDate: Long = System.currentTimeMillis(),
    val status: String = "UNDER_REVIEW", // UNDER_REVIEW, APPROVED, DISBURSED, REJECTED, CANCELLED
    val paymentMethod: String = "CASH", // CASH, BANK_TRANSFER, E_WALLET, IN_KIND, OTHER
    val responsibleStaff: String = "مدير النظام",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "beneficiary_documents",
    indices = [
        Index(value = ["beneficiaryId"])
    ]
)
data class BeneficiaryDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val beneficiaryId: Long,
    val docType: String, // ID_FRONT, ID_BACK, MEDICAL_REPORT, INCOME_PROOF, HOUSING_CONTRACT, RECEIPT, GENERAL_PHOTO
    val title: String,
    val fileUriOrPath: String = "",
    val fileSizeFormatted: String = "1.2 MB",
    val mimeType: String = "image/jpeg",
    val notes: String = "",
    val uploadedBy: String = "مدير النظام",
    val uploadedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "activity_logs",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["entityType"]),
        Index(value = ["entityId"]),
        Index(value = ["userId"])
    ]
)
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long = 1,
    val userName: String,
    val userRole: String,
    val actionType: String, // LOGIN, LOGOUT, CREATE, UPDATE, DELETE, ARCHIVE, RESTORE, STATUS_CHANGE, DISBURSE, BACKUP
    val entityType: String, // BENEFICIARY, AID, SECTION, USER, SETTING, BACKUP
    val entityId: String,
    val description: String,
    val oldValue: String = "",
    val newValue: String = "",
    val ipAddress: String = "192.168.1.100",
    val deviceInfo: String = "Android Device / Client Session",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // NEW_BENEFICIARY, MEMBERSHIP_REQUEST, AID_SUBMITTED, BACKUP_ALERT, SECURITY_EVENT, REVIEW_NEEDED
    val isRead: Boolean = false,
    val relatedId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "membership_requests")
data class MembershipRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val requestedRole: String = "STAFF",
    val reason: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val requestedAt: Long = System.currentTimeMillis(),
    val reviewedBy: String = "",
    val reviewedAt: Long = 0L
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
    val category: String = "GENERAL",
    val description: String = ""
)
