package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.audio.VoiceChatEngine
import com.example.auth.GoogleSignInHelper
import com.example.auth.SignInOutcome
import com.example.data.PlayerProfile
import com.example.data.PlayerRepository
import com.example.data.UiState
import com.example.engine.TableSurface
import com.example.ui.LudoViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.components.RulesDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.game.ArcadeEmeraldBackdrop
import com.example.ui.game.TableSurfaceBackdrop
import com.example.ui.screens.ArmoryScreen
import com.example.ui.screens.DailyHubScreen
import com.example.ui.screens.GameHubScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.JackarooScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VipScreen
import com.example.ui.screens.VoiceRoomsScreen
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ArcadeEmeraldNav
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LudoRoyalTheme
import com.example.ui.theme.WarmSand
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

enum class ClubTab(val route: String) {
    REWARDS("rewards"),
    GAME_HUB("game_hub"),
    LOBBY("lobby"),
    SALONS("salons"),
    PROFILE("profile")
}

class MainActivity : ComponentActivity() {
    private lateinit var soundEngine: SoundEngine
    private lateinit var hapticEngine: HapticEngine
    private lateinit var voiceEngine: VoiceChatEngine
    private lateinit var repository: PlayerRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        soundEngine = SoundEngine().also { it.start() }
        hapticEngine = HapticEngine(applicationContext)
        voiceEngine = VoiceChatEngine(applicationContext)
        repository = PlayerRepository(applicationContext)

        setContent {
            LudoRoyalTheme {
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val obs = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> soundEngine.onForegroundChanged(true)
                            Lifecycle.Event.ON_PAUSE -> {
                                soundEngine.onForegroundChanged(false)
                                voiceEngine.stopMic()
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(obs)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
                }

                LudoClubApp(
                    repository = repository,
                    soundEngine = soundEngine,
                    hapticEngine = hapticEngine,
                    voiceEngine = voiceEngine
                )
            }
        }
    }

    override fun onDestroy() {
        voiceEngine.release()
        soundEngine.release()
        super.onDestroy()
    }
}

@Composable
private fun LudoClubApp(
    repository: PlayerRepository,
    soundEngine: SoundEngine,
    hapticEngine: HapticEngine,
    voiceEngine: VoiceChatEngine
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { fa ->
            currentUser = fa.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            authBusy = true
            val silentUser = GoogleSignInHelper.attemptSilentSignIn(context)
            if (silentUser != null) currentUser = silentUser
            authBusy = false
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isLoading = authBusy,
            errorMessage = authError,
            onGoogleSignInClick = {
                scope.launch {
                    authBusy = true
                    authError = null
                    when (val res = GoogleSignInHelper.signInWithGoogleInteractive(context)) {
                        is SignInOutcome.Success -> currentUser = res.user
                        SignInOutcome.Cancelled -> authError = context.getString(R.string.auth_cancelled)
                        is SignInOutcome.Error -> authError = res.message
                    }
                    authBusy = false
                }
            }
        )
        return
    }

    key(user.uid) {
        val vm: LudoViewModel = viewModel(
            key = user.uid,
            factory = LudoViewModel.Factory(
                uid = user.uid,
                defaultDisplayName = user.displayName,
                repository = repository,
                soundEngine = soundEngine,
                hapticEngine = hapticEngine,
                voiceEngine = voiceEngine
            )
        )

        AuthenticatedClubShell(
            vm = vm,
            onSignOut = {
                scope.launch {
                    vm.leaveVoiceRoom()
                    GoogleSignInHelper.signOut(context)
                    currentUser = null
                }
            }
        )
    }
}

