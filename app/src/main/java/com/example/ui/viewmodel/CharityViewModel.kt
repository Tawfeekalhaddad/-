package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.gemini.GeminiAidAssistant
import com.example.data.local.entity.*
import com.example.data.repository.CharityRepository
import com.example.data.repository.DuplicateNationalIdException
import com.example.ui.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CharityViewModel(
    private val repository: CharityRepository
) : ViewModel() {

    // --- Auth State ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // --- Navigation & View State ---
    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedBeneficiaryId = MutableStateFlow<Long?>(null)
    val selectedBeneficiaryId: StateFlow<Long?> = _selectedBeneficiaryId.asStateFlow()

    private val _maskSensitiveData = MutableStateFlow(true)
    val maskSensitiveData: StateFlow<Boolean> = _maskSensitiveData.asStateFlow()

    // --- Filters ---
    private val _benFilter = MutableStateFlow(BeneficiaryFilterState())
    val benFilter: StateFlow<BeneficiaryFilterState> = _benFilter.asStateFlow()

    private val _aidFilter = MutableStateFlow(AidFilterState())
    val aidFilter: StateFlow<AidFilterState> = _aidFilter.asStateFlow()

    // --- Dialogs ---
    private val _passwordDialogState = MutableStateFlow(PasswordChangeDialogState())
    val passwordDialogState: StateFlow<PasswordChangeDialogState> = _passwordDialogState.asStateFlow()

    private val _conflictDialogState = MutableStateFlow(DuplicateConflictDialogState())
    val conflictDialogState: StateFlow<DuplicateConflictDialogState> = _conflictDialogState.asStateFlow()

    private val _lightboxState = MutableStateFlow(LightboxState())
    val lightboxState: StateFlow<LightboxState> = _lightboxState.asStateFlow()

    private val _isAddBeneficiaryOpen = MutableStateFlow(false)
    val isAddBeneficiaryOpen: StateFlow<Boolean> = _isAddBeneficiaryOpen.asStateFlow()

    private val _editingBeneficiary = MutableStateFlow<BeneficiaryEntity?>(null)
    val editingBeneficiary: StateFlow<BeneficiaryEntity?> = _editingBeneficiary.asStateFlow()

    private val _isAddAidOpen = MutableStateFlow(false)
    val isAddAidOpen: StateFlow<Boolean> = _isAddAidOpen.asStateFlow()

    private val _selectedBeneficiaryForAid = MutableStateFlow<BeneficiaryEntity?>(null)
    val selectedBeneficiaryForAid: StateFlow<BeneficiaryEntity?> = _selectedBeneficiaryForAid.asStateFlow()

    private val _isAddFamilyOpen = MutableStateFlow(false)
    val isAddFamilyOpen: StateFlow<Boolean> = _isAddFamilyOpen.asStateFlow()

    private val _isAddSectionOpen = MutableStateFlow(false)
    val isAddSectionOpen: StateFlow<Boolean> = _isAddSectionOpen.asStateFlow()

    private val _editingSection = MutableStateFlow<AidSectionEntity?>(null)
    val editingSection: StateFlow<AidSectionEntity?> = _editingSection.asStateFlow()

    private val _isAddUserOpen = MutableStateFlow(false)
    val isAddUserOpen: StateFlow<Boolean> = _isAddUserOpen.asStateFlow()

    // --- Data Streams ---
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSections: StateFlow<List<AidSectionEntity>> = repository.allSections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSections: StateFlow<List<AidSectionEntity>> = repository.activeSections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBeneficiaries: StateFlow<List<BeneficiaryEntity>> = repository.activeBeneficiaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedBeneficiaries: StateFlow<List<BeneficiaryEntity>> = repository.archivedBeneficiaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAidRecords: StateFlow<List<AidRecordEntity>> = repository.allAidRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDisbursedSum: StateFlow<Double?> = repository.totalDisbursedSum
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val activityLogs: StateFlow<List<ActivityLogEntity>> = repository.recentActivityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = repository.unreadNotificationsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val membershipRequests: StateFlow<List<MembershipRequestEntity>> = repository.membershipRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun submitMembershipRequest(req: MembershipRequestEntity) {
        viewModelScope.launch {
            repository.submitMembershipRequest(req)
        }
    }

    val appSettings: StateFlow<List<AppSettingEntity>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Beneficiary Detail Sub-streams ---
    val currentBeneficiary = _selectedBeneficiaryId.flatMapLatest { id ->
        if (id != null) repository.getBeneficiary(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentBeneficiaryFamily = _selectedBeneficiaryId.flatMapLatest { id ->
        if (id != null) repository.getFamilyMembers(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentBeneficiaryAids = _selectedBeneficiaryId.flatMapLatest { id ->
        if (id != null) repository.getAidRecordsForBeneficiary(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentBeneficiaryDocs = _selectedBeneficiaryId.flatMapLatest { id ->
        if (id != null) repository.getDocuments(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Assessment State ---
    private val _aiAssessment = MutableStateFlow<String?>(null)
    val aiAssessment: StateFlow<String?> = _aiAssessment.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Actions ---

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            val result = repository.login(email, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                if (user.mustChangePassword) {
                    _passwordDialogState.value = PasswordChangeDialogState(
                        isOpen = true,
                        isForced = true
                    )
                }
            }.onFailure { err ->
                _loginError.value = err.message ?: "فشل تسجيل الدخول"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.DASHBOARD
        _selectedBeneficiaryId.value = null
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen != AppScreen.BENEFICIARY_DETAIL) {
            _selectedBeneficiaryId.value = null
        }
    }

    fun openBeneficiaryDetail(id: Long) {
        _selectedBeneficiaryId.value = id
        _currentScreen.value = AppScreen.BENEFICIARY_DETAIL
        _aiAssessment.value = null
    }

    fun toggleSensitiveDataMask() {
        _maskSensitiveData.value = !_maskSensitiveData.value
    }

    fun updateBenFilter(update: BeneficiaryFilterState.() -> BeneficiaryFilterState) {
        _benFilter.value = _benFilter.value.update()
    }

    fun updateAidFilter(update: AidFilterState.() -> AidFilterState) {
        _aidFilter.value = _aidFilter.value.update()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // --- Password Change ---
    fun openChangePasswordDialog(isForced: Boolean = false) {
        _passwordDialogState.value = PasswordChangeDialogState(isOpen = true, isForced = isForced)
    }

    fun closePasswordDialog() {
        if (!_passwordDialogState.value.isForced) {
            _passwordDialogState.value = PasswordChangeDialogState(isOpen = false)
        }
    }

    fun submitPasswordChange(oldPass: String, newPass: String, confirmPass: String) {
        val user = _currentUser.value ?: return
        if (newPass != confirmPass) {
            _passwordDialogState.value = _passwordDialogState.value.copy(error = "كلمتا المرور غير متطابقتين")
            return
        }
        viewModelScope.launch {
            val result = repository.changePassword(user, oldPass, newPass)
            result.onSuccess { updatedUser ->
                _currentUser.value = updatedUser
                _passwordDialogState.value = PasswordChangeDialogState(isOpen = false)
                _toastMessage.value = "تم تحديث كلمة المرور بنجاح"
            }.onFailure { err ->
                _passwordDialogState.value = _passwordDialogState.value.copy(error = err.message)
            }
        }
    }

    // --- Beneficiaries CRUD ---
    fun openAddBeneficiary(toEdit: BeneficiaryEntity? = null) {
        _editingBeneficiary.value = toEdit
        _isAddBeneficiaryOpen.value = true
    }

    fun closeAddBeneficiary() {
        _isAddBeneficiaryOpen.value = false
        _editingBeneficiary.value = null
    }

    fun saveBeneficiary(beneficiary: BeneficiaryEntity, allowDuplicate: Boolean = false) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.saveBeneficiary(beneficiary, actor, allowDuplicate)
            result.onSuccess { id ->
                _isAddBeneficiaryOpen.value = false
                _editingBeneficiary.value = null
                _toastMessage.value = if (beneficiary.id == 0L) "تم إضافة المستفيد بنجاح" else "تم حفظ تعديلات المستفيد"
                if (beneficiary.id == 0L) {
                    openBeneficiaryDetail(id)
                }
            }.onFailure { err ->
                if (err is DuplicateNationalIdException) {
                    _conflictDialogState.value = DuplicateConflictDialogState(
                        isOpen = true,
                        message = err.message ?: "الرقم القومي مكرر",
                        existingBeneficiaryId = err.existingId,
                        pendingBeneficiary = beneficiary
                    )
                } else {
                    _toastMessage.value = err.message ?: "حدث خطأ أثناء الحفظ"
                }
            }
            _isLoading.value = false
        }
    }

    fun closeConflictDialog() {
        _conflictDialogState.value = DuplicateConflictDialogState(isOpen = false)
    }

    fun archiveBeneficiary(id: Long) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.archiveBeneficiary(id, actor)
            _toastMessage.value = "تمت أرشفة ملف المستفيد"
            if (_selectedBeneficiaryId.value == id) {
                navigateTo(AppScreen.BENEFICIARIES)
            }
        }
    }

    fun restoreBeneficiary(id: Long) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.restoreBeneficiary(id, actor)
            _toastMessage.value = "تمت استعادة ملف المستفيد بنجاح"
        }
    }

    // --- Family Members CRUD ---
    fun openAddFamily() {
        _isAddFamilyOpen.value = true
    }

    fun closeAddFamily() {
        _isAddFamilyOpen.value = false
    }

    fun saveFamilyMember(member: FamilyMemberEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.saveFamilyMember(member, actor)
            _isAddFamilyOpen.value = false
            _toastMessage.value = "تمت إضافة فرد الأسرة بنجاح"
        }
    }

    fun deleteFamilyMember(member: FamilyMemberEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.deleteFamilyMember(member, actor)
            _toastMessage.value = "تم حذف فرد الأسرة"
        }
    }

    // --- Aid Records CRUD ---
    fun openAddAid(beneficiary: BeneficiaryEntity? = null) {
        _selectedBeneficiaryForAid.value = beneficiary ?: currentBeneficiary.value
        _isAddAidOpen.value = true
    }

    fun closeAddAid() {
        _isAddAidOpen.value = false
        _selectedBeneficiaryForAid.value = null
    }

    fun saveAidRecord(record: AidRecordEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.saveAidRecord(record, actor)
            result.onSuccess {
                _isAddAidOpen.value = false
                _toastMessage.value = "تم تسجيل سجل المساعدة بنجاح"
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "فشل تسجيل المساعدة"
            }
            _isLoading.value = false
        }
    }

    fun updateAidStatus(record: AidRecordEntity, newStatus: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.saveAidRecord(record.copy(status = newStatus), actor)
            _toastMessage.value = "تم تحديث حالة المساعدة إلى $newStatus"
        }
    }

    suspend fun checkAidWarning(benId: Long, secId: Long): String? {
        return repository.checkRecentAidWarning(benId, secId)
    }

    // --- Sections CRUD ---
    fun openAddSection(toEdit: AidSectionEntity? = null) {
        _editingSection.value = toEdit
        _isAddSectionOpen.value = true
    }

    fun closeAddSection() {
        _isAddSectionOpen.value = false
        _editingSection.value = null
    }

    fun saveSection(section: AidSectionEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.saveSection(section, actor)
            _isAddSectionOpen.value = false
            _toastMessage.value = "تم حفظ بيانات القسم التنموي"
        }
    }

    // --- Users CRUD ---
    fun openAddUser() {
        _isAddUserOpen.value = true
    }

    fun closeAddUser() {
        _isAddUserOpen.value = false
    }

    fun createUser(name: String, email: String, phone: String, pass: String, role: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.createUser(name, email, phone, pass, role, actor)
            result.onSuccess {
                _isAddUserOpen.value = false
                _toastMessage.value = "تم إنشاء حساب المستخدم بنجاح"
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "فشل إنشاء المستخدم"
            }
        }
    }

    fun toggleUserStatus(targetUser: UserEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleUserStatus(targetUser, actor)
            _toastMessage.value = "تم تحديث حالة الحساب"
        }
    }

    fun updateMembershipRequestStatus(req: MembershipRequestEntity, newStatus: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateMembershipRequest(req.copy(status = newStatus), actor)
            _toastMessage.value = "تم تحديث طلب العضوية"
        }
    }

    // --- Documents CRUD & Lightbox ---
    fun uploadDocument(doc: BeneficiaryDocumentEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.saveDocument(doc, actor)
            _toastMessage.value = "تم رفع المستند بنجاح"
        }
    }

    fun deleteDocument(doc: BeneficiaryDocumentEntity) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.deleteDocument(doc, actor)
            _toastMessage.value = "تم حذف المستند"
        }
    }

    fun openLightbox(title: String, subtitle: String, docType: String, uriOrPath: String) {
        _lightboxState.value = LightboxState(
            isOpen = true,
            title = title,
            subtitle = subtitle,
            docType = docType,
            uriOrPath = uriOrPath
        )
    }

    fun closeLightbox() {
        _lightboxState.value = LightboxState(isOpen = false)
    }

    // --- Notifications ---
    fun markNotificationAsRead(id: Long) {
        viewModelScope.launch { repository.markNotificationAsRead(id) }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
            _toastMessage.value = "تم تمييز جميع الإشعارات كمقروءة"
        }
    }

    // --- Gemini AI Assessment ---
    fun requestAiAssessment(beneficiary: BeneficiaryEntity, family: List<FamilyMemberEntity>) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val assessment = GeminiAidAssistant.analyzeBeneficiaryCase(beneficiary, family)
            _aiAssessment.value = assessment
            _isAiLoading.value = false
        }
    }

    // --- Backup & Settings ---
    fun exportBackup() {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            val json = repository.generateBackupJson(actor)
            _toastMessage.value = "تم إنشاء النسخة الاحتياطية بنجاح (${json.length} بايت)"
        }
    }

    fun saveSetting(key: String, value: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.saveSetting(key, value, actor)
            _toastMessage.value = "تم حفظ الإعداد بنجاح"
        }
    }
}

class CharityViewModelFactory(private val repository: CharityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharityViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
