package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppMode
import com.example.data.model.GroupInviteCodec
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AppUpgradeSummary
import com.example.ui.components.AppUpgradeTracker
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.SettlementSheet
import com.example.ui.components.SplitPickerDialog
import com.example.ui.components.ThemeAnimatedBackdrop
import com.example.ui.components.ThumbModeRail
import com.example.ui.components.ThumbModeSwitcher
import com.example.ui.components.WhatsNewUpdatedDialog
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.screens.AppUpdateScreen
import com.example.ui.screens.ConvertModeScreen
import com.example.ui.screens.CreateGroupDialog
import com.example.ui.screens.FlightModeScreen
import com.example.ui.screens.WorldTimeScreen
import com.example.ui.screens.JoinGroupDialog
import com.example.ui.screens.LiveMapScreen
import com.example.ui.screens.SettingsModeScreen
import com.example.ui.screens.TranslateModeScreen
import com.example.ui.screens.WorldPulseSplashScreen
import com.example.ui.theme.QuickPocketTheme
import com.example.ui.theme.ThemeLauncherIconManager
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
            val systemDark = isSystemInDarkTheme()
            val useLightMode = when (state.appearanceMode) {
                com.example.ui.theme.AppearanceMode.SYSTEM ->
                    if (state.selectedTheme.isDarkPreferred) false else !systemDark
                com.example.ui.theme.AppearanceMode.LIGHT -> true
                com.example.ui.theme.AppearanceMode.DARK -> false
            }
            QuickPocketTheme(
                themeOption = state.selectedTheme,
                useLightMode = useLightMode
            ) {
                QuickPocketApp(viewModel = viewModel, useLightMode = useLightMode)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.data)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumedForUpdate()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            ThemeLauncherIconManager.applyIfNeeded(
                context = this,
                themeOption = viewModel.uiState.value.selectedTheme
            )
        }
    }
}

