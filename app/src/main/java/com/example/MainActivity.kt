package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseInitializer
import com.example.data.repository.CharityRepository
import com.example.ui.components.*
import com.example.ui.dialogs.*
import com.example.ui.model.AppScreen
import com.example.ui.screens.*
import com.example.ui.theme.KhairBaladnaTheme
import com.example.ui.viewmodel.CharityViewModel
import com.example.ui.viewmodel.CharityViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CharityViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repo = CharityRepository(db.charityDao())
        CharityViewModelFactory(repo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Populate initial demo data (users, 16 sections, beneficiaries, aid records)
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(applicationContext)
            DatabaseInitializer.populateInitialData(db.charityDao())
        }

        setContent {
            KhairBaladnaTheme {
                KhairBaladnaApp(viewModel)
            }
        }
    }
}

@Composable
fun KhairBaladnaApp(viewModel: CharityViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()
    val isMasked by viewModel.maskSensitiveData.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    // Dialog states
    val isAddBenOpen by viewModel.isAddBeneficiaryOpen.collectAsState()
    val editingBen by viewModel.editingBeneficiary.collectAsState()
    val isAddAidOpen by viewModel.isAddAidOpen.collectAsState()
    val selectedBenForAid by viewModel.selectedBeneficiaryForAid.collectAsState()
    val isAddFamilyOpen by viewModel.isAddFamilyOpen.collectAsState()
    val isAddSectionOpen by viewModel.isAddSectionOpen.collectAsState()
    val editingSection by viewModel.editingSection.collectAsState()
    val isAddUserOpen by viewModel.isAddUserOpen.collectAsState()
    val passwordDialogState by viewModel.passwordDialogState.collectAsState()
    val conflictDialogState by viewModel.conflictDialogState.collectAsState()
    val lightboxState by viewModel.lightboxState.collectAsState()

    val beneficiaries by viewModel.allBeneficiaries.collectAsState()
    val sections by viewModel.allSections.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val currentBeneficiary by viewModel.currentBeneficiary.collectAsState()

    var showNotificationsDrawer by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Toast handler
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Back handling for detail view
    BackHandler(enabled = currentScreen == AppScreen.BENEFICIARY_DETAIL) {
        viewModel.navigateTo(AppScreen.BENEFICIARIES)
    }

    if (currentUser == null) {
        LoginScreen(viewModel = viewModel)
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DrawerContent(
                    currentScreen = currentScreen,
                    currentUser = currentUser,
                    onSelectScreen = { screen -> viewModel.navigateTo(screen) },
                    onCloseDrawer = { coroutineScope.launch { drawerState.close() } }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    CharityTopBar(
                        currentUser = currentUser,
                        unreadCount = unreadCount,
                        onMenuClick = { coroutineScope.launch { drawerState.open() } },
                        onNotificationsClick = { showNotificationsDrawer = true },
                        onMaskToggleClick = { viewModel.toggleSensitiveDataMask() },
                        isMasked = isMasked,
                        onLogoutClick = { viewModel.logout() }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                            AppScreen.BENEFICIARIES -> BeneficiariesScreen(viewModel = viewModel)
                            AppScreen.BENEFICIARY_DETAIL -> BeneficiaryDetailScreen(viewModel = viewModel)
                            AppScreen.AID_RECORDS -> AidRecordsScreen(viewModel = viewModel)
                            AppScreen.SECTIONS -> SectionsScreen(viewModel = viewModel)
                            AppScreen.STAFF_AND_MEMBERS -> UsersAndStaffScreen(viewModel = viewModel)
                            AppScreen.REPORTS -> ReportsScreen(viewModel = viewModel)
                            AppScreen.ACTIVITY_LOG -> ActivityLogScreen(viewModel = viewModel)
                            AppScreen.AI_ASSISTANT -> AiAssistantScreen(viewModel = viewModel)
                            AppScreen.SETTINGS_BACKUP -> BackupsAndSettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    // --- Global Dialogs ---

    // 1. Add / Edit Beneficiary Dialog
    AddEditBeneficiaryDialog(
        isOpen = isAddBenOpen,
        editingBeneficiary = editingBen,
        sections = sections,
        onSave = { ben -> viewModel.saveBeneficiary(ben) },
        onDismiss = { viewModel.closeAddBeneficiary() }
    )

    // 2. Add / Edit Aid Record Dialog
    AddEditAidDialog(
        isOpen = isAddAidOpen,
        preSelectedBeneficiary = selectedBenForAid,
        beneficiaries = beneficiaries,
        sections = sections,
        onCheckWarning = { bId, sId -> viewModel.checkAidWarning(bId, sId) },
        onSave = { record -> viewModel.saveAidRecord(record) },
        onDismiss = { viewModel.closeAddAid() }
    )

    // 3. Add Family Member Dialog
    if (currentBeneficiary != null) {
        AddFamilyMemberDialog(
            isOpen = isAddFamilyOpen,
            beneficiaryId = currentBeneficiary!!.id,
            onSave = { member -> viewModel.saveFamilyMember(member) },
            onDismiss = { viewModel.closeAddFamily() }
        )
    }

    // 4. Add / Edit Section Dialog
    AddSectionDialog(
        isOpen = isAddSectionOpen,
        editingSection = editingSection,
        onSave = { sec -> viewModel.saveSection(sec) },
        onDismiss = { viewModel.closeAddSection() }
    )

    // 5. Add User Dialog
    AddUserDialog(
        isOpen = isAddUserOpen,
        onSave = { name, email, phone, pass, role ->
            viewModel.createUser(name, email, phone, pass, role)
        },
        onDismiss = { viewModel.closeAddUser() }
    )

    // 6. Force Password Change Dialog
    ForcePasswordChangeDialog(
        isOpen = passwordDialogState.isOpen,
        isForced = passwordDialogState.isForced,
        error = passwordDialogState.error,
        onSubmit = { oldP, newP, confP ->
            viewModel.submitPasswordChange(oldP, newP, confP)
        },
        onDismiss = { viewModel.closePasswordDialog() }
    )

    // 7. Duplicate National ID Conflict Dialog
    DuplicateConflictDialog(
        isOpen = conflictDialogState.isOpen,
        message = conflictDialogState.message,
        existingBeneficiaryId = conflictDialogState.existingBeneficiaryId,
        onOpenExisting = { id -> viewModel.openBeneficiaryDetail(id) },
        onForceSave = {
            val pending = conflictDialogState.pendingBeneficiary
            if (pending != null) {
                viewModel.saveBeneficiary(pending, allowDuplicate = true)
            }
        },
        onDismiss = { viewModel.closeConflictDialog() }
    )

    // 8. Lightbox Fullscreen Preview
    LightboxDialog(
        state = lightboxState,
        onDismiss = { viewModel.closeLightbox() }
    )

    // 9. Notifications Drawer / Dialog
    if (showNotificationsDrawer) {
        NotificationsDrawer(
            notifications = notifications,
            onNotificationClick = { notif ->
                viewModel.markNotificationAsRead(notif.id)
                showNotificationsDrawer = false
            },
            onMarkAllRead = {
                viewModel.markAllNotificationsAsRead()
            },
            onDismiss = { showNotificationsDrawer = false }
        )
    }
}
