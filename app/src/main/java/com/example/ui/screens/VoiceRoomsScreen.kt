package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.PlayerProfile
import com.example.data.RoomMessage
import com.example.data.UiState
import com.example.data.VoiceParticipant
import com.example.data.VoiceRoom
import com.example.engine.ProgressionCatalog
import com.example.engine.VipTier
import com.example.engine.VirtualGiftDef
import com.example.engine.VoiceEffect
import com.example.ui.components.AvatarCrest
import com.example.ui.components.ReactionEmojiArt
import com.example.ui.components.ReactionPickerSheet
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.BurnishedOak
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRuby
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.LeatherBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSand
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun VoiceRoomsScreen(
    profile: PlayerProfile,
    roomsState: UiState<List<VoiceRoom>>,
    activeRoom: VoiceRoom?,
    participants: List<VoiceParticipant>,
    messages: List<RoomMessage>,
    isMicLive: Boolean,
    isSpeakerMuted: Boolean,
    micLevel: Float,
    activeEffect: VoiceEffect,
    onCreateRoom: (title: String, topic: String, region: String, vipOnly: Boolean) -> Unit,
    onJoinRoom: (VoiceRoom) -> Unit,
    onLeaveRoom: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onToggleSpeaker: () -> Unit,
    onSelectEffect: (VoiceEffect) -> Unit,
    onSwitchSeat: (Int) -> Unit,
    onSendSeatReaction: (String) -> Unit,
    onUpdateAnnouncement: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (VirtualGiftDef, String) -> Unit,
    onOpenVip: () -> Unit,
    onOpenRewards: () -> Unit,
    onShowToast: (String) -> Unit,
    onMicPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeRoom != null) {
        ActiveSalonRoomView(
            room = activeRoom,
            profile = profile,
            participants = participants,
            messages = messages,
            isMicLive = isMicLive,
            isSpeakerMuted = isSpeakerMuted,
            micLevel = micLevel,
            activeEffect = activeEffect,
            onLeave = onLeaveRoom,
            onToggleMic = onToggleMic,
            onToggleSpeaker = onToggleSpeaker,
            onSelectEffect = onSelectEffect,
            onSwitchSeat = onSwitchSeat,
            onSendSeatReaction = onSendSeatReaction,
            onUpdateAnnouncement = onUpdateAnnouncement,
            onSendChat = onSendChat,
            onSendGift = onSendGift,
            onOpenRewards = onOpenRewards,
            onShowToast = onShowToast,
            onMicPermissionDenied = onMicPermissionDenied,
            modifier = modifier
        )
        return
    }

    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.voice_rooms_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = "Meet players, voice chat live, and share virtual gifts",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmSand
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("create_voice_room_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.voice_create_room), fontWeight = FontWeight.Bold)
            }
        }

        when (roomsState) {
            UiState.Loading -> {
                Text("Tuning public salons…", color = WarmSand, style = MaterialTheme.typography.bodyMedium)
            }
            is UiState.Error -> {
                Text(roomsState.message, color = DangerRuby, style = MaterialTheme.typography.bodyMedium)
            }
            is UiState.Success -> {
                val rooms = roomsState.data
                rooms.forEach { room ->
                    val vipAllowed = !room.vipOnly || VipTier.fromKey(profile.vipTier) != VipTier.NONE
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EspressoSurface.copy(alpha = 0.92f)),
                        border = BorderStroke(
                            width = if (room.vipOnly) 1.5.dp else 1.dp,
                            color = if (room.vipOnly) ChampagneGold else LeatherBorder
                        ),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .testTag("voice_room_card_${room.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = if (room.vipOnly) BurnishedGold else BurnishedOak,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (room.vipOnly) Icons.Outlined.WorkspacePremium else Icons.Outlined.Public,
                                        contentDescription = null,
                                        tint = if (room.vipOnly) WalnutDark else ChampagneGold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${room.topic}  •  ${room.region}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmIvory,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Host: ${room.hostName}  •  ${room.participantCount} active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSand
                                )
                            }
                            Button(
                                onClick = {
                                    if (vipAllowed) onJoinRoom(room) else onOpenVip()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (vipAllowed) EmeraldSeat else EspressoCard,
                                    contentColor = WarmIvory
                                ),
                                border = BorderStroke(1.dp, if (vipAllowed) ChampagneGold else BurnishedGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("join_room_${room.id}")
                            ) {
                                if (!vipAllowed) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChampagneGold)
                                    Spacer(Modifier.size(4.dp))
                                    Text("VIP", color = ChampagneGold, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("Enter", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("${profile.displayName}'s Majlis") }
        var topic by remember { mutableStateOf("Ludo & Jackaroo Chat") }
        var region by remember { mutableStateOf("Pakistan") }
        var vipOnly by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = EspressoSurface,
            titleContentColor = ChampagneGold,
            textContentColor = WarmIvory,
            title = { Text("Host Global Voice Salon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 40) title = it },
                        label = { Text("Salon Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = LeatherBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_title_input")
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { if (it.length <= 40) topic = it },
                        label = { Text("Topic") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = LeatherBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("VIP Members Only", style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                        Switch(
                            checked = vipOnly,
                            onCheckedChange = { vipOnly = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WalnutDark,
                                checkedTrackColor = ChampagneGold
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateRoom(title, topic, region, vipOnly)
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                    modifier = Modifier.testTag("confirm_create_room")
                ) {
                    Text("Open Salon", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(stringResource(R.string.close_cd), color = WarmSand)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveSalonRoomView(
    room: VoiceRoom,
    profile: PlayerProfile,
    participants: List<VoiceParticipant>,
    messages: List<RoomMessage>,
    isMicLive: Boolean,
    isSpeakerMuted: Boolean,
    micLevel: Float,
    activeEffect: VoiceEffect,
    onLeave: () -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onToggleSpeaker: () -> Unit,
    onSelectEffect: (VoiceEffect) -> Unit,
    onSwitchSeat: (Int) -> Unit,
    onSendSeatReaction: (String) -> Unit,
    onUpdateAnnouncement: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (VirtualGiftDef, String) -> Unit,
    onOpenRewards: () -> Unit,
    onShowToast: (String) -> Unit,
    onMicPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onLeave)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var draftChat by remember { mutableStateOf("") }
    var showChatComposer by remember { mutableStateOf(false) }
    var showReactionSheet by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showFxMenu by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }

    val totalGiftCoins = remember(messages) {
        messages.filter { it.kind == "gift" }.sumOf { it.giftCoins }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleMic(true) else onMicPermissionDenied()
    }

    val floatAnim = rememberInfiniteTransition(label = "badge_float")
    val badgeBob by floatAnim.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Video-inspired night skyline + starfield luxury backdrop
        NightSkylineSalonBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Salon Bar (Host crest, title, ID pill, share, menu, power leave)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AvatarCrest(avatarId = (room.hostId.hashCode().and(7)), size = 38.dp, borderColor = ChampagneGold)
                        Column {
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvory,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${room.id.take(10)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB6C2D9)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString("${room.title} • Salon ID: ${room.id}"))
                                onShowToast("Salon invite copied to clipboard")
                            },
                            modifier = Modifier.size(44.dp).testTag("salon_share_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share salon", tint = WarmIvory, modifier = Modifier.size(20.dp))
                        }

                        Box {
                            IconButton(
                                onClick = { showHeaderMenu = true },
                                modifier = Modifier.size(44.dp).testTag("salon_more_btn")
                            ) {
                                Icon(Icons.Filled.MoreHoriz, contentDescription = "Salon options", tint = WarmIvory)
                            }
                            DropdownMenu(
                                expanded = showHeaderMenu,
                                onDismissRequest = { showHeaderMenu = false },
                                containerColor = EspressoSurface
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit Announcement", color = WarmIvory) },
                                    onClick = {
                                        showHeaderMenu = false
                                        showAnnouncementDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Voice FX (${activeEffect.label})", color = ChampagneGold) },
                                    onClick = {
                                        showHeaderMenu = false
                                        showFxMenu = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Leave Salon", color = DangerRuby) },
                                    onClick = {
                                        showHeaderMenu = false
                                        onLeave()
                                    }
                                )
                            }
                        }

                        IconButton(
                            onClick = onLeave,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("leave_salon_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PowerSettingsNew,
                                contentDescription = stringResource(R.string.game_back_cd),
                                tint = WarmIvory
                            )
                        }
                    }
                }

                // Trophy / Gifts Rank + Active Listener Count Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0x881A2236),
                        border = BorderStroke(1.dp, Color(0x55F2C94C)),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "$totalGiftCoins",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = Color(0x881A2236),
                        border = BorderStroke(1.dp, Color(0x448FA6CC)),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            AvatarCrest(avatarId = profile.avatarId, size = 20.dp, borderColor = ChampagneGold)
                            Text(
                                text = "${participants.size} online",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD6E0F5)
                            )
                        }
                    }
                }
            }

            // 12-Seat Speaker Stage: Seat 1 Top Center + Row 2..6 + Row 7..12
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val seat0User = participants.firstOrNull { it.seatIndex == 0 }
                SpeakerSeatBadge(
                    seatIndex = 0,
                    seatLabel = seat0User?.displayName ?: "Seat 1",
                    participant = seat0User,
                    isSelf = seat0User?.userId == profile.userId,
                    selfMicLevel = micLevel,
                    circleSize = 58.dp,
                    onClick = { if (seat0User == null) onSwitchSeat(0) }
                )

                // Seats 2..6
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (seatIdx in 1..5) {
                        val seatUser = participants.firstOrNull { it.seatIndex == seatIdx }
                        SpeakerSeatBadge(
                            seatIndex = seatIdx,
                            seatLabel = seatUser?.displayName ?: "${seatIdx + 1}",
                            participant = seatUser,
                            isSelf = seatUser?.userId == profile.userId,
                            selfMicLevel = micLevel,
                            circleSize = 46.dp,
                            onClick = { if (seatUser == null) onSwitchSeat(seatIdx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Seats 7..12
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (seatIdx in 6..11) {
                        val seatUser = participants.firstOrNull { it.seatIndex == seatIdx }
                        SpeakerSeatBadge(
                            seatIndex = seatIdx,
                            seatLabel = seatUser?.displayName ?: "${seatIdx + 1}",
                            participant = seatUser,
                            isSelf = seatUser?.userId == profile.userId,
                            selfMicLevel = micLevel,
                            circleSize = 46.dp,
                            onClick = { if (seatUser == null) onSwitchSeat(seatIdx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Welcome Banner + Announcement Card + Chat Feed + Floating Right Badges
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 62.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Emerald Welcome Box (Video Match)
                    Surface(
                        color = Color(0x8813262E),
                        border = BorderStroke(1.dp, Color(0x5536D399)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Welcome to 123 Ludo. Please respect each other and chat in a decent manner.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4ADE80),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    // Editable Announcement Card
                    Surface(
                        color = Color(0x9911192B),
                        border = BorderStroke(1.dp, Color(0x4494A3B8)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAnnouncementDialog = true }
                            .testTag("salon_announcement_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Announcement:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmIvory,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Announcement",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = room.announcement.ifBlank { "Tap to post a salon announcement…" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Live Messages / Gifts Scroll Feed
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(messages) { msg ->
                            val isGift = msg.kind == "gift"
                            Surface(
                                color = if (isGift) Color(0xAA4A2511) else Color(0x880E1627),
                                border = BorderStroke(1.dp, if (isGift) ChampagneGold.copy(alpha = 0.7f) else Color(0x3364748B)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (msg.vipTier != "none") {
                                        Icon(
                                            imageVector = Icons.Outlined.WorkspacePremium,
                                            contentDescription = "VIP",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "${msg.senderName}: ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmIvory
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Right-Side Animated Shortcut Badges (Rankings & Rewards)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(y = badgeBob.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color(0xCC3B1D74),
                        border = BorderStroke(1.2.dp, ChampagneGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { showGiftSheet = true }
                            .testTag("salon_floating_rankings")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Icon(Icons.Outlined.EmojiEvents, contentDescription = "Rankings", tint = ChampagneGold, modifier = Modifier.size(22.dp))
                            Text("Rankings", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, maxLines = 1)
                        }
                    }

                    Surface(
                        color = Color(0xCC6D1B4B),
                        border = BorderStroke(1.2.dp, Color(0xFFFF80AB)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable(onClick = onOpenRewards)
                            .testTag("salon_floating_rewards")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Icon(Icons.Outlined.CardGiftcard, contentDescription = "Rewards", tint = Color(0xFFFFD54F), modifier = Modifier.size(22.dp))
                            Text("Rewards", style = MaterialTheme.typography.labelSmall, color = WarmIvory, maxLines = 1)
                        }
                    }
                }
            }

            // Optional expandable chat input row
            AnimatedVisibility(visible = showChatComposer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftChat,
                        onValueChange = { if (it.length <= 200) draftChat = it },
                        placeholder = { Text("Say something…", color = Color(0xFF94A3B8)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = Color(0xFF475569),
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedContainerColor = Color(0xCC0F172A),
                            unfocusedContainerColor = Color(0xCC0F172A)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("salon_chat_input")
                    )
                    IconButton(
                        onClick = {
                            val trimmed = draftChat.trim()
                            if (trimmed.isNotEmpty()) {
                                onSendChat(trimmed)
                                draftChat = ""
                                showChatComposer = false
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(BurnishedGold)
                            .testTag("salon_send_chat_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = WalnutDark)
                    }
                }
            }

            // Bottom Salon Control Dock (Speaker, Mic, 3D Emoji Picker, Say Something, Voice FX, Gift Box)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onToggleSpeaker,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xBB1E293B))
                        .testTag("salon_speaker_btn")
                ) {
                    Icon(
                        imageVector = if (isSpeakerMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = if (isSpeakerMuted) "Unmute Speaker" else "Mute Speaker",
                        tint = if (isSpeakerMuted) DangerRuby else WarmIvory,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        if (isMicLive) {
                            onToggleMic(false)
                        } else {
                            val ok = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (ok) onToggleMic(true) else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isMicLive) EmeraldSeat else Color(0xBB1E293B))
                        .testTag("salon_mic_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isMicLive) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = if (isMicLive) stringResource(R.string.voice_mic_on) else stringResource(R.string.voice_mic_off),
                        tint = WarmIvory,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Custom 3D Emoji Sheet Button
                Surface(
                    color = Color(0xBB1E293B),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0x55F2C94C)),
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { showReactionSheet = true }
                        .testTag("salon_emoji_picker_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ReactionEmojiArt(reactionId = "grin", size = 30.dp, animate = false)
                    }
                }

                // "Say something" pill
                Surface(
                    color = Color(0xBB1E293B),
                    border = BorderStroke(1.dp, Color(0x4464748B)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clickable { showChatComposer = !showChatComposer }
                        .testTag("salon_say_something_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Say something",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Voice FX dropdown trigger
                Box {
                    IconButton(
                        onClick = { showFxMenu = true },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB1E293B))
                            .testTag("salon_fx_btn")
                    ) {
                        Icon(
                            imageVector = if (isMicLive) Icons.Filled.GraphicEq else Icons.Outlined.AutoAwesome,
                            contentDescription = "Voice FX",
                            tint = ChampagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showFxMenu,
                        onDismissRequest = { showFxMenu = false },
                        containerColor = EspressoSurface
                    ) {
                        VoiceEffect.entries.forEach { fx ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = fx.label,
                                        color = if (fx == activeEffect) ChampagneGold else WarmIvory,
                                        fontWeight = if (fx == activeEffect) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    showFxMenu = false
                                    onSelectEffect(fx)
                                }
                            )
                        }
                    }
                }

                // Virtual Gift Box CTA
                Surface(
                    color = Color(0xFF7C1C45),
                    border = BorderStroke(1.2.dp, ChampagneGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { showGiftSheet = true }
                        .testTag("salon_gift_box_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CardGiftcard,
                            contentDescription = "Send Gift",
                            tint = Color(0xFFFFE082),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    if (showReactionSheet) {
        ReactionPickerSheet(
            onSelect = { emoji -> onSendSeatReaction(emoji.id) },
            onDismiss = { showReactionSheet = false }
        )
    }

    if (showGiftSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = Color(0xFF141B29),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Send Virtual Gift to ${room.hostName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                ProgressionCatalog.virtualGifts.forEach { gift ->
                    Surface(
                        color = Color(0xFF1E293B),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSendGift(gift, room.hostName)
                                showGiftSheet = false
                            }
                            .testTag("send_gift_${gift.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = ChampagneGold)
                                Column {
                                    Text(gift.name, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                    Text(gift.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                }
                            }
                            Text(
                                text = if (gift.gemCost > 0) "${gift.gemCost} Gems" else "${gift.coinCost} Coins",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAnnouncementDialog) {
        var draftAnn by remember(room.announcement) { mutableStateOf(room.announcement) }
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            containerColor = EspressoSurface,
            titleContentColor = ChampagneGold,
            textContentColor = WarmIvory,
            title = { Text("Salon Announcement") },
            text = {
                OutlinedTextField(
                    value = draftAnn,
                    onValueChange = { if (it.length <= 240) draftAnn = it },
                    label = { Text("Announcement message") },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = LeatherBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("announcement_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateAnnouncement(draftAnn)
                        showAnnouncementDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = WalnutDark),
                    modifier = Modifier.testTag("save_announcement_btn")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) {
                    Text(stringResource(R.string.close_cd), color = WarmSand)
                }
            }
        )
    }
}

@Composable
private fun SpeakerSeatBadge(
    seatIndex: Int,
    seatLabel: String,
    participant: VoiceParticipant?,
    isSelf: Boolean,
    selfMicLevel: Float,
    circleSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeVoice = participant != null && !participant.muted && (!isSelf || selfMicLevel > 0.08f)

    // Timed ~3.0s animated emoji reaction directly over this participant's seat avatar!
    val seq = participant?.reactionSeq ?: 0
    val rId = participant?.reactionId.orEmpty()
    var initialBaselineHandled by remember(participant?.userId) { mutableStateOf(false) }
    var visibleReactionId by remember(participant?.userId) { mutableStateOf<String?>(null) }
    var lastPlayedSeq by remember(participant?.userId) { mutableIntStateOf(0) }
    val popScale = remember { Animatable(0.2f) }
    val popAlpha = remember { Animatable(0f) }

    LaunchedEffect(seq, rId) {
        if (!initialBaselineHandled) {
            initialBaselineHandled = true
            // Ignore stale reaction already sitting on doc on room join unless it changes live
            lastPlayedSeq = seq
            return@LaunchedEffect
        }
        if (seq > lastPlayedSeq && rId.isNotEmpty()) {
            lastPlayedSeq = seq
            visibleReactionId = rId
            popScale.snapTo(0.25f)
            popAlpha.snapTo(1f)
            popScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
            )
            delay(2500)
            popAlpha.animateTo(0f, animationSpec = tween(260))
            visibleReactionId = null
        }
    }

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick)
            .testTag("salon_seat_${seatIndex + 1}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(circleSize + 10.dp)
        ) {
            if (participant != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .border(
                            width = if (activeVoice) 2.6.dp else 1.4.dp,
                            color = if (activeVoice) EmeraldSeat else if (participant.vipTier != "none") ChampagneGold else Color(0x8894A3B8),
                            shape = CircleShape
                        )
                ) {
                    AvatarCrest(avatarId = participant.avatarId, size = circleSize - 4.dp)
                }

                // Small mic mute dot when seated
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (participant.muted) Color(0xFF334155) else EmeraldSeat)
                        .border(1.dp, Color(0xFF0F172A), CircleShape)
                ) {
                    Icon(
                        imageVector = if (participant.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = null,
                        tint = WarmIvory,
                        modifier = Modifier.size(11.dp)
                    )
                }

                // 3.0-second animated 3D Emoji overlay directly over speaker avatar
                val activeReact = visibleReactionId
                if (activeReact != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(circleSize + 10.dp)
                            .alpha(popAlpha.value)
                    ) {
                        ReactionEmojiArt(
                            reactionId = activeReact,
                            size = circleSize + 6.dp,
                            animate = true,
                            popProgress = popScale.value
                        )
                    }
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(Color(0x5522304A))
                        .border(1.dp, Color(0x448FA6CC), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Open Seat ${seatIndex + 1}",
                        tint = Color(0xFFD0DCF0).copy(alpha = 0.72f),
                        modifier = Modifier.size(circleSize * 0.44f)
                    )
                }
            }
        }

        if (participant != null) {
            Surface(
                color = Color(0xAA0F172A),
                border = BorderStroke(0.8.dp, if (participant.vipTier != "none") ChampagneGold else Color(0x4464748B)),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = seatLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (participant.vipTier != "none") ChampagneGold else WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        } else {
            Text(
                text = seatLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD0DCF0),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NightSkylineSalonBackdrop(modifier: Modifier = Modifier) {
    val twinkleAnim = rememberInfiniteTransition(label = "stars")
    val pulse by twinkleAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF0B1020),
                    0.45f to Color(0xFF151C36),
                    0.78f to Color(0xFF28205A),
                    1.0f to Color(0xFF1E1142)
                )
            )
        )

        // Subtle glowing horizon aura
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x559B51E0), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.86f),
                radius = w * 0.8f
            ),
            radius = w * 0.8f,
            center = Offset(w * 0.5f, h * 0.86f)
        )

        // Starfield
        for (i in 0 until 42) {
            val sx = ((i * 197 + 43) % 1000) / 1000f * w
            val sy = ((i * 313 + 71) % 680) / 1000f * h
            val alpha = 0.25f + 0.55f * ((sin(pulse + i * 0.7f) + 1f) * 0.5f)
            val rad = if (i % 5 == 0) 2.4f else 1.4f
            drawCircle(Color(0xFFE0ECFF).copy(alpha = alpha), radius = rad, center = Offset(sx, sy))
        }

        // Architectural city skyline silhouette at bottom
        val baseY = h
        val towers = listOf(
            0.00f to 0.19f, 0.08f to 0.25f, 0.16f to 0.16f, 0.23f to 0.30f,
            0.33f to 0.21f, 0.43f to 0.27f, 0.54f to 0.18f, 0.62f to 0.29f,
            0.73f to 0.22f, 0.82f to 0.26f, 0.91f to 0.17f
        )
        towers.forEachIndexed { idx, (xFrac, hFrac) ->
            val tw = w * 0.11f
            val th = h * hFrac
            val tx = w * xFrac
            val ty = baseY - th
            drawRect(
                color = if (idx % 2 == 0) Color(0xFF1A1440) else Color(0xFF231954),
                topLeft = Offset(tx, ty),
                size = Size(tw, th)
            )
            // Warm lit architectural window dots
            val cols = 3
            val rows = (th / 28f).toInt().coerceIn(2, 8)
            for (rIdx in 1 until rows) {
                for (cIdx in 0 until cols) {
                    if ((rIdx + cIdx + idx) % 3 == 0) {
                        drawRect(
                            color = Color(0x99FDE68A),
                            topLeft = Offset(tx + tw * (0.20f + cIdx * 0.26f), ty + rIdx * 24f),
                            size = Size(4f, 6f)
                        )
                    }
                }
            }
        }
    }
}
