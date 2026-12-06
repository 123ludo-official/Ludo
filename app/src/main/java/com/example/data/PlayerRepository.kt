package com.example.data

import android.content.Context
import com.example.R
import com.example.engine.GameVariant
import com.example.engine.JackarooMode
import com.example.engine.MagicToolType
import com.example.engine.MatchType
import com.example.engine.ProgressionCatalog
import com.example.engine.TableSurface
import com.example.engine.VipTier
import com.example.engine.VirtualGiftDef
import com.example.engine.VoiceEffect
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PlayerRepository(
    context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val db: FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Not authenticated")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun matchesCol(uid: String) = userDoc(uid).collection("matches")
    private fun voiceRoomsCol() = db.collection("voiceRooms")
    private fun voiceRoomDoc(roomId: String) = voiceRoomsCol().document(roomId)

    fun observeProfile(uid: String): Flow<UiState<PlayerProfile?>> =
        userDoc(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map<DocumentSnapshot, UiState<PlayerProfile?>> { snap ->
                val profile = if (snap.exists()) {
                    snap.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
                UiState.Success(profile)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (error is CancellationException && fsError == null) throw error
                val msg = handleFirestoreError(fsError ?: error, OperationType.GET, "users/$uid")
                emit(UiState.Error(msg))
            }

    fun observeRecentMatches(uid: String): Flow<UiState<List<MatchRecord>>> =
        matchesCol(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots(MetadataChanges.EXCLUDE)
            .map<_, UiState<List<MatchRecord>>> { qs ->
                val list = qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        MatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                UiState.Success(list)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (error is CancellationException && fsError == null) throw error
                val msg = handleFirestoreError(fsError ?: error, OperationType.LIST, "users/$uid/matches")
                emit(UiState.Error(msg))
            }

    fun observeVoiceRooms(): Flow<UiState<List<VoiceRoom>>> =
        voiceRoomsCol()
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(25)
            .snapshots(MetadataChanges.EXCLUDE)
            .map<_, UiState<List<VoiceRoom>>> { qs ->
                val list = qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        VoiceRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                UiState.Success(list)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (error is CancellationException && fsError == null) throw error
                val msg = handleFirestoreError(fsError ?: error, OperationType.LIST, "voiceRooms")
                emit(UiState.Error(msg))
            }

    fun observeRoomParticipants(roomId: String): Flow<List<VoiceParticipant>> =
        voiceRoomDoc(roomId)
            .collection("participants")
            .orderBy("seatIndex", Query.Direction.ASCENDING)
            .limit(12)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        VoiceParticipant::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { emit(emptyList()) }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> =
        voiceRoomDoc(roomId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(40)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        RoomMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { emit(emptyList()) }

    fun observeVoiceClips(roomId: String): Flow<List<VoiceClipPacket>> =
        voiceRoomDoc(roomId)
            .collection("voiceClips")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(6)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        VoiceClipPacket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { emit(emptyList()) }

    suspend fun ensureProfileExists(defaultName: String?): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            val docRef = userDoc(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = defaultName?.trim()?.ifBlank { null }?.take(32) ?: "Royal Player"
                val initial = PlayerProfile(
                    userId = uid,
                    displayName = safeName
                )
                docRef.set(initial.toCreateMap(uid)).await()
            } else {
                val loaded = existing.toObject(
                    PlayerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (loaded != null) {
                    val today = PlayerProfile.currentDayKey()
                    val month = PlayerProfile.currentMonthKey()
                    val updates = mutableMapOf<String, Any>()
                    // Backfill v2.0 fields gracefully if missing on legacy docs
                    if (!existing.contains("jackarooGames")) updates["jackarooGames"] = 0
                    if (!existing.contains("jackarooWins")) updates["jackarooWins"] = 0
                    if (!existing.contains("giftsSent")) updates["giftsSent"] = 0
                    if (!existing.contains("vipTier")) updates["vipTier"] = "none"
                    if (!existing.contains("vipDailyClaimDate")) updates["vipDailyClaimDate"] = ""
                    if (!existing.contains("voiceEffect")) updates["voiceEffect"] = "natural"
                    if (!existing.contains("claimedAchievements")) updates["claimedAchievements"] = emptyList<String>()

                    if (loaded.dailyTaskDate != today) {
                        updates["dailyTaskDate"] = today
                        updates["dailyTaskPlayed"] = 0
                        updates["dailyTaskWins"] = 0
                        updates["dailyTaskClassicQuick"] = 0
                        updates["dailyTaskKills"] = 0
                        updates["dailyTaskUndo"] = 0
                        updates["dailyTaskClaimedIds"] = emptyList<String>()
                        updates["dailyTaskAllClaimed"] = false
                    }
                    if (loaded.dailyXpDate != today) {
                        updates["dailyXpDate"] = today
                        updates["dailyXpEarned"] = 0
                    }
                    if (loaded.dailyRewardMonthKey != month) {
                        updates["dailyRewardMonthKey"] = month
                        updates["dailyRewardDay"] = 0
                    }
                    if (updates.isNotEmpty()) {
                        updates["updatedAt"] = FieldValue.serverTimestamp()
                        docRef.update(updates).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultVoiceRoomsSeeded(profile: PlayerProfile) {
        val uid = try {
            requireUserId()
        } catch (_: Exception) {
            return
        }
        val presets = listOf(
            "salon_lahore" to VoiceRoom(
                hostId = uid,
                hostName = profile.displayName,
                title = "Lahore Royal Majlis",
                topic = "Classic Ludo & Chai",
                region = "Pakistan",
                vipOnly = false,
                participantCount = 1
            ),
            "salon_karachi" to VoiceRoom(
                hostId = uid,
                hostName = profile.displayName,
                title = "Karachi Clifton Salon",
                topic = "2v2 Team & Jackaroo",
                region = "Pakistan",
                vipOnly = false,
                participantCount = 1
            ),
            "salon_islamabad" to VoiceRoom(
                hostId = uid,
                hostName = profile.displayName,
                title = "Margalla Grand Lounge",
                topic = "Complex Jackaroo Pros",
                region = "Global",
                vipOnly = false,
                participantCount = 1
            ),
            "salon_baron" to VoiceRoom(
                hostId = uid,
                hostName = profile.displayName,
                title = "VIP Baron Sovereign Suite",
                topic = "High-Stakes 50K Club",
                region = "VIP Club",
                vipOnly = true,
                participantCount = 1
            )
        )
        for ((roomId, preset) in presets) {
            try {
                val ref = voiceRoomDoc(roomId)
                val snap = ref.get().await()
                if (!snap.exists()) {
                    ref.set(preset.toCreateMap(uid)).await()
                }
            } catch (_: Exception) {
            }
        }
    }

    suspend fun createVoiceRoom(
        profile: PlayerProfile,
        title: String,
        topic: String,
        region: String,
        vipOnly: Boolean
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanTitle = title.trim().take(40)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a salon room title."))
        }
        return try {
            val ref = voiceRoomsCol().document()
            val room = VoiceRoom(
                hostId = uid,
                hostName = profile.displayName,
                title = cleanTitle,
                topic = topic.trim().ifBlank { "Ludo & Jackaroo" }.take(40),
                region = region.trim().ifBlank { "Pakistan" }.take(24),
                vipOnly = vipOnly,
                participantCount = 1
            )
            ref.set(room.toCreateMap(uid)).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "voiceRooms")
            Result.failure(e)
        }
    }

    suspend fun joinVoiceRoom(
        roomId: String,
        profile: PlayerProfile,
        muted: Boolean,
        effect: VoiceEffect
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            val existingParts = voiceRoomDoc(roomId).collection("participants").get().await()
            val occupiedSeats = existingParts.documents
                .filter { it.id != uid }
                .mapNotNull { it.getLong("seatIndex")?.toInt() }
                .toSet()
            val chosenSeat = (0..11).firstOrNull { it !in occupiedSeats } ?: 0

            val participant = VoiceParticipant(
                userId = uid,
                displayName = profile.displayName,
                avatarId = profile.avatarId,
                vipTier = profile.vipTier,
                muted = muted,
                voiceEffect = effect.key,
                seatIndex = chosenSeat
            )
            voiceRoomDoc(roomId)
                .collection("participants")
                .document(uid)
                .set(participant.toCreateMap(uid))
                .await()

            val newCount = (existingParts.size() + if (existingParts.documents.none { it.id == uid }) 1 else 0).coerceIn(1, 50)
            try {
                voiceRoomDoc(roomId).update(
                    mapOf(
                        "participantCount" to newCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (_: Exception) {
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "voiceRooms/$roomId/participants/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateParticipantVoiceState(
        roomId: String,
        muted: Boolean,
        effect: VoiceEffect
    ) {
        val uid = auth.currentUser?.uid ?: return
        try {
            voiceRoomDoc(roomId)
                .collection("participants")
                .document(uid)
                .update(
                    mapOf(
                        "muted" to muted,
                        "voiceEffect" to effect.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (_: Exception) {
        }
    }

    suspend fun switchSalonSeat(roomId: String, targetSeatIndex: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeSeat = targetSeatIndex.coerceIn(0, 11)
        return try {
            val parts = voiceRoomDoc(roomId).collection("participants").get().await()
            val taken = parts.documents.any {
                it.id != uid && it.getLong("seatIndex")?.toInt() == safeSeat
            }
            if (taken) {
                return Result.failure(IllegalStateException("Seat ${safeSeat + 1} is already occupied."))
            }
            voiceRoomDoc(roomId)
                .collection("participants")
                .document(uid)
                .update(
                    mapOf(
                        "seatIndex" to safeSeat,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "voiceRooms/$roomId/participants/$uid")
            Result.failure(e)
        }
    }

    suspend fun sendSeatReaction(roomId: String, reactionId: String, reactionSeq: Int) {
        val uid = auth.currentUser?.uid ?: return
        try {
            voiceRoomDoc(roomId)
                .collection("participants")
                .document(uid)
                .update(
                    mapOf(
                        "reactionId" to reactionId.take(32),
                        "reactionSeq" to reactionSeq.coerceAtLeast(0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (_: Exception) {
        }
    }

    suspend fun updateRoomAnnouncement(roomId: String, text: String): Result<Unit> {
        val clean = text.trim().take(240)
        return try {
            voiceRoomDoc(roomId).update(
                mapOf(
                    "announcement" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "voiceRooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun leaveVoiceRoom(roomId: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            voiceRoomDoc(roomId).collection("participants").document(uid).delete().await()
            val snap = voiceRoomDoc(roomId).collection("participants").get().await()
            voiceRoomDoc(roomId).update(
                mapOf(
                    "participantCount" to snap.size().coerceIn(0, 50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun sendRoomMessage(
        roomId: String,
        profile: PlayerProfile,
        kind: String,
        text: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val clean = text.trim().take(200)
        if (clean.isEmpty()) return Result.success(Unit)
        return try {
            val msg = RoomMessage(
                userId = uid,
                senderName = profile.displayName,
                vipTier = profile.vipTier,
                kind = kind,
                text = clean,
                giftId = "",
                giftCoins = 0
            )
            voiceRoomDoc(roomId).collection("messages").document().set(msg.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "voiceRooms/$roomId/messages")
            Result.failure(e)
        }
    }

    suspend fun sendVirtualGift(
        roomId: String,
        profile: PlayerProfile,
        gift: VirtualGiftDef,
        recipientName: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (gift.coinCost > 0 && profile.coins < gift.coinCost) {
            return Result.failure(IllegalStateException("Need ${gift.coinCost} Coins for ${gift.name}."))
        }
        if (gift.gemCost > 0 && profile.gems < gift.gemCost) {
            return Result.failure(IllegalStateException("Need ${gift.gemCost} Diamonds for ${gift.name}."))
        }
        return try {
            val batch = db.batch()
            val msgRef = voiceRoomDoc(roomId).collection("messages").document()
            val msg = RoomMessage(
                userId = uid,
                senderName = profile.displayName,
                vipTier = profile.vipTier,
                kind = "gift",
                text = "Sent ${gift.name} to $recipientName",
                giftId = gift.id,
                giftCoins = gift.coinCost
            )
            batch.set(msgRef, msg.toCreateMap(uid))
            batch.update(
                userDoc(uid),
                mapOf(
                    "coins" to (profile.coins - gift.coinCost).coerceAtLeast(0),
                    "gems" to (profile.gems - gift.gemCost).coerceAtLeast(0),
                    "giftsSent" to (profile.giftsSent + 1).coerceAtMost(1_000_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "voiceRooms/$roomId/messages")
            Result.failure(e)
        }
    }

    suspend fun sendVoiceClip(roomId: String, senderName: String, audioB64: String) {
        val uid = auth.currentUser?.uid ?: return
        if (audioB64.isBlank()) return
        try {
            val packet = VoiceClipPacket(
                userId = uid,
                senderName = senderName,
                audioB64 = audioB64,
                sampleRate = 8000
            )
            voiceRoomDoc(roomId).collection("voiceClips").document().set(packet.toCreateMap(uid)).await()
        } catch (_: Exception) {
        }
    }

    suspend fun updateProfileIdentity(displayName: String, avatarId: Int): Result<Unit> {
        val trimmed = displayName.trim().take(32)
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be blank."))
        }
        return updateFields(
            mapOf(
                "displayName" to trimmed,
                "avatarId" to avatarId.coerceIn(0, 7)
            )
        )
    }

    suspend fun updatePreferences(
        tableSurface: TableSurface? = null,
        soundEnabled: Boolean? = null,
        musicEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        botSpeedMs: Int? = null,
        smartBot: Boolean? = null,
        undoEnabled: Boolean? = null,
        voiceEffect: VoiceEffect? = null
    ): Result<Unit> {
        val updates = mutableMapOf<String, Any>()
        if (tableSurface != null) updates["tableSurface"] = tableSurface.key
        if (soundEnabled != null) updates["soundEnabled"] = soundEnabled
        if (musicEnabled != null) updates["musicEnabled"] = musicEnabled
        if (hapticsEnabled != null) updates["hapticsEnabled"] = hapticsEnabled
        if (botSpeedMs != null) updates["botSpeedMs"] = botSpeedMs.coerceIn(150, 2000)
        if (smartBot != null) updates["smartBot"] = smartBot
        if (undoEnabled != null) updates["undoEnabled"] = undoEnabled
        if (voiceEffect != null) updates["voiceEffect"] = voiceEffect.key
        if (updates.isEmpty()) return Result.success(Unit)
        return updateFields(updates)
    }

    suspend fun setVipTier(tier: VipTier): Result<Unit> {
        return updateFields(mapOf("vipTier" to tier.key))
    }

    suspend fun claimVipDailyBonus(profile: PlayerProfile): Result<String> {
        val tier = VipTier.fromKey(profile.vipTier)
        if (tier == VipTier.NONE) {
            return Result.failure(IllegalStateException("Activate VIP Knight or VIP Baron to claim daily VIP perks."))
        }
        val today = PlayerProfile.currentDayKey()
        if (profile.vipDailyClaimDate == today) {
            return Result.failure(IllegalStateException("Today's ${tier.title} bonus already claimed."))
        }
        return updateFields(
            mapOf(
                "coins" to (profile.coins + tier.dailyBonusCoins).coerceAtMost(100_000_000),
                "gems" to (profile.gems + tier.dailyBonusGems).coerceAtMost(1_000_000),
                "vipDailyClaimDate" to today
            )
        ).map { "${tier.title}: +${tier.dailyBonusCoins} Coins & +${tier.dailyBonusGems} Gems" }
    }

    suspend fun claimAchievement(profile: PlayerProfile, achId: String): Result<String> {
        val def = ProgressionCatalog.achievements.firstOrNull { it.id == achId }
            ?: return Result.failure(IllegalArgumentException("Achievement not found"))
        if (achId in profile.claimedAchievements) {
            return Result.failure(IllegalStateException("Achievement already claimed."))
        }
        val progress = when (achId) {
            "ach_first_win", "ach_ludo_10" -> profile.wins
            "ach_jack_1", "ach_jack_5" -> profile.jackarooWins
            "ach_gift_3" -> profile.giftsSent
            else -> 0
        }
        if (progress < def.target) {
            return Result.failure(IllegalStateException("Unlock progress: $progress / ${def.target}"))
        }
        val updated = (profile.claimedAchievements + achId).distinct().take(20)
        return updateFields(
            mapOf(
                "coins" to (profile.coins + def.rewardCoins).coerceAtMost(100_000_000),
                "gems" to (profile.gems + def.rewardGems).coerceAtMost(1_000_000),
                "claimedAchievements" to updated
            )
        ).map { "${def.title}: +${def.rewardCoins} Coins & +${def.rewardGems} Gems" }
    }

    suspend fun spendCoinsForMagicTool(profile: PlayerProfile, tool: MagicToolType): Result<Unit> {
        if (profile.coins < tool.costCoins) {
            return Result.failure(IllegalStateException("Requires ${tool.costCoins} Coins for ${tool.title}."))
        }
        return updateFields(
            mapOf("coins" to (profile.coins - tool.costCoins).coerceAtLeast(0))
        )
    }

    suspend fun spendEntryStake(profile: PlayerProfile, stakeCoins: Int): Result<Unit> {
        if (stakeCoins <= 0) return Result.success(Unit)
        if (profile.coins < stakeCoins) {
            return Result.failure(IllegalStateException("Requires $stakeCoins Coins to enter this table."))
        }
        return updateFields(
            mapOf("coins" to (profile.coins - stakeCoins).coerceAtLeast(0))
        )
    }

    suspend fun spendGemsForUndo(profile: PlayerProfile): Result<Unit> {
        if (profile.gems < 2) {
            return Result.failure(IllegalStateException("Requires 2 Diamonds to undo a dice cast."))
        }
        val today = PlayerProfile.currentDayKey()
        val prevUndo = if (profile.dailyTaskDate == today) profile.dailyTaskUndo else 0
        val updates = mutableMapOf<String, Any>(
            "gems" to (profile.gems - 2).coerceAtLeast(0),
            "dailyTaskUndo" to (prevUndo + 1).coerceAtMost(1000)
        )
        if (profile.dailyTaskDate != today) {
            updates["dailyTaskDate"] = today
            updates["dailyTaskPlayed"] = 0
            updates["dailyTaskWins"] = 0
            updates["dailyTaskClassicQuick"] = 0
            updates["dailyTaskKills"] = 0
            updates["dailyTaskClaimedIds"] = emptyList<String>()
            updates["dailyTaskAllClaimed"] = false
        }
        return updateFields(updates)
    }

    suspend fun exchangeCoinsForGems(profile: PlayerProfile): Result<Unit> {
        if (profile.coins < ProgressionCatalog.COINS_EXCHANGE_COST) {
            return Result.failure(IllegalStateException("Need 1,000 Coins to exchange for 10 Diamonds."))
        }
        return updateFields(
            mapOf(
                "coins" to (profile.coins - ProgressionCatalog.COINS_EXCHANGE_COST).coerceAtLeast(0),
                "gems" to (profile.gems + ProgressionCatalog.GEMS_EXCHANGE_GAIN).coerceAtMost(1_000_000)
            )
        )
    }

    suspend fun purchaseOrEquipCosmetic(
        profile: PlayerProfile,
        category: String,
        cosmeticId: String,
        priceGems: Int
    ): Result<String> {
        val owned = profile.ownedCosmetics.toMutableSet()
        var gemsLeft = profile.gems
        val actionLabel: String
        if (cosmeticId !in owned) {
            if (priceGems > gemsLeft) {
                return Result.failure(IllegalStateException("Insufficient Diamonds ($priceGems required)."))
            }
            gemsLeft -= priceGems
            owned.add(cosmeticId)
            actionLabel = "Unlocked & equipped"
        } else {
            actionLabel = "Equipped"
        }

        val eqField = when (category) {
            "dice" -> "equippedDice"
            "token" -> "equippedToken"
            "theme" -> "equippedTheme"
            else -> return Result.failure(IllegalArgumentException("Unknown category"))
        }

        val result = updateFields(
            mapOf(
                "gems" to gemsLeft.coerceAtLeast(0),
                "ownedCosmetics" to owned.toList().take(64),
                eqField to cosmeticId.take(40)
            )
        )
        return result.map { actionLabel }
    }

    suspend fun claimDailyReward(profile: PlayerProfile): Result<String> {
        val today = PlayerProfile.currentDayKey()
        if (profile.dailyRewardLastDate == today) {
            return Result.failure(IllegalStateException("Today's reward has already been claimed."))
        }
        val month = PlayerProfile.currentMonthKey()
        val currentDay = if (profile.dailyRewardMonthKey == month) profile.dailyRewardDay else 0
        val nextDayIndex = (currentDay % 7)
        val step = ProgressionCatalog.dailyRewards[nextDayIndex]

        val res = updateFields(
            mapOf(
                "coins" to (profile.coins + step.coins).coerceAtMost(100_000_000),
                "gems" to (profile.gems + step.gems).coerceAtMost(1_000_000),
                "dailyRewardDay" to (nextDayIndex + 1).coerceIn(1, 7),
                "dailyRewardLastDate" to today,
                "dailyRewardMonthKey" to month
            )
        )
        return res.map {
            buildString {
                append("Claimed ${step.label}: ")
                if (step.coins > 0) append("+${step.coins} Coins ")
                if (step.gems > 0) append("+${step.gems} Diamonds")
            }.trim()
        }
    }

    suspend fun claimDailyTask(profile: PlayerProfile, taskId: String): Result<Int> {
        val def = ProgressionCatalog.dailyTasks.firstOrNull { it.id == taskId }
            ?: return Result.failure(IllegalArgumentException("Task not found"))
        val today = PlayerProfile.currentDayKey()
        val claimed = if (profile.dailyTaskDate == today) profile.dailyTaskClaimedIds.toMutableSet() else mutableSetOf()
        if (taskId in claimed) {
            return Result.failure(IllegalStateException("Task reward already claimed."))
        }
        val progress = when (taskId) {
            "t_play" -> if (profile.dailyTaskDate == today) profile.dailyTaskPlayed else 0
            "t_cq" -> if (profile.dailyTaskDate == today) profile.dailyTaskClassicQuick else 0
            "t_kill" -> if (profile.dailyTaskDate == today) profile.dailyTaskKills else 0
            "t_undo" -> if (profile.dailyTaskDate == today) profile.dailyTaskUndo else 0
            "t_win" -> if (profile.dailyTaskDate == today) profile.dailyTaskWins else 0
            else -> 0
        }
        if (progress < def.target) {
            return Result.failure(IllegalStateException("Complete task goal first ($progress/${def.target})."))
        }
        claimed.add(taskId)
        val res = updateFields(
            mapOf(
                "coins" to (profile.coins + def.rewardCoins).coerceAtMost(100_000_000),
                "dailyTaskDate" to today,
                "dailyTaskClaimedIds" to claimed.toList().take(10)
            )
        )
        return res.map { def.rewardCoins }
    }

    suspend fun claimCompleteAllTasksBonus(profile: PlayerProfile): Result<Int> {
        val today = PlayerProfile.currentDayKey()
        if (profile.dailyTaskDate != today) {
            return Result.failure(IllegalStateException("Complete today's missions first."))
        }
        if (profile.dailyTaskAllClaimed) {
            return Result.failure(IllegalStateException("All-complete chest already claimed today."))
        }
        val requiredIds = ProgressionCatalog.dailyTasks.map { it.id }.toSet()
        if (!profile.dailyTaskClaimedIds.toSet().containsAll(requiredIds)) {
            return Result.failure(IllegalStateException("Claim every daily mission first."))
        }
        val bonus = ProgressionCatalog.COMPLETE_ALL_BONUS_COINS
        return updateFields(
            mapOf(
                "coins" to (profile.coins + bonus).coerceAtMost(100_000_000),
                "dailyTaskAllClaimed" to true
            )
        ).map { bonus }
    }

    suspend fun recordMatchResult(
        profile: PlayerProfile,
        variant: GameVariant,
        matchType: MatchType,
        humanWon: Boolean,
        winnerName: String,
        turns: Int,
        rolls: Int,
        humanCaptures: Int,
        durationSec: Int,
        entryStakeCoins: Int = 0
    ): Result<Pair<Int, Int>> {
        val potCoins = if (humanWon) {
            if (entryStakeCoins > 0) entryStakeCoins * 2 else when (matchType) {
                MatchType.BOT_1V1 -> 550
                MatchType.LOCAL_2P -> 350
                MatchType.LOCAL_4P -> 450
                MatchType.TEAM_2V2 -> 700
            }
        } else 120

        return persistMatch(
            profile = profile,
            modeKey = variant.key,
            matchTypeKey = matchType.key,
            humanWon = humanWon,
            winnerName = winnerName,
            turns = turns,
            rolls = rolls,
            humanCaptures = humanCaptures,
            durationSec = durationSec,
            coinsDelta = potCoins,
            countsTowardLudoClassicQuick = variant == GameVariant.CLASSIC || variant == GameVariant.QUICK,
            countsTowardLoss = !humanWon && (matchType == MatchType.BOT_1V1 || matchType == MatchType.TEAM_2V2),
            isJackaroo = false
        )
    }

    suspend fun recordJackarooResult(
        profile: PlayerProfile,
        mode: JackarooMode,
        humanWon: Boolean,
        winnerName: String,
        turns: Int,
        captures: Int,
        durationSec: Int,
        entryStakeCoins: Int = 0
    ): Result<Pair<Int, Int>> {
        val potCoins = if (humanWon) {
            if (entryStakeCoins > 0) entryStakeCoins * 2 else 750
        } else 140

        return persistMatch(
            profile = profile,
            modeKey = mode.key,
            matchTypeKey = "jackaroo_team",
            humanWon = humanWon,
            winnerName = winnerName,
            turns = turns,
            rolls = turns,
            humanCaptures = captures,
            durationSec = durationSec,
            coinsDelta = potCoins,
            countsTowardLudoClassicQuick = false,
            countsTowardLoss = !humanWon,
            isJackaroo = true
        )
    }

    private suspend fun persistMatch(
        profile: PlayerProfile,
        modeKey: String,
        matchTypeKey: String,
        humanWon: Boolean,
        winnerName: String,
        turns: Int,
        rolls: Int,
        humanCaptures: Int,
        durationSec: Int,
        coinsDelta: Int,
        countsTowardLudoClassicQuick: Boolean,
        countsTowardLoss: Boolean,
        isJackaroo: Boolean
    ): Result<Pair<Int, Int>> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val rawXp = (if (humanWon) 70 else 28) + (humanCaptures * 12)
        val today = PlayerProfile.currentDayKey()
        val dailyCap = 600 + ProgressionCatalog.royalTier(profile.wins) * 400
        val currentDailyXp = if (profile.dailyXpDate == today) profile.dailyXpEarned else 0
        val xpGranted = rawXp.coerceAtMost((dailyCap - currentDailyXp).coerceAtLeast(0))

        var newLevel = profile.level.coerceIn(1, 100)
        var newXp = profile.xp + xpGranted
        var levelBonusCoins = 0
        var levelBonusGems = 0
        while (newLevel < 100 && newXp >= ProgressionCatalog.xpNeededForLevel(newLevel)) {
            newXp -= ProgressionCatalog.xpNeededForLevel(newLevel)
            newLevel++
            ProgressionCatalog.levelRewards[newLevel]?.let { (c, g) ->
                levelBonusCoins += c
                levelBonusGems += g
            }
        }
        if (newLevel >= 100) newXp = 0

        val sameTaskDay = profile.dailyTaskDate == today
        val newPlayed = (if (sameTaskDay) profile.dailyTaskPlayed else 0) + 1
        val newWinsTask = (if (sameTaskDay) profile.dailyTaskWins else 0) + (if (humanWon) 1 else 0)
        val newCqTask = (if (sameTaskDay) profile.dailyTaskClassicQuick else 0) +
            if (countsTowardLudoClassicQuick) 1 else 0
        val newKillsTask = (if (sameTaskDay) profile.dailyTaskKills else 0) + humanCaptures

        val matchRecord = MatchRecord(
            userId = uid,
            mode = modeKey,
            matchType = matchTypeKey,
            won = humanWon,
            winnerName = winnerName.take(40),
            turns = turns,
            rolls = rolls,
            captures = humanCaptures,
            durationSec = durationSec,
            coinsDelta = (coinsDelta + levelBonusCoins).coerceIn(-1_000_000, 1_000_000),
            xpDelta = xpGranted
        )

        return try {
            val batch = db.batch()
            val matchRef = matchesCol(uid).document()
            batch.set(matchRef, matchRecord.toCreateMap(uid))

            val profileUpdates = mapOf(
                "coins" to (profile.coins + coinsDelta + levelBonusCoins).coerceIn(0, 100_000_000),
                "gems" to (profile.gems + levelBonusGems).coerceIn(0, 1_000_000),
                "level" to newLevel,
                "xp" to newXp,
                "games" to (profile.games + 1).coerceAtMost(1_000_000),
                "wins" to (profile.wins + if (!isJackaroo && humanWon) 1 else 0).coerceAtMost(1_000_000),
                "losses" to (profile.losses + if (!isJackaroo && countsTowardLoss) 1 else 0).coerceAtMost(1_000_000),
                "jackarooGames" to (profile.jackarooGames + if (isJackaroo) 1 else 0).coerceAtMost(1_000_000),
                "jackarooWins" to (profile.jackarooWins + if (isJackaroo && humanWon) 1 else 0).coerceAtMost(1_000_000),
                "dailyXpDate" to today,
                "dailyXpEarned" to (currentDailyXp + xpGranted).coerceAtMost(2000),
                "dailyTaskDate" to today,
                "dailyTaskPlayed" to newPlayed.coerceAtMost(1000),
                "dailyTaskWins" to newWinsTask.coerceAtMost(1000),
                "dailyTaskClassicQuick" to newCqTask.coerceAtMost(1000),
                "dailyTaskKills" to newKillsTask.coerceAtMost(10_000),
                "dailyTaskUndo" to if (sameTaskDay) profile.dailyTaskUndo else 0,
                "dailyTaskClaimedIds" to if (sameTaskDay) profile.dailyTaskClaimedIds.take(10) else emptyList<String>(),
                "dailyTaskAllClaimed" to if (sameTaskDay) profile.dailyTaskAllClaimed else false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.update(userDoc(uid), profileUpdates)
            batch.commit().await()
            Result.success((coinsDelta + levelBonusCoins) to xpGranted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/matches")
            Result.failure(e)
        }
    }

    private suspend fun updateFields(fields: Map<String, Any>): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userDoc(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }
}
