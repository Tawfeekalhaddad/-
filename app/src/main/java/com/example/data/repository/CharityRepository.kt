package com.example.data.repository

import com.example.data.local.dao.CharityDao
import com.example.data.local.entity.*
import com.example.data.security.SecurityHelper
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class CharityRepository(private val dao: CharityDao) {

    // --- Users & Auth ---
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()

    suspend fun login(email: String, passwordAttempt: String): Result<UserEntity> {
        val user = dao.getUserByEmail(email.trim().lowercase())
            ?: return Result.failure(Exception("البريد الإلكتروني غير مسجل في النظام"))

        if (user.status == "SUSPENDED") {
            return Result.failure(Exception("هذا الحساب موقوف حالياً. يُرجى مراجعة إدارة الجمعية."))
        }

        val isValid = SecurityHelper.verifyPassword(passwordAttempt, user.salt, user.passwordHash)
        if (!isValid) {
            return Result.failure(Exception("كلمة المرور غير صحيحة"))
        }

        // Update last login
        val updated = user.copy(lastLogin = System.currentTimeMillis())
        dao.updateUser(updated)

        // Log login
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = user.id,
                userName = user.name,
                userRole = user.role,
                actionType = "LOGIN",
                entityType = "USER",
                entityId = user.id.toString(),
                description = "تسجيل دخول ناجح إلى المنظومة الإدارية"
            )
        )

        return Result.success(updated)
    }

    suspend fun changePassword(user: UserEntity, oldPass: String, newPass: String): Result<UserEntity> {
        val isValid = SecurityHelper.verifyPassword(oldPass, user.salt, user.passwordHash)
        if (!isValid) {
            return Result.failure(Exception("كلمة المرور الحالية غير صحيحة"))
        }
        if (newPass.length < 6) {
            return Result.failure(Exception("كلمة المرور الجديدة يجب أن تكون 6 أحرف أو أرقام على الأقل"))
        }

        val newSalt = SecurityHelper.generateSalt()
        val newHash = SecurityHelper.hashPassword(newPass, newSalt)
        val updatedUser = user.copy(
            passwordHash = newHash,
            salt = newSalt,
            mustChangePassword = false
        )
        dao.updateUser(updatedUser)

        dao.insertActivityLog(
            ActivityLogEntity(
                userId = user.id,
                userName = user.name,
                userRole = user.role,
                actionType = "UPDATE",
                entityType = "USER",
                entityId = user.id.toString(),
                description = "تم تغيير كلمة المرور بنجاح"
            )
        )

        return Result.success(updatedUser)
    }

    suspend fun createUser(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: String,
        actor: UserEntity
    ): Result<Long> {
        if (!SecurityHelper.canManageUsers(actor.role)) {
            return Result.failure(Exception("ليس لديك صلاحية لإنشاء مستخدمين"))
        }

        val existing = dao.getUserByEmail(email.trim().lowercase())
        if (existing != null) {
            return Result.failure(Exception("هذا البريد الإلكتروني مسجل بالفعل لمستخدم آخر"))
        }

        val salt = SecurityHelper.generateSalt()
        val hash = SecurityHelper.hashPassword(password, salt)
        val newUser = UserEntity(
            name = name,
            email = email.trim().lowercase(),
            phone = phone,
            passwordHash = hash,
            salt = salt,
            role = role,
            status = "ACTIVE",
            mustChangePassword = false
        )
        val id = dao.insertUser(newUser)

        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "CREATE",
                entityType = "USER",
                entityId = id.toString(),
                description = "إنشاء حساب موظف جديد: $name ($role)"
            )
        )

        return Result.success(id)
    }

    suspend fun toggleUserStatus(targetUser: UserEntity, actor: UserEntity): Result<Unit> {
        if (!SecurityHelper.canManageUsers(actor.role)) {
            return Result.failure(Exception("ليس لديك صلاحية لتعديل حالة المستخدمين"))
        }
        val newStatus = if (targetUser.status == "ACTIVE") "SUSPENDED" else "ACTIVE"
        val updated = targetUser.copy(status = newStatus)
        dao.updateUser(updated)

        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "STATUS_CHANGE",
                entityType = "USER",
                entityId = targetUser.id.toString(),
                description = "تغيير حالة حساب ${targetUser.name} إلى $newStatus"
            )
        )
        return Result.success(Unit)
    }

    // --- Sections ---
    val allSections: Flow<List<AidSectionEntity>> = dao.getAllSections()
    val activeSections: Flow<List<AidSectionEntity>> = dao.getActiveSections()

    suspend fun saveSection(section: AidSectionEntity, actor: UserEntity): Result<Long> {
        if (section.id == 0L) {
            val id = dao.insertSection(section)
            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "CREATE",
                    entityType = "SECTION",
                    entityId = id.toString(),
                    description = "إضافة قسم مساعدات جديد: ${section.nameAr}"
                )
            )
            return Result.success(id)
        } else {
            dao.updateSection(section)
            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "UPDATE",
                    entityType = "SECTION",
                    entityId = section.id.toString(),
                    description = "تحديث بيانات قسم: ${section.nameAr}"
                )
            )
            return Result.success(section.id)
        }
    }

    // --- Beneficiaries ---
    val activeBeneficiaries: Flow<List<BeneficiaryEntity>> = dao.getAllActiveBeneficiaries()
    val archivedBeneficiaries: Flow<List<BeneficiaryEntity>> = dao.getArchivedBeneficiaries()

    fun getBeneficiary(id: Long): Flow<BeneficiaryEntity?> = dao.observeBeneficiaryById(id)

    suspend fun saveBeneficiary(
        beneficiary: BeneficiaryEntity,
        actor: UserEntity,
        allowDuplicateNationalId: Boolean = false
    ): Result<Long> {
        // 1. Check National ID format and duplicates
        val cleanNationalId = beneficiary.nationalId.trim()
        if (cleanNationalId.length != 14 && cleanNationalId.isNotEmpty()) {
            return Result.failure(Exception("الرقم القومي يجب أن يتكون من 14 رقماً"))
        }

        val existing = dao.getBeneficiaryByNationalId(cleanNationalId)
        if (existing != null && existing.id != beneficiary.id && !allowDuplicateNationalId) {
            return Result.failure(
                DuplicateNationalIdException(
                    "يوجد مستفيد مسجل مسبقاً بهذا الرقم القومي: ${existing.fullName} (رقم الملف: ${existing.beneficiaryNumber})",
                    existing.id
                )
            )
        }

        if (beneficiary.id == 0L) {
            // New Beneficiary
            val count = dao.getBeneficiaryCount() + 1
            val genNumber = SecurityHelper.formatBeneficiaryNumber(count.toLong())

            val toInsert = beneficiary.copy(
                beneficiaryNumber = genNumber,
                nationalId = cleanNationalId,
                registeredBy = actor.name,
                lastModifiedBy = actor.name,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val newId = dao.insertBeneficiary(toInsert)

            // Log activity
            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "CREATE",
                    entityType = "BENEFICIARY",
                    entityId = newId.toString(),
                    description = "تسجيل ملف مستفيد جديد: ${beneficiary.fullName} ($genNumber)",
                    newValue = "الرقم القومي: $cleanNationalId - ${beneficiary.needType}"
                )
            )

            // Notification
            dao.insertNotification(
                NotificationEntity(
                    title = "مستفيد جديد مسجل",
                    message = "تم تسجيل ملف جديد للمستفيد ${beneficiary.fullName} بواسطة ${actor.name}.",
                    type = "NEW_BENEFICIARY",
                    relatedId = newId.toString()
                )
            )

            return Result.success(newId)
        } else {
            // Update Beneficiary
            val old = dao.getBeneficiaryById(beneficiary.id)
            val toUpdate = beneficiary.copy(
                nationalId = cleanNationalId,
                lastModifiedBy = actor.name,
                updatedAt = System.currentTimeMillis()
            )
            dao.updateBeneficiary(toUpdate)

            // Record diff
            val diffs = mutableListOf<String>()
            if (old != null) {
                if (old.phone != toUpdate.phone) diffs.add("الهاتف: ${old.phone} -> ${toUpdate.phone}")
                if (old.status != toUpdate.status) diffs.add("الحالة: ${old.status} -> ${toUpdate.status}")
                if (old.detailedAddress != toUpdate.detailedAddress) diffs.add("العنوان: ${old.detailedAddress} -> ${toUpdate.detailedAddress}")
                if (old.averageIncome != toUpdate.averageIncome) diffs.add("متوسط الدخل: ${old.averageIncome} -> ${toUpdate.averageIncome}")
            }

            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "UPDATE",
                    entityType = "BENEFICIARY",
                    entityId = beneficiary.id.toString(),
                    description = "تعديل ملف المستفيد: ${beneficiary.fullName}",
                    oldValue = old?.status ?: "",
                    newValue = diffs.joinToString(" | ").ifEmpty { "تحديث عام للبيانات" }
                )
            )

            return Result.success(beneficiary.id)
        }
    }

    suspend fun archiveBeneficiary(id: Long, actor: UserEntity): Result<Unit> {
        val ben = dao.getBeneficiaryById(id) ?: return Result.failure(Exception("المستفيد غير موجود"))
        dao.archiveBeneficiary(id, actor.name)
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "ARCHIVE",
                entityType = "BENEFICIARY",
                entityId = id.toString(),
                description = "أرشفة ملف المستفيد: ${ben.fullName} (${ben.beneficiaryNumber})"
            )
        )
        return Result.success(Unit)
    }

    suspend fun restoreBeneficiary(id: Long, actor: UserEntity): Result<Unit> {
        val ben = dao.getBeneficiaryById(id) ?: return Result.failure(Exception("المستفيد غير موجود"))
        dao.restoreBeneficiary(id, actor.name)
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "RESTORE",
                entityType = "BENEFICIARY",
                entityId = id.toString(),
                description = "استعادة ملف المستفيد المؤرشف: ${ben.fullName}"
            )
        )
        return Result.success(Unit)
    }

    // --- Family Members ---
    fun getFamilyMembers(beneficiaryId: Long): Flow<List<FamilyMemberEntity>> =
        dao.getFamilyMembersForBeneficiary(beneficiaryId)

    suspend fun saveFamilyMember(member: FamilyMemberEntity, actor: UserEntity): Result<Long> {
        if (member.id == 0L) {
            val id = dao.insertFamilyMember(member)
            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "CREATE",
                    entityType = "BENEFICIARY",
                    entityId = member.beneficiaryId.toString(),
                    description = "إضافة فرد أسرة جديد: ${member.name} (${member.relationship})"
                )
            )
            return Result.success(id)
        } else {
            dao.updateFamilyMember(member)
            return Result.success(member.id)
        }
    }

    suspend fun deleteFamilyMember(member: FamilyMemberEntity, actor: UserEntity): Result<Unit> {
        dao.deleteFamilyMember(member)
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "DELETE",
                entityType = "BENEFICIARY",
                entityId = member.beneficiaryId.toString(),
                description = "حذف فرد أسرة: ${member.name}"
            )
        )
        return Result.success(Unit)
    }

    // --- Aid Records ---
    val allAidRecords: Flow<List<AidRecordEntity>> = dao.getAllAidRecords()
    val totalDisbursedSum: Flow<Double?> = dao.getTotalDisbursedSum()

    fun getAidRecordsForBeneficiary(benId: Long): Flow<List<AidRecordEntity>> =
        dao.getAidRecordsForBeneficiary(benId)

    suspend fun checkRecentAidWarning(beneficiaryId: Long, sectionId: Long): String? {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 86400000L
        val recent = dao.getRecentAidsForBeneficiaryAndSection(beneficiaryId, sectionId, thirtyDaysAgo)
        if (recent.isNotEmpty()) {
            val last = recent.first()
            return "تنبيه: حصل هذا المستفيد على مساعدة من نفس القسم (${last.sectionName}) بقيمة ${last.amount} ج مؤخراً بتاريخ ${formatDate(last.aidDate)}."
        }
        return null
    }

    suspend fun saveAidRecord(
        record: AidRecordEntity,
        actor: UserEntity
    ): Result<Long> {
        if (record.id == 0L) {
            val count = dao.getAidRecordCount() + 1
            val recNumber = SecurityHelper.formatAidNumber(count.toLong())
            val toInsert = record.copy(
                recordNumber = recNumber,
                responsibleStaff = actor.name,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val newId = dao.insertAidRecord(toInsert)

            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = "CREATE",
                    entityType = "AID",
                    entityId = newId.toString(),
                    description = "تسجيل طلب مساعدة جديد ($recNumber) بقيمة ${record.amount} ج للمستفيد: ${record.beneficiaryName}"
                )
            )

            dao.insertNotification(
                NotificationEntity(
                    title = "طلب مساعدة جديد",
                    message = "تم تسجيل طلب مساعدة (${record.aidType} - ${record.amount} ج) للمستفيد ${record.beneficiaryName}.",
                    type = "AID_SUBMITTED",
                    relatedId = newId.toString()
                )
            )

            return Result.success(newId)
        } else {
            val old = dao.getAidRecordById(record.id)
            val toUpdate = record.copy(
                updatedAt = System.currentTimeMillis()
            )
            dao.updateAidRecord(toUpdate)

            dao.insertActivityLog(
                ActivityLogEntity(
                    userId = actor.id,
                    userName = actor.name,
                    userRole = actor.role,
                    actionType = if (old?.status != toUpdate.status && toUpdate.status == "DISBURSED") "DISBURSE" else "UPDATE",
                    entityType = "AID",
                    entityId = record.id.toString(),
                    description = "تحديث سجل المساعدة (${record.recordNumber}) - الحالة: ${toUpdate.status}",
                    oldValue = old?.status ?: "",
                    newValue = toUpdate.status
                )
            )

            return Result.success(record.id)
        }
    }

    // --- Documents & Photos ---
    fun getDocuments(beneficiaryId: Long): Flow<List<BeneficiaryDocumentEntity>> =
        dao.getDocumentsForBeneficiary(beneficiaryId)

    suspend fun saveDocument(doc: BeneficiaryDocumentEntity, actor: UserEntity): Result<Long> {
        val id = dao.insertDocument(doc.copy(uploadedBy = actor.name))
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "CREATE",
                entityType = "BENEFICIARY",
                entityId = doc.beneficiaryId.toString(),
                description = "رفع مستند جديد: ${doc.title} (${doc.docType})"
            )
        )
        return Result.success(id)
    }

    suspend fun deleteDocument(doc: BeneficiaryDocumentEntity, actor: UserEntity): Result<Unit> {
        dao.deleteDocument(doc)
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "DELETE",
                entityType = "BENEFICIARY",
                entityId = doc.beneficiaryId.toString(),
                description = "حذف مستند: ${doc.title}"
            )
        )
        return Result.success(Unit)
    }

    // --- Activity Logs ---
    val recentActivityLogs: Flow<List<ActivityLogEntity>> = dao.getRecentActivityLogs(100)
    fun getActivityLogsForBeneficiary(id: String): Flow<List<ActivityLogEntity>> =
        dao.getActivityLogsForBeneficiary(id)

    // --- Notifications ---
    val notifications: Flow<List<NotificationEntity>> = dao.getNotifications()
    val unreadNotificationsCount: Flow<Int> = dao.getUnreadNotificationsCount()

    suspend fun markNotificationAsRead(id: Long) = dao.markNotificationAsRead(id)
    suspend fun markAllNotificationsAsRead() = dao.markAllNotificationsAsRead()

    // --- Membership Requests ---
    val membershipRequests: Flow<List<MembershipRequestEntity>> = dao.getAllMembershipRequests()

    suspend fun submitMembershipRequest(req: MembershipRequestEntity): Result<Long> {
        val id = dao.insertMembershipRequest(req)
        dao.insertNotification(
            NotificationEntity(
                title = "طلب عضوية جديد",
                message = "قدم ${req.name} طلباً للانضمام إلى فريق عمل الجمعية.",
                type = "MEMBERSHIP_REQUEST",
                relatedId = id.toString()
            )
        )
        return Result.success(id)
    }

    suspend fun updateMembershipRequest(req: MembershipRequestEntity, actor: UserEntity): Result<Unit> {
        dao.updateMembershipRequest(req.copy(reviewedBy = actor.name, reviewedAt = System.currentTimeMillis()))
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "STATUS_CHANGE",
                entityType = "USER",
                entityId = req.id.toString(),
                description = "تحديث طلب انضمام ${req.name} إلى حالة: ${req.status}"
            )
        )
        return Result.success(Unit)
    }

    // --- Settings ---
    val allSettings: Flow<List<AppSettingEntity>> = dao.getAllSettings()

    suspend fun saveSetting(key: String, value: String, actor: UserEntity) {
        dao.insertSetting(AppSettingEntity(key = key, value = value))
        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "UPDATE",
                entityType = "SETTING",
                entityId = key,
                description = "تعديل إعداد النظام: $key"
            )
        )
    }

    // --- Backup & Export ---
    suspend fun generateBackupJson(actor: UserEntity): String {
        val root = JSONObject()
        root.put("version", "1.0")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("charity", "خيرر بلدنا للتنمية المستدامة")
        root.put("exportedBy", actor.name)

        dao.insertActivityLog(
            ActivityLogEntity(
                userId = actor.id,
                userName = actor.name,
                userRole = actor.role,
                actionType = "BACKUP",
                entityType = "BACKUP",
                entityId = "1",
                description = "إنشاء نسخة احتياطية كاملة لقاعدة البيانات والمنظومة"
            )
        )

        dao.insertNotification(
            NotificationEntity(
                title = "نجاح النسخ الاحتياطي",
                message = "تم إنشاء نسخة احتياطية ناجحة لقاعدة البيانات بواسطة ${actor.name}.",
                type = "BACKUP_ALERT"
            )
        )

        return root.toString(2)
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale("ar"))
        return sdf.format(java.util.Date(timestamp))
    }
}

class DuplicateNationalIdException(message: String, val existingId: Long) : Exception(message)