@Composable
private fun QuickPocketApp(
    viewModel: QuickPocketViewModel,
    useLightMode: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val context = LocalContext.current
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var recentUpgradeSummary by remember {
        mutableStateOf<AppUpgradeSummary?>(AppUpgradeTracker.checkForRecentUpgrade(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onNotificationPermissionGranted()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    BackHandler(enabled = state.activeMode != AppMode.FLIGHTS) {
        viewModel.selectMode(AppMode.FLIGHTS)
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

    val themeOption = state.selectedTheme
    val toastFlowPhase = rememberLivingShimmerPhase(durationMillis = 5200)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 560.dp

        ThemeAnimatedBackdrop(
            themeOption = themeOption,
            isLightOverride = useLightMode
        )
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    val pillShape = RoundedCornerShape(percent = 50)
                    val primary = MaterialTheme.colorScheme.primary
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .widthIn(max = 460.dp)
                            .shadow(14.dp, pillShape, ambientColor = primary.copy(alpha = 0.28f), spotColor = primary.copy(alpha = 0.35f))
                            .livingFluidGlass(
                                shape = pillShape,
                                isLight = useLightMode,
                                accent = primary,
                                interiorAlpha = if (useLightMode) 0.72f else 0.56f,
                                borderWidth = 1.dp,
                                shimmerPhase = toastFlowPhase,
                                highlightBorder = true
                            )
                            .padding(
                                start = 14.dp,
                                end = if (data.visuals.actionLabel != null) 8.dp else 16.dp,
                                top = 10.dp,
                                bottom = 10.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(primary.copy(alpha = 0.18f))
                                .border(0.75.dp, primary.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        data.visuals.actionLabel?.let { actionLabel ->
                            TextButton(onClick = { data.performAction() }) {
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = primary
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = state.activeMode != AppMode.SETTINGS && !isLandscapeCompact,
                    enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ThumbModeSwitcher(
                            activeMode = state.activeMode,
                            onSelectMode = viewModel::selectMode,
                            modifier = Modifier.widthIn(max = 580.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            val maxContentWidth = if (isLandscapeCompact) 1040.dp else 600.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .then(
                        if (isLandscapeCompact) Modifier.navigationBarsPadding()
                        else Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                    )
            ) {
                AnimatedVisibility(
                    visible = isLandscapeCompact && state.activeMode != AppMode.SETTINGS,
                    enter = fadeIn(tween(180)) + slideInHorizontally { -it / 2 },
                    exit = fadeOut(tween(140)) + slideOutHorizontally { -it / 2 }
                ) {
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        ThumbModeRail(
                            activeMode = state.activeMode,
                            onSelectMode = viewModel::selectMode
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BrandHeaderBar(
                        themeOption = state.selectedTheme,
                        isLight = useLightMode,
                        isSettingsOpen = state.activeMode == AppMode.SETTINGS,
                        compactLandscape = isLandscapeCompact,
                        onOpenSettings = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (state.activeMode == AppMode.SETTINGS) {
                                viewModel.selectMode(AppMode.FLIGHTS)
                            } else {
                                viewModel.selectMode(AppMode.SETTINGS)
                            }
                        },
                        modifier = Modifier.widthIn(max = maxContentWidth)
                    )

                val branchToConvert: (String) -> Unit = { code ->
                    viewModel.setForeignCurrency(code)
                    viewModel.selectMode(AppMode.CONVERT)
                }
                val branchToTranslate: (String) -> Unit = { targetCode ->
                    val src = if (state.sourceLang.equals(targetCode, ignoreCase = true) && !targetCode.equals("en", ignoreCase = true)) {
                        "en"
                    } else {
                        state.sourceLang
                    }
                    viewModel.setLanguages(src, targetCode)
                    viewModel.selectMode(AppMode.TRANSLATE)
                }

                AnimatedContent(
                    targetState = state.activeMode,
                    transitionSpec = {
                        val movingRight = targetState.ordinal >= initialState.ordinal
                        val enterSlide = slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { width -> if (movingRight) (width * 0.18f).toInt() else -(width * 0.18f).toInt() }
                        val exitSlide = slideOutHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) { width -> if (movingRight) -(width * 0.12f).toInt() else (width * 0.12f).toInt() }
                        val enterScale = scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        val exitScale = scaleOut(
                            targetScale = 0.95f,
                            animationSpec = tween(durationMillis = 160)
                        )
                        ((enterSlide + enterScale + fadeIn(tween(210))) togetherWith
                            (exitSlide + exitScale + fadeOut(tween(150)))) using SizeTransform(
                            clip = false,
                            sizeAnimationSpec = { _, _ ->
                                spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    label = "mode_canvas_bouncy_morph"
                ) { mode ->
                    when (mode) {
                        AppMode.FLIGHTS -> FlightModeScreen(
                            activeTheme = state.selectedTheme,
                            onOpenLiveMap = { viewModel.selectMode(AppMode.LIVE_MAP) },
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate
                        )

                        AppMode.LIVE_MAP -> LiveMapScreen(
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate
                        )

                        AppMode.TIME -> WorldTimeScreen(
                            onBranchToConvert = branchToConvert,
                            onBranchToTranslate = branchToTranslate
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
                            onStartVoiceInput = { holdMode -> viewModel.startVoiceTranslateInput(holdMode) },
                            onFinishVoiceInput = viewModel::finishVoiceTranslateInput,
                            onSpeak = viewModel::speakTranslation,
                            onSetFullscreenVisible = viewModel::setFullscreenTranslationVisible,
                            modifier = Modifier.padding(top = 12.dp)
                        )

                        AppMode.SETTINGS -> SettingsModeScreen(
                            homeCurrency = state.homeCurrency,
                            foreignCurrency = state.foreignCurrency,
                            rateSnapshot = state.rateSnapshot,
                            selectedTheme = state.selectedTheme,
                            appearanceMode = state.appearanceMode,
                            isCheckingUpdates = state.isCheckingUpdates,
                            autoUpdateEnabled = state.autoUpdateEnabled,
                            lastUpdateCheckMillis = state.lastUpdateCheckMillis,
                            isSyncingRates = state.isSyncingRates,
                            onSelectHome = viewModel::setHomeCurrency,
                            onSelectForeign = viewModel::setForeignCurrency,
                            onSelectTheme = viewModel::selectTheme,
                            onPickRandomTheme = viewModel::pickRandomTheme,
                            onSelectAppearanceMode = viewModel::selectAppearanceMode,
                            onToggleAutoUpdate = viewModel::toggleAutoUpdate,
                            onCheckUpdates = viewModel::checkForUpdatesManually,
                            onOpenUpdateInfo = viewModel::openUpdateInfoScreen,
                            onRefreshRates = viewModel::manualRefreshRates,
                            onBack = { viewModel.selectMode(AppMode.FLIGHTS) }
                        )
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(520))
        ) {
            WorldPulseSplashScreen(
                onFinish = { showSplash = false }
            )
        }
    }

    if (state.isSettlementSheetVisible) {
        val activeGroup = state.activeGroup
        val shareableLink = if (activeGroup != null && !activeGroup.isPersonal) {
            GroupInviteCodec.buildJoinLink(activeGroup)
        } else {
            ""
        }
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
            onDismiss = { viewModel.setSettlementSheetVisible(false) },
            groupName = activeGroup?.name ?: "Group",
            joinCode = activeGroup?.joinCode.orEmpty(),
            joinLink = shareableLink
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
            initialInput = state.prefillJoinInput,
            onJoin = viewModel::joinGroup,
            onDismiss = { viewModel.setJoinGroupDialogVisible(false) }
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

    val pendingRelease = state.availableRelease
    val isShowingUpdatePrompt = !showSplash && state.isUpdateScreenVisible && pendingRelease != null
    if (isShowingUpdatePrompt && pendingRelease != null) {
        AppUpdateScreen(
            release = pendingRelease,
            stage = state.updateStage,
            themeOption = state.selectedTheme,
            onPrimaryAction = viewModel::onUpdatePrimaryAction,
            onDismiss = viewModel::dismissUpdateScreen,
            onDownloadInBrowser = viewModel::openUpdateInBrowser
        )
    }

    val upgradeSummary = recentUpgradeSummary
    if (!showSplash && !isShowingUpdatePrompt && upgradeSummary != null) {
        WhatsNewUpdatedDialog(
            summary = upgradeSummary,
            onClose = {
                AppUpgradeTracker.markCurrentVersionSeen(context)
                recentUpgradeSummary = null
            }
        )
    }
}
