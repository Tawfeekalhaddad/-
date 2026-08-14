package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CharityDao {

    // --- Users & Auth ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    // --- Aid Sections ---
    @Query("SELECT * FROM aid_sections ORDER BY id ASC")
    fun getAllSections(): Flow<List<AidSectionEntity>>

    @Query("SELECT * FROM aid_sections WHERE isActive = 1 ORDER BY id ASC")
    fun getActiveSections(): Flow<List<AidSectionEntity>>

    @Query("SELECT * FROM aid_sections WHERE id = :id LIMIT 1")
    suspend fun getSectionById(id: Long): AidSectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSection(section: AidSectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSections(sections: List<AidSectionEntity>)

    @Update
    suspend fun updateSection(section: AidSectionEntity)

    @Delete
    suspend fun deleteSection(section: AidSectionEntity)

    // --- Beneficiaries ---
    @Query("SELECT * FROM beneficiaries WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun getAllActiveBeneficiaries(): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE isArchived = 1 ORDER BY createdAt DESC")
    fun getArchivedBeneficiaries(): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    suspend fun getBeneficiaryById(id: Long): BeneficiaryEntity?

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    fun observeBeneficiaryById(id: Long): Flow<BeneficiaryEntity?>

    @Query("SELECT * FROM beneficiaries WHERE nationalId = :nationalId LIMIT 1")
    suspend fun getBeneficiaryByNationalId(nationalId: String): BeneficiaryEntity?

    @Query("SELECT * FROM beneficiaries WHERE beneficiaryNumber = :number LIMIT 1")
    suspend fun getBeneficiaryByNumber(number: String): BeneficiaryEntity?

    @Query("SELECT COUNT(*) FROM beneficiaries")
    suspend fun getBeneficiaryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeneficiary(beneficiary: BeneficiaryEntity): Long

    @Update
    suspend fun updateBeneficiary(beneficiary: BeneficiaryEntity)

    @Delete
    suspend fun deleteBeneficiary(beneficiary: BeneficiaryEntity)

    @Query("UPDATE beneficiaries SET isArchived = 1, updatedAt = :updatedAt, lastModifiedBy = :modifier WHERE id = :id")
    suspend fun archiveBeneficiary(id: Long, modifier: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE beneficiaries SET isArchived = 0, updatedAt = :updatedAt, lastModifiedBy = :modifier WHERE id = :id")
    suspend fun restoreBeneficiary(id: Long, modifier: String, updatedAt: Long = System.currentTimeMillis())

    // --- Family Members ---
    @Query("SELECT * FROM family_members WHERE beneficiaryId = :beneficiaryId ORDER BY id ASC")
    fun getFamilyMembersForBeneficiary(beneficiaryId: Long): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(member: FamilyMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMembers(members: List<FamilyMemberEntity>)

    @Update
    suspend fun updateFamilyMember(member: FamilyMemberEntity)

    @Delete
    suspend fun deleteFamilyMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteFamilyMemberById(id: Long)

    // --- Aid Records ---
    @Query("SELECT * FROM aid_records ORDER BY aidDate DESC")
    fun getAllAidRecords(): Flow<List<AidRecordEntity>>

    @Query("SELECT * FROM aid_records WHERE beneficiaryId = :beneficiaryId ORDER BY aidDate DESC")
    fun getAidRecordsForBeneficiary(beneficiaryId: Long): Flow<List<AidRecordEntity>>

    @Query("SELECT * FROM aid_records WHERE sectionId = :sectionId ORDER BY aidDate DESC")
    fun getAidRecordsForSection(sectionId: Long): Flow<List<AidRecordEntity>>

    @Query("SELECT * FROM aid_records WHERE beneficiaryId = :beneficiaryId AND sectionId = :sectionId AND aidDate >= :sinceTimestamp ORDER BY aidDate DESC")
    suspend fun getRecentAidsForBeneficiaryAndSection(beneficiaryId: Long, sectionId: Long, sinceTimestamp: Long): List<AidRecordEntity>

    @Query("SELECT * FROM aid_records WHERE id = :id LIMIT 1")
    suspend fun getAidRecordById(id: Long): AidRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAidRecord(record: AidRecordEntity): Long

    @Update
    suspend fun updateAidRecord(record: AidRecordEntity)

    @Delete
    suspend fun deleteAidRecord(record: AidRecordEntity)

    @Query("SELECT SUM(amount) FROM aid_records WHERE status = 'DISBURSED'")
    fun getTotalDisbursedSum(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM aid_records")
    suspend fun getAidRecordCount(): Int

    // --- Documents & Photos ---
    @Query("SELECT * FROM beneficiary_documents WHERE beneficiaryId = :beneficiaryId ORDER BY uploadedAt DESC")
    fun getDocumentsForBeneficiary(beneficiaryId: Long): Flow<List<BeneficiaryDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: BeneficiaryDocumentEntity): Long

    @Delete
    suspend fun deleteDocument(doc: BeneficiaryDocumentEntity)

    // --- Activity Logs ---
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentActivityLogs(limit: Int = 100): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE entityType = 'BENEFICIARY' AND entityId = :beneficiaryId ORDER BY timestamp DESC")
    fun getActivityLogsForBeneficiary(beneficiaryId: String): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC LIMIT 50")
    fun getNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadNotificationsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // --- Membership Requests ---
    @Query("SELECT * FROM membership_requests ORDER BY requestedAt DESC")
    fun getAllMembershipRequests(): Flow<List<MembershipRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembershipRequest(request: MembershipRequestEntity): Long

    @Update
    suspend fun updateMembershipRequest(request: MembershipRequestEntity)

    // --- App Settings ---
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSettingEntity>>

    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSettingByKey(key: String): AppSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSettingEntity)
}
