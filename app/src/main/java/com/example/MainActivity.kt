package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppMode
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.CurrencySettingsDialog
import com.example.ui.components.SettlementSheet
import com.example.ui.components.SplitPickerDialog
import com.example.ui.components.ThemePickerDialog
import com.example.ui.components.ThumbModeSwitcher
import com.example.ui.components.TopStatusPill
import com.example.ui.screens.ConvertModeScreen
import com.example.ui.screens.CreateGroupDialog
import com.example.ui.screens.GroupsModeScreen
import com.example.ui.screens.JoinGroupDialog
import com.example.ui.screens.ScanModeScreen
import com.example.ui.screens.SplitModeScreen
import com.example.ui.screens.TranslateModeScreen
import com.example.ui.theme.QuickPocketTheme
import com.example.ui.viewmodel.QuickPocketViewModel
import com.example.ui.viewmodel.UiEvent

class MainActivity : ComponentActivity() {

    private val viewModel: QuickPocketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleDeepLink(intent?.data)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            QuickPocketTheme(themeOption = state.selectedTheme) {
                QuickPocketApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.data)
    }
}

@Composable
private fun QuickPocketApp(viewModel: QuickPocketViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    BackHandler(enabled = state.activeMode != AppMode.SPLIT) {
        viewModel.selectMode(AppMode.SPLIT)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.HapticConfirm -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                is UiEvent.Announce -> view.announceForAccessibility(event.text)
                is UiEvent.Toast -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.undoExpenseId != null) "Undo" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoExpenseId != null) {
                        viewModel.undoArchive(event.undoExpenseId)
                    }
                }
            }
        }
    }

    val aquaGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val cyanGlow = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
    val amberGlow = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)

    // Hide the spend/currency header on Convert, Translate, and Scan for a clean utility focus
    val showTopSpendHeader = state.activeMode == AppMode.SPLIT || state.activeMode == AppMode.GROUPS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                // ColorOS 17 layered aurora backdrop so frosted glass surfaces catch luminous depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(aquaGlow, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.10f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(cyanGlow, Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.36f),
                        radius = size.width * 0.72f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(amberGlow, Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.88f),
                        radius = size.width * 0.65f
                    )
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ThumbModeSwitcher(
                        activeMode = state.activeMode,
                        onSelectMode = viewModel::selectMode,
                        modifier = Modifier.widthIn(max = 580.dp)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top-left enlarged PayPannu logo & name (3–4 tap random Tanglish Easter egg) + Theme Picker button
                BrandHeaderBar(
                    tapCountHint = state.logoTapCount,
                    tapTarget = state.logoTapTarget,
                    secretUnlocked = state.isSecretThemeUnlocked,
                    onLogoTap = viewModel::onBrandLogoTap,
                    onOpenThemePicker = { viewModel.setThemePickerVisible(true) },
                    modifier = Modifier.widthIn(max = 600.dp)
                )

                AnimatedVisibility(
                    visible = showTopSpendHeader,
                    enter = expandVertically() + fadeIn(tween(180)),
                    exit = shrinkVertically() + fadeOut(tween(140))
                ) {
                    TopStatusPill(
                        dailyTotal = state.activeGroupTotalSpend,
                        homeCurrency = state.homeCurrency,
                        activeTrackerName = state.activeGroup?.name ?: "Personal",
                        isLiveRates = state.rateSnapshot.isLive,
                        isSyncing = state.isSyncingRates,
                        pendingTransfersCount = state.settlementTransfers.size,
                        onOpenCurrencySettings = { viewModel.setSettingsDialogVisible(true) },
                        onOpenSettlement = { viewModel.setSettlementSheetVisible(true) },
                        onRefreshRates = viewModel::manualRefreshRates,
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }

                AnimatedContent(
                    targetState = state.activeMode,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    label = "mode_canvas_morph"
                ) { mode ->
                    when (mode) {
                        AppMode.SPLIT -> SplitModeScreen(
                            expenses = state.activeGroupExpenses,
                            homeCurrency = state.homeCurrency,
                            activeTrackerName = state.activeGroup?.name ?: "Personal",
                            isPersonalTracker = state.isCurrentTrackerPersonal,
                            groupMembers = state.effectiveGroupMembers,
                            isListeningVoice = state.isListeningVoice,
                            onSwipeRightSplit = viewModel::swipeRightToSplit,
                            onSwipeLeftArchive = viewModel::swipeLeftToArchive,
                            onCustomizeSplit = viewModel::toggleSplitParticipantDialog,
                            onPresetTap = viewModel::logQuickPreset,
                            onOpenAddDialog = { viewModel.setAddExpenseDialogVisible(true) },
                            onStartVoiceLog = viewModel::startVoiceExpenseLog,
                            onStopVoiceLog = viewModel::stopVoiceListening,
                            onLoadSampleTrip = viewModel::loadSampleTrip,
                            onOpenGroups = { viewModel.selectMode(AppMode.GROUPS) }
                        )

                        AppMode.GROUPS -> GroupsModeScreen(
                            groups = state.groups,
                            activeGroupId = state.activeGroup?.id ?: 0L,
                            homeCurrency = state.homeCurrency,
                            monthEndAutoEnabled = state.monthEndAutoEnabled,
                            nextMonthEndLabel = state.nextMonthEndLabel,
                            balanceForGroup = state::groupBalanceForYou,
                            totalSpendForGroup = state::groupTotalSpend,
                            expenseCountForGroup = state::groupExpenseCount,
                            onSelectGroup = { id -> viewModel.selectGroup(id, openSplitMode = true) },
                            onOpenCreateGroup = { viewModel.setCreateGroupDialogVisible(true) },
                            onOpenJoinGroup = { viewModel.setJoinGroupDialogVisible(true) },
                            onOpenSettlement = { id ->
                                viewModel.selectGroup(id, openSplitMode = false)
                                viewModel.setSettlementSheetVisible(true)
                            },
                            onDeleteGroup = viewModel::deleteGroup,
                            onLoadSampleGroups = viewModel::loadSampleTrip,
                            onExportPdf = { viewModel.exportActiveGroupPdf() },
                            onExportExcel = { viewModel.exportActiveGroupExcel() },
                            onToggleMonthEnd = viewModel::toggleMonthEndSchedule
                        )

                        AppMode.CONVERT -> ConvertModeScreen(
                            inputText = state.calculatorInput,
                            foreignCurrency = state.foreignCurrency,
                            homeCurrency = state.homeCurrency,
                            convertedHomeAmount = state.calculatorConvertedHome,
                            unitRate = state.unitExchangeRate,
                            rateSnapshot = state.rateSnapshot,
                            isSyncing = state.isSyncingRates,
                            splitEnabled = state.convertSplitEnabled,
                            onKeypadTap = viewModel::onKeypadTap,
                            onSwapCurrencies = viewModel::swapCurrencies,
                            onSelectForeignCurrency = viewModel::setForeignCurrency,
                            onSelectHomeCurrency = viewModel::setHomeCurrency,
                            onRefreshRates = viewModel::manualRefreshRates,
                            onToggleSplit = viewModel::toggleConvertSplit,
                            onLogAsExpense = viewModel::logConvertedExpense
                        )

                        AppMode.TRANSLATE -> TranslateModeScreen(
                            sourceLang = state.sourceLang,
                            targetLang = state.targetLang,
                            inputText = state.translateInput,
                            translatedOutput = state.translatedOutput,
                            isTranslating = state.isTranslating,
                            isSourceModelReady = state.isSourceModelReady,
                            isDownloadingModel = state.isDownloadingModel,
                            isListeningVoice = state.isListeningVoice,
                            isFullscreenVisible = state.isFullscreenTranslationVisible,
                            onInputChange = viewModel::onTranslateInputChange,
                            onSelectLanguages = viewModel::setLanguages,
                            onSwapLanguages = viewModel::swapLanguages,
                            onDownloadPack = viewModel::downloadCurrentLanguagePack,
                            onStartVoiceInput = viewModel::startVoiceTranslateInput,
                            onSpeak = viewModel::speakTranslation,
                            onSetFullscreenVisible = viewModel::setFullscreenTranslationVisible,
                            modifier = Modifier.padding(top = 12.dp)
                        )

                        AppMode.SCAN -> ScanModeScreen(
                            scannedItems = state.scannedItems,
                            isScanning = state.isScanningFrame,
                            isFrozen = state.isScanFrozen,
                            statusMessage = state.scanStatusMessage,
                            foreignCurrency = state.foreignCurrency,
                            homeCurrency = state.homeCurrency,
                            sourceLang = state.sourceLang,
                            targetLang = state.targetLang,
                            onFrameCaptured = viewModel::scanCameraFrame,
                            onPhotoPicked = viewModel::scanPhotoUri,
                            onResumeLive = viewModel::resumeLiveScan,
                            onLogItem = viewModel::logScannedItem,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }

    if (state.isSettlementSheetVisible) {
        SettlementSheet(
            memberContacts = state.effectiveMemberContacts,
            transfers = state.settlementTransfers,
            totalSplitSpend = state.totalSplitSpend,
            homeCurrency = state.homeCurrency,
            summaryText = state.settlementSummaryText,
            monthEndAutoEnabled = state.monthEndAutoEnabled,
            nextMonthEndLabel = state.nextMonthEndLabel,
            isExporting = state.isExportingReport,
            onAddMember = viewModel::addGroupMember,
            onRemoveMember = viewModel::removeGroupMember,
            onExportPdf = { viewModel.exportActiveGroupPdf() },
            onExportExcel = { viewModel.exportActiveGroupExcel() },
            onEmailMembers = { viewModel.sendMonthlyReportEmail() },
            onSendMemberWhatsApp = { contact -> viewModel.sendMemberWhatsApp(contact) },
            onToggleMonthEnd = viewModel::toggleMonthEndSchedule,
            onDismiss = { viewModel.setSettlementSheetVisible(false) }
        )
    }

    if (state.isSettingsDialogVisible) {
        CurrencySettingsDialog(
            homeCurrency = state.homeCurrency,
            foreignCurrency = state.foreignCurrency,
            rateSnapshot = state.rateSnapshot,
            onSelectHome = viewModel::setHomeCurrency,
            onSelectForeign = viewModel::setForeignCurrency,
            onDismiss = { viewModel.setSettingsDialogVisible(false) }
        )
    }

    if (state.isAddExpenseDialogVisible) {
        AddExpenseDialog(
            homeCurrency = state.homeCurrency,
            foreignCurrency = state.foreignCurrency,
            groupMembers = state.effectiveGroupMembers,
            onAdd = viewModel::addCustomExpense,
            onDismiss = { viewModel.setAddExpenseDialogVisible(false) }
        )
    }

    if (state.isCreateGroupDialogVisible) {
        CreateGroupDialog(
            defaultCurrency = state.homeCurrency,
            onCreate = viewModel::createGroup,
            onDismiss = { viewModel.setCreateGroupDialogVisible(false) }
        )
    }

    if (state.isJoinGroupDialogVisible) {
        JoinGroupDialog(
            onJoin = viewModel::joinGroup,
            onDismiss = { viewModel.setJoinGroupDialogVisible(false) }
        )
    }

    if (state.isThemePickerVisible) {
        ThemePickerDialog(
            selectedTheme = state.selectedTheme,
            secretUnlocked = state.isSecretThemeUnlocked,
            onSelectTheme = viewModel::selectTheme,
            onDismiss = { viewModel.setThemePickerVisible(false) }
        )
    }

    state.splitTargetExpense?.let { target ->
        SplitPickerDialog(
            expense = target,
            allMembers = state.effectiveGroupMembers,
            onConfirm = { participants -> viewModel.saveCustomSplit(target, participants) },
            onDismiss = { viewModel.toggleSplitParticipantDialog(null) }
        )
    }
}