@Composable
private fun AuthenticatedClubShell(
    vm: LudoViewModel,
    onSignOut: () -> Unit
) {
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val matchesState by vm.matchesState.collectAsStateWithLifecycle()
    val voiceRoomsState by vm.voiceRoomsState.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val roomParticipants by vm.roomParticipants.collectAsStateWithLifecycle()
    val roomMessages by vm.roomMessages.collectAsStateWithLifecycle()
    val isMicLive by vm.isMicLive.collectAsStateWithLifecycle()
    val isSpeakerMuted by vm.isSpeakerMuted.collectAsStateWithLifecycle()
    val micLevel by vm.micLevel.collectAsStateWithLifecycle()
    val activeVoiceEffect by vm.activeVoiceEffect.collectAsStateWithLifecycle()

    val selectedVariant by vm.selectedVariant.collectAsStateWithLifecycle()
    val selectedMatchType by vm.selectedMatchType.collectAsStateWithLifecycle()
    val selectedEntryStake by vm.selectedEntryStake.collectAsStateWithLifecycle()
    val selectedJackarooMode by vm.selectedJackarooMode.collectAsStateWithLifecycle()
    val gameState by vm.gameState.collectAsStateWithLifecycle()
    val jackarooState by vm.jackarooState.collectAsStateWithLifecycle()
    val pawnHop by vm.pawnHop.collectAsStateWithLifecycle()
    val diceRollSeq by vm.diceRollSeq.collectAsStateWithLifecycle()
    val boardShakeSeq by vm.boardShakeSeq.collectAsStateWithLifecycle()
    val burst by vm.burst.collectAsStateWithLifecycle()
    val elapsedSec by vm.elapsedSec.collectAsStateWithLifecycle()
    val turnProgress by vm.turnProgress.collectAsStateWithLifecycle()
    val undoSecondsLeft by vm.undoSecondsLeft.collectAsStateWithLifecycle()
    val autoPlay by vm.autoPlay.collectAsStateWithLifecycle()
    val victorySummary by vm.victorySummary.collectAsStateWithLifecycle()
    val jackarooVictorySummary by vm.jackarooVictorySummary.collectAsStateWithLifecycle()
    val latestMatchReaction by vm.latestMatchReaction.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(ClubTab.LOBBY) }
    var showVipScreen by remember { mutableStateOf(false) }
    var showArmoryScreen by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    val profile: PlayerProfile? = (profileState as? UiState.Success)?.data
    if (profileState is UiState.Loading && profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TableSurfaceBackdrop(surface = TableSurface.WALNUT)
            CircularProgressIndicator(color = ChampagneGold)
        }
        return
    }

    val activeProfile = profile ?: PlayerProfile()
    val activeSurface = TableSurface.fromKey(activeProfile.tableSurface)

    val activeLudo = gameState
    val activeJackaroo = jackarooState

    if (activeLudo != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameScreen(
                state = activeLudo,
                profile = activeProfile,
                hopAnim = pawnHop,
                diceRollSeq = diceRollSeq,
                boardShakeSeq = boardShakeSeq,
                burst = burst,
                elapsedSec = elapsedSec,
                turnProgress = turnProgress,
                undoSecondsLeft = undoSecondsLeft,
                autoPlay = autoPlay,
                victorySummary = victorySummary,
                isMicLive = isMicLive,
                micLevel = micLevel,
                activeEffect = activeVoiceEffect,
                latestReaction = latestMatchReaction,
                onRollDice = { vm.rollDice(fromHumanTap = true) },
                onSelectQueueRoll = vm::selectQueueRoll,
                onTapPawn = vm::tapPawn,
                onUndoDice = vm::useUndoDice,
                onUseMagicTool = vm::activateMagicTool,
                onToggleAutoPlay = vm::toggleAutoPlay,
                onToggleMic = vm::setVoiceMicActive,
                onSelectEffect = vm::selectVoiceEffect,
                onSendReaction = vm::sendInMatchReaction,
                onMicPermissionDenied = vm::onMicPermissionDenied,
                onCycleSurface = vm::cycleTableSurface,
                onToggleHaptics = vm::toggleHaptics,
                onToggleMusic = vm::toggleMusic,
                onOpenRules = { showRules = true },
                onOpenSettings = { showSettings = true },
                onRematch = { vm.startMatch(activeLudo.variant, activeLudo.matchType, selectedEntryStake) },
                onExitToLobby = vm::exitMatch
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 84.dp)
            )
        }
    } else if (activeJackaroo != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            JackarooScreen(
                state = activeJackaroo,
                profile = activeProfile,
                elapsedSec = elapsedSec,
                victorySummary = jackarooVictorySummary,
                isMicLive = isMicLive,
                micLevel = micLevel,
                activeEffect = activeVoiceEffect,
                latestReaction = latestMatchReaction,
                onSelectCard = vm::selectJackarooCard,
                onExecuteOption = vm::executeJackarooOption,
                onTapMarble = vm::tapJackarooMarble,
                onBurnSelectedCard = vm::burnSelectedJackarooCard,
                onToggleMic = vm::setVoiceMicActive,
                onSelectEffect = vm::selectVoiceEffect,
                onSendReaction = vm::sendInMatchReaction,
                onMicPermissionDenied = vm::onMicPermissionDenied,
                onRematch = { vm.startJackarooMatch(activeJackaroo.mode, selectedEntryStake) },
                onExitToLobby = vm::exitMatch
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 84.dp)
            )
        }
    } else if (showVipScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            TableSurfaceBackdrop(surface = activeSurface)
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { inner ->
                VipScreen(
                    profile = activeProfile,
                    onSelectVipTier = vm::setVipTier,
                    onClaimDailyVipBonus = vm::claimVipDailyBonus,
                    onBack = { showVipScreen = false },
                    modifier = Modifier.padding(inner)
                )
            }
        }
    } else if (showArmoryScreen) {
        BackHandler { showArmoryScreen = false }
        Box(modifier = Modifier.fillMaxSize()) {
            ArcadeEmeraldBackdrop()
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { inner ->
                Column(modifier = Modifier.fillMaxSize().padding(inner)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showArmoryScreen = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ChampagneGold
                            )
                        }
                        Text(
                            text = "Royal Armory & Collection",
                            color = ChampagneGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                    ArmoryScreen(
                        profile = activeProfile,
                        onExchangeCoins = vm::exchangeCoinsForGems,
                        onBuyOrEquip = vm::buyOrEquipCosmetic,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    } else {
        if (currentTab != ClubTab.LOBBY) {
            BackHandler { currentTab = ClubTab.LOBBY }
        }

        val hasUnclaimedDaily = activeProfile.dailyRewardLastDate != PlayerProfile.currentDayKey()
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            ArcadeEmeraldBackdrop()

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && activeRoom == null) {
                        NavigationBar(
                            containerColor = ArcadeEmeraldNav.copy(alpha = 0.97f),
                            tonalElevation = 10.dp
                        ) {
                            ClubTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                    icon = {
                                        val isBattle = tab == ClubTab.LOBBY
                                        val isEvents = tab == ClubTab.REWARDS
                                        val iconNode: @Composable () -> Unit = {
                                            if (isBattle && selected) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(Color(0xFF47E598), Color(0xFF158A48))
                                                            )
                                                        )
                                                        .border(1.5.dp, ChampagneGold, CircleShape)
                                                ) {
                                                    Icon(
                                                        imageVector = tabIcon(tab, true),
                                                        contentDescription = tabLabel(tab),
                                                        tint = Color.White,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = tabIcon(tab, selected),
                                                    contentDescription = tabLabel(tab),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        if (isEvents && hasUnclaimedDaily) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = Color(0xFFFF3B30), contentColor = Color.White) {
                                                        Text("1", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            ) { iconNode() }
                                        } else {
                                            iconNode()
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = WarmSand.copy(alpha = 0.85f),
                                        unselectedTextColor = WarmSand.copy(alpha = 0.85f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && activeRoom == null) {
                        NavigationRail(
                            containerColor = EspressoSurface.copy(alpha = 0.94f),
                            modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                        ) {
                            ClubTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("rail_${tab.route}"),
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = BurnishedGold.copy(alpha = 0.18f),
                                        unselectedIconColor = WarmSand,
                                        unselectedTextColor = WarmSand
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (currentTab) {
                            ClubTab.LOBBY -> LobbyScreen(
                                profile = activeProfile,
                                selectedVariant = selectedVariant,
                                selectedMatchType = selectedMatchType,
                                selectedEntryStake = selectedEntryStake,
                                selectedJackarooMode = selectedJackarooMode,
                                onSelectVariant = vm::selectVariant,
                                onSelectMatchType = vm::selectMatchType,
                                onSelectEntryStake = vm::selectEntryStake,
                                onSelectJackarooMode = vm::selectJackarooMode,
                                onSelectSurface = vm::setTableSurface,
                                onStartMatch = { vm.startMatch() },
                                onStartJackaroo = { vm.startJackarooMatch() },
                                onOpenRules = { showRules = true },
                                onOpenSettings = { showSettings = true },
                                onOpenProfile = { currentTab = ClubTab.PROFILE },
                                onOpenVip = { showVipScreen = true },
                                onOpenArmory = { showArmoryScreen = true },
                                onShowToast = vm::showToast,
                                onToggleSound = vm::toggleSound,
                                onToggleMusic = vm::toggleMusic
                            )
                            ClubTab.GAME_HUB -> GameHubScreen(
                                profile = activeProfile,
                                onLaunchLudo = { variant, matchType, stake ->
                                    vm.startMatch(variant, matchType, stake)
                                },
                                onLaunchJackaroo = { mode, stake ->
                                    vm.startJackarooMatch(mode, stake)
                                },
                                onSelectSurface = vm::setTableSurface,
                                onOpenArmory = { showArmoryScreen = true },
                                onShowToast = vm::showToast
                            )
                            ClubTab.SALONS -> VoiceRoomsScreen(
                                profile = activeProfile,
                                roomsState = voiceRoomsState,
                                activeRoom = activeRoom,
                                participants = roomParticipants,
                                messages = roomMessages,
                                isMicLive = isMicLive,
                                isSpeakerMuted = isSpeakerMuted,
                                micLevel = micLevel,
                                activeEffect = activeVoiceEffect,
                                onCreateRoom = vm::createAndJoinVoiceRoom,
                                onJoinRoom = vm::joinVoiceRoom,
                                onLeaveRoom = vm::leaveVoiceRoom,
                                onToggleMic = vm::setVoiceMicActive,
                                onToggleSpeaker = vm::toggleSalonSpeaker,
                                onSelectEffect = vm::selectVoiceEffect,
                                onSwitchSeat = vm::switchSalonSeat,
                                onSendSeatReaction = vm::sendRoomSeatReaction,
                                onUpdateAnnouncement = vm::updateRoomAnnouncement,
                                onSendChat = vm::sendRoomChat,
                                onSendGift = vm::sendRoomGift,
                                onOpenVip = { showVipScreen = true },
                                onOpenRewards = {
                                    vm.leaveVoiceRoom()
                                    currentTab = ClubTab.REWARDS
                                },
                                onShowToast = vm::showToast,
                                onMicPermissionDenied = vm::onMicPermissionDenied
                            )
                            ClubTab.REWARDS -> DailyHubScreen(
                                profile = activeProfile,
                                onClaimDailyReward = vm::claimDailyReward,
                                onClaimDailyTask = vm::claimDailyTask,
                                onClaimCompleteAll = vm::claimCompleteAllTasksBonus,
                                onClaimAchievement = vm::claimAchievement,
                                onGoPlay = { currentTab = ClubTab.LOBBY }
                            )
                            ClubTab.PROFILE -> ProfileScreen(
                                profile = activeProfile,
                                matchesState = matchesState,
                                onUpdateIdentity = vm::updateIdentity,
                                onOpenVip = { showVipScreen = true },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRules) {
        RulesDialog(
            initialVariant = activeLudo?.variant ?: selectedVariant,
            onDismiss = { showRules = false }
        )
    }

    if (showSettings) {
        SettingsDialog(
            profile = activeProfile,
            onDismiss = { showSettings = false },
            onToggleSound = vm::toggleSound,
            onToggleMusic = vm::toggleMusic,
            onToggleHaptics = vm::toggleHaptics,
            onSelectSurface = vm::setTableSurface,
            onSaveBotSettings = vm::updateMatchSettings
        )
    }
}

private fun tabIcon(tab: ClubTab, selected: Boolean) = when (tab) {
    ClubTab.REWARDS -> if (selected) Icons.Filled.CardGiftcard else Icons.Outlined.CardGiftcard
    ClubTab.GAME_HUB -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
    ClubTab.LOBBY -> if (selected) Icons.Filled.Casino else Icons.Outlined.Casino
    ClubTab.SALONS -> if (selected) Icons.Filled.Forum else Icons.Outlined.Forum
    ClubTab.PROFILE -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
}

@Composable
private fun tabLabel(tab: ClubTab): String = when (tab) {
    ClubTab.REWARDS -> "Events"
    ClubTab.GAME_HUB -> "Game Hub"
    ClubTab.LOBBY -> "Battle"
    ClubTab.SALONS -> "Chat"
    ClubTab.PROFILE -> "Social"
}
