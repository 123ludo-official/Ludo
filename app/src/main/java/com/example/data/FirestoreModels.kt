package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Royal Player",
    val avatarId: Int = 0,
    val coins: Int = 12000,
    val gems: Int = 50,
    val level: Int = 1,
    val xp: Int = 0,
    val games: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val jackarooGames: Int = 0,
    val jackarooWins: Int = 0,
    val giftsSent: Int = 0,
    val vipTier: String = "none",
    val vipDailyClaimDate: String = "",
    val voiceEffect: String = "natural",
    val claimedAchievements: List<String> = emptyList(),
    val dailyXpDate: String = currentDayKey(),
    val dailyXpEarned: Int = 0,
    val dailyRewardDay: Int = 0,
    val dailyRewardLastDate: String = "",
    val dailyRewardMonthKey: String = currentMonthKey(),
    val dailyTaskDate: String = currentDayKey(),
    val dailyTaskPlayed: Int = 0,
    val dailyTaskWins: Int = 0,
    val dailyTaskClassicQuick: Int = 0,
    val dailyTaskKills: Int = 0,
    val dailyTaskUndo: Int = 0,
    val dailyTaskClaimedIds: List<String> = emptyList(),
    val dailyTaskAllClaimed: Boolean = false,
    val ownedCosmetics: List<String> = listOf("d0", "t0", "b0"),
    val equippedDice: String = "d0",
    val equippedToken: String = "t0",
    val equippedTheme: String = "b0",
    val tableSurface: String = "walnut",
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val botSpeedMs: Int = 420,
    val smartBot: Boolean = true,
    val undoEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val safeName = displayName.trim().ifBlank { "Royal Player" }.take(32)
        val safeOwned = ownedCosmetics.ifEmpty { listOf("d0", "t0", "b0") }.distinct().take(64)
        return mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "avatarId" to avatarId.coerceIn(0, 7),
            "coins" to coins.coerceIn(0, 100_000_000),
            "gems" to gems.coerceIn(0, 1_000_000),
            "level" to level.coerceIn(1, 100),
            "xp" to xp.coerceIn(0, 10_000_000),
            "games" to games.coerceIn(0, 1_000_000),
            "wins" to wins.coerceIn(0, 1_000_000),
            "losses" to losses.coerceIn(0, 1_000_000),
            "jackarooGames" to jackarooGames.coerceIn(0, 1_000_000),
            "jackarooWins" to jackarooWins.coerceIn(0, 1_000_000),
            "giftsSent" to giftsSent.coerceIn(0, 1_000_000),
            "vipTier" to vipTier.take(20),
            "vipDailyClaimDate" to vipDailyClaimDate.take(20),
            "voiceEffect" to voiceEffect.ifBlank { "natural" }.take(20),
            "claimedAchievements" to claimedAchievements.take(20),
            "dailyXpDate" to dailyXpDate.take(20),
            "dailyXpEarned" to dailyXpEarned.coerceIn(0, 2000),
            "dailyRewardDay" to dailyRewardDay.coerceIn(0, 7),
            "dailyRewardLastDate" to dailyRewardLastDate.take(20),
            "dailyRewardMonthKey" to dailyRewardMonthKey.take(20),
            "dailyTaskDate" to dailyTaskDate.take(20),
            "dailyTaskPlayed" to dailyTaskPlayed.coerceIn(0, 1000),
            "dailyTaskWins" to dailyTaskWins.coerceIn(0, 1000),
            "dailyTaskClassicQuick" to dailyTaskClassicQuick.coerceIn(0, 1000),
            "dailyTaskKills" to dailyTaskKills.coerceIn(0, 10_000),
            "dailyTaskUndo" to dailyTaskUndo.coerceIn(0, 1000),
            "dailyTaskClaimedIds" to dailyTaskClaimedIds.take(10),
            "dailyTaskAllClaimed" to dailyTaskAllClaimed,
            "ownedCosmetics" to safeOwned,
            "equippedDice" to equippedDice.ifBlank { "d0" }.take(40),
            "equippedToken" to equippedToken.ifBlank { "t0" }.take(40),
            "equippedTheme" to equippedTheme.ifBlank { "b0" }.take(40),
            "tableSurface" to tableSurface.take(30),
            "soundEnabled" to soundEnabled,
            "musicEnabled" to musicEnabled,
            "hapticsEnabled" to hapticsEnabled,
            "botSpeedMs" to botSpeedMs.coerceIn(150, 2000),
            "smartBot" to smartBot,
            "undoEnabled" to undoEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    companion object {
        fun currentDayKey(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            return fmt.format(Date())
        }

        fun currentMonthKey(): String {
            val fmt = SimpleDateFormat("yyyy-MM", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            return fmt.format(Date())
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "classic",
    val matchType: String = "bot",
    val won: Boolean = false,
    val winnerName: String = "Player",
    val turns: Int = 0,
    val rolls: Int = 0,
    val captures: Int = 0,
    val durationSec: Int = 0,
    val coinsDelta: Int = 0,
    val xpDelta: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        return mapOf(
            "userId" to uid,
            "mode" to mode.take(24),
            "matchType" to matchType.take(24),
            "won" to won,
            "winnerName" to winnerName.trim().ifBlank { "Player" }.take(40),
            "turns" to turns.coerceIn(0, 5000),
            "rolls" to rolls.coerceIn(0, 10_000),
            "captures" to captures.coerceIn(0, 500),
            "durationSec" to durationSec.coerceIn(0, 86_400),
            "coinsDelta" to coinsDelta.coerceIn(-1_000_000, 1_000_000),
            "xpDelta" to xpDelta.coerceIn(0, 10_000),
            "createdAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "Club Host",
    val title: String = "Lahore Royal Lounge",
    val topic: String = "Ludo & Jackaroo",
    val region: String = "Pakistan",
    val vipOnly: Boolean = false,
    val participantCount: Int = 0,
    val announcement: String = "Welcome to 123 Ludo! Respect every player and enjoy live games.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "hostId" to uid,
        "hostName" to hostName.trim().ifBlank { "Club Host" }.take(32),
        "title" to title.trim().ifBlank { "Royal Lounge" }.take(40),
        "topic" to topic.trim().ifBlank { "Ludo & Jackaroo" }.take(40),
        "region" to region.trim().ifBlank { "Pakistan" }.take(24),
        "vipOnly" to vipOnly,
        "participantCount" to participantCount.coerceIn(0, 50),
        "announcement" to announcement.trim().take(240),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class VoiceParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val avatarId: Int = 0,
    val vipTier: String = "none",
    val muted: Boolean = true,
    val voiceEffect: String = "natural",
    val seatIndex: Int = 0,
    val reactionId: String = "",
    val reactionSeq: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.trim().ifBlank { "Player" }.take(32),
        "avatarId" to avatarId.coerceIn(0, 7),
        "vipTier" to vipTier.ifBlank { "none" }.take(20),
        "muted" to muted,
        "voiceEffect" to voiceEffect.ifBlank { "natural" }.take(20),
        "seatIndex" to seatIndex.coerceIn(0, 11),
        "reactionId" to reactionId.take(32),
        "reactionSeq" to reactionSeq.coerceAtLeast(0),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "Player",
    val vipTier: String = "none",
    val kind: String = "chat",
    val text: String = "",
    val giftId: String = "",
    val giftCoins: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "senderName" to senderName.trim().ifBlank { "Player" }.take(32),
        "vipTier" to vipTier.ifBlank { "none" }.take(20),
        "kind" to kind.ifBlank { "chat" }.take(20),
        "text" to text.trim().ifBlank { "…" }.take(200),
        "giftId" to giftId.take(30),
        "giftCoins" to giftCoins.coerceIn(0, 100_000),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class VoiceClipPacket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "Player",
    val audioB64: String = "",
    val sampleRate: Int = 8000,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "senderName" to senderName.trim().ifBlank { "Player" }.take(32),
        "audioB64" to audioB64.take(15_900),
        "sampleRate" to sampleRate.coerceIn(8000, 16_000),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
