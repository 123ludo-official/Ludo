package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmethystSeat
import com.example.ui.theme.AmethystSeatDeep
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CarraraBase
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSeat
import com.example.ui.theme.CrimsonSeatDeep
import com.example.ui.theme.EmeraldFeltBase
import com.example.ui.theme.EmeraldSeat
import com.example.ui.theme.EmeraldSeatDeep
import com.example.ui.theme.SaffronSeat
import com.example.ui.theme.SaffronSeatDeep
import com.example.ui.theme.WalnutBase
import com.example.ui.theme.WarmIvory

enum class GameVariant(val key: String, val label: String, val hasArrow: Boolean = false) {
    CLASSIC("classic", "Classic"),
    ARROW("arrow", "Arrow", hasArrow = true),
    QUICK("quick", "Quick"),
    MASTER("master", "Master");

    companion object {
        fun fromKey(key: String): GameVariant =
            entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

enum class MatchType(val key: String, val label: String) {
    BOT_1V1("bot", "1v1 vs Master Bot"),
    LOCAL_2P("local2", "Pass & Play (2P)"),
    LOCAL_4P("local4", "Pass & Play (4P)"),
    TEAM_2V2("team2v2", "Team Mode (2v2)");

    companion object {
        fun fromKey(key: String): MatchType =
            entries.firstOrNull { it.key == key } ?: BOT_1V1
    }
}

enum class EntryStake(
    val coins: Int,
    val label: String,
    val requiresBaron: Boolean = false
) {
    PRACTICE(0, "Club Free", false),
    LAHORE(500, "Lahore 500", false),
    KARACHI(2500, "Karachi 2.5K", false),
    ISLAMABAD(10000, "Islamabad 10K", false),
    VIP_BARON(50000, "Baron Suite 50K", true)
}

enum class MagicToolType(val title: String, val costCoins: Int) {
    LUCKY_SIX("Lucky Six", 250),
    SANCTUARY_SHIELD("Sanctuary Shield", 150)
}

enum class VipTier(
    val key: String,
    val title: String,
    val monthlyPricePkr: String,
    val dailyBonusCoins: Int,
    val dailyBonusGems: Int
) {
    NONE("none", "Club Member", "Free", 0, 0),
    KNIGHT("knight", "VIP Knight", "PKR 1,699 / Month", 1500, 5),
    BARON("baron", "VIP Baron", "PKR 5,599 / Month", 4500, 15);

    companion object {
        fun fromKey(key: String): VipTier =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class VoiceEffect(val key: String, val label: String, val pitchRatio: Float, val echoWet: Float) {
    NATURAL("natural", "Natural", 1.0f, 0.0f),
    STUDIO_WARM("studio_warm", "Studio Warm", 0.94f, 0.16f),
    DEEP_BASS("deep_bass", "Deep Bass", 0.78f, 0.08f),
    BRIGHT_HIGH("bright_high", "Crisp High", 1.24f, 0.05f),
    HALL_ECHO("hall_echo", "Royal Hall", 1.0f, 0.36f);

    companion object {
        fun fromKey(key: String): VoiceEffect =
            entries.firstOrNull { it.key == key } ?: NATURAL
    }
}

data class VirtualGiftDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val coinCost: Int,
    val gemCost: Int
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardGems: Int
)

enum class TableSurface(val key: String, val label: String, val baseColor: Color) {
    WALNUT("walnut", "Walnut Burl", WalnutBase),
    EMERALD_FELT("emerald_felt", "Emerald Felt", EmeraldFeltBase),
    IVORY_MARBLE("ivory_marble", "Carrara Marble", CarraraBase);

    fun next(): TableSurface {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromKey(key: String): TableSurface =
            entries.firstOrNull { it.key == key } ?: WALNUT
    }
}

data class SeatPalette(
    val seatIndex: Int,
    val name: String,
    val primary: Color,
    val deep: Color,
    val highlight: Color
)

object SeatPalettes {
    val default = listOf(
        SeatPalette(0, "Emerald", EmeraldSeat, EmeraldSeatDeep, Color(0xFF53E69A)),
        SeatPalette(1, "Saffron", SaffronSeat, SaffronSeatDeep, Color(0xFFFFDE6B)),
        SeatPalette(2, "Amethyst", AmethystSeat, AmethystSeatDeep, Color(0xFFC38CFF)),
        SeatPalette(3, "Crimson", CrimsonSeat, CrimsonSeatDeep, Color(0xFFFF7A7A))
    )
}

enum class CosmeticCategory(val label: String) {
    DICE("Dice"),
    TOKEN("Pawns"),
    THEME("Boards")
}

data class DiceSkin(
    val id: String,
    val name: String,
    val priceGems: Int,
    val faceLight: Color,
    val faceDark: Color,
    val bevelColor: Color,
    val pipColor: Color,
    val centerPipColor: Color,
    val materialTag: String
)

data class TokenSkin(
    val id: String,
    val name: String,
    val priceGems: Int,
    val finishTag: String,
    val rimColor: Color,
    val metallicFactor: Float,
    val crownEmblem: Boolean
)

data class BoardTheme(
    val id: String,
    val name: String,
    val priceGems: Int,
    val frameLight: Color,
    val frameDark: Color,
    val trimBrass: Color,
    val ivoryTileTop: Color,
    val ivoryTileBottom: Color,
    val seatColors: List<Color>
)

object CosmeticCatalog {
    val diceSkins = listOf(
        DiceSkin("d0", "Royal Ivory", 0, Color(0xFFFFFDF7), Color(0xFFE0D1AE), BurnishedGold, Color(0xFF231409), CrimsonSeat, "Natural Bone"),
        DiceSkin("d1", "Brushed Brass", 120, Color(0xFFFCE28B), Color(0xFFAA7C1E), ChampagneGold, Color(0xFF1F1205), CrimsonSeat, "CNC Gold"),
        DiceSkin("d2", "Obsidian Slate", 150, Color(0xFF332D2B), Color(0xFF120F0E), BurnishedGold, ChampagneGold, Color(0xFFFF6B6B), "Volcanic Stone"),
        DiceSkin("d3", "Emerald Jade", 180, Color(0xFF2CB578), Color(0xFF0A4D30), ChampagneGold, WarmIvory, ChampagneGold, "Polished Jade"),
        DiceSkin("d4", "Sapphire Glass", 240, Color(0xFF42A5F5), Color(0xFF124685), WarmIvory, WarmIvory, ChampagneGold, "Cut Crystal"),
        DiceSkin("d5", "Crimson Lacquer", 260, Color(0xFFD63B3B), Color(0xFF6B0F0F), ChampagneGold, ChampagneGold, WarmIvory, "Piano Urushi")
    )

    val tokenSkins = listOf(
        TokenSkin("t0", "Turned Brass & Enamel", 0, "Hand-Lathed", ChampagneGold, 0.35f, false),
        TokenSkin("t1", "Sovereign Crown", 140, "24K Filigree", ChampagneGold, 0.65f, true),
        TokenSkin("t2", "Sterling Mirror", 180, "Hallmark Silver", Color(0xFFE8ECF2), 0.72f, false),
        TokenSkin("t3", "Imperial Onyx", 220, "Gold Inlay", BurnishedGold, 0.55f, true),
        TokenSkin("t4", "Cloisonné Royal", 280, "Artisan Enamel", ChampagneGold, 0.75f, true)
    )

    val boardThemes = listOf(
        BoardTheme(
            id = "b0",
            name = "Heritage Walnut",
            priceGems = 0,
            frameLight = Color(0xFF6B421F),
            frameDark = Color(0xFF261408),
            trimBrass = BurnishedGold,
            ivoryTileTop = Color(0xFFFBF5E7),
            ivoryTileBottom = Color(0xFFE6D9BC),
            seatColors = listOf(EmeraldSeat, SaffronSeat, AmethystSeat, CrimsonSeat)
        ),
        BoardTheme(
            id = "b1",
            name = "Monte Carlo Salon",
            priceGems = 160,
            frameLight = Color(0xFF1C4F38),
            frameDark = Color(0xFF0A2418),
            trimBrass = ChampagneGold,
            ivoryTileTop = Color(0xFFFDFBF4),
            ivoryTileBottom = Color(0xFFE3E0D3),
            seatColors = listOf(Color(0xFF18A05E), Color(0xFFE6A712), Color(0xFF8333D6), Color(0xFFD13232))
        ),
        BoardTheme(
            id = "b2",
            name = "Maharaja Rosewood",
            priceGems = 220,
            frameLight = Color(0xFF5E1D1D),
            frameDark = Color(0xFF260808),
            trimBrass = ChampagneGold,
            ivoryTileTop = Color(0xFFFFF6E5),
            ivoryTileBottom = Color(0xFFE8D1AC),
            seatColors = listOf(Color(0xFF0E7D48), Color(0xFFDB9B0A), Color(0xFF6B22B8), Color(0xFFC22323))
        ),
        BoardTheme(
            id = "b3",
            name = "Midnight Obsidian",
            priceGems = 300,
            frameLight = Color(0xFF2E2A27),
            frameDark = Color(0xFF100D0B),
            trimBrass = BurnishedGold,
            ivoryTileTop = Color(0xFFF3EEE3),
            ivoryTileBottom = Color(0xFFD5CCB8),
            seatColors = listOf(Color(0xFF1AA363), Color(0xFFE5A817), Color(0xFF8C3BE0), Color(0xFFDC3535))
        )
    )

    fun diceById(id: String): DiceSkin = diceSkins.firstOrNull { it.id == id } ?: diceSkins.first()
    fun tokenById(id: String): TokenSkin = tokenSkins.firstOrNull { it.id == id } ?: tokenSkins.first()
    fun themeById(id: String): BoardTheme = boardThemes.firstOrNull { it.id == id } ?: boardThemes.first()
}

data class DailyRewardStep(
    val day: Int,
    val label: String,
    val coins: Int,
    val gems: Int
)

object ProgressionCatalog {
    val dailyRewards = listOf(
        DailyRewardStep(1, "Day 1", coins = 500, gems = 0),
        DailyRewardStep(2, "Day 2", coins = 800, gems = 0),
        DailyRewardStep(3, "Day 3", coins = 0, gems = 5),
        DailyRewardStep(4, "Day 4", coins = 1000, gems = 0),
        DailyRewardStep(5, "Day 5", coins = 1500, gems = 0),
        DailyRewardStep(6, "Day 6", coins = 2000, gems = 0),
        DailyRewardStep(7, "Arrival Chest", coins = 5000, gems = 15)
    )

    data class DailyTaskDef(
        val id: String,
        val title: String,
        val target: Int,
        val rewardCoins: Int
    )

    val dailyTasks = listOf(
        DailyTaskDef("t_play", "Complete 2 Tabletop Matches", 2, 120),
        DailyTaskDef("t_cq", "Play Classic or Quick Mode", 2, 150),
        DailyTaskDef("t_kill", "Capture 4 Opponent Pawns", 4, 220),
        DailyTaskDef("t_undo", "Use Tactical Undo Once", 1, 100),
        DailyTaskDef("t_win", "Win 2 Matches", 2, 320)
    )

    val virtualGifts = listOf(
        VirtualGiftDef("gift_chai", "Royal Masala Chai", "Warm table hospitality", 100, 0),
        VirtualGiftDef("gift_rose", "Golden Rose", "Respect & elegance", 300, 0),
        VirtualGiftDef("gift_falcon", "Shahbaz Falcon", "Champion honor", 1000, 0),
        VirtualGiftDef("gift_crown", "Sovereign Crown", "Grand prestige tribute", 0, 25)
    )

    val achievements = listOf(
        AchievementDef("ach_first_win", "Opening Victory", "Win your first Ludo match", 1, 400, 5),
        AchievementDef("ach_ludo_10", "Club Veteran", "Win 10 Ludo matches", 10, 2000, 15),
        AchievementDef("ach_jack_1", "Jackaroo Debut", "Win your first Jackaroo match", 1, 600, 8),
        AchievementDef("ach_jack_5", "Jackaroo Tactician", "Win 5 Jackaroo matches", 5, 2500, 25),
        AchievementDef("ach_gift_3", "Salon Patron", "Send 3 virtual gifts in Voice Rooms", 3, 800, 10)
    )

    const val COMPLETE_ALL_BONUS_COINS = 400
    const val COINS_EXCHANGE_COST = 1000
    const val GEMS_EXCHANGE_GAIN = 10

    val levelRewards: Map<Int, Pair<Int, Int>> = buildMap {
        put(2, 500 to 0)
        put(4, 700 to 2)
        put(6, 1000 to 4)
        put(8, 1500 to 6)
        put(10, 2500 to 10)
        put(15, 5000 to 15)
        put(20, 8000 to 20)
        put(25, 12000 to 25)
        put(30, 18000 to 35)
        put(40, 25000 to 50)
        put(50, 40000 to 75)
        put(75, 75000 to 120)
        put(100, 150000 to 250)
    }

    fun xpNeededForLevel(level: Int): Int = (118 * level * level).coerceAtLeast(118)

    fun royalTier(wins: Int): Int = (wins / 10).coerceIn(0, 5)

    fun royalTierTitle(tier: Int): String = when (tier) {
        0 -> "Club Novice"
        1 -> "Bronze Knight"
        2 -> "Silver Baron"
        3 -> "Emerald Duke"
        4 -> "Sapphire Prince"
        else -> "Grand Sovereign"
    }

    val botPersonas = listOf(
        "Vikram Rathore" to "Calculated Strategist",
        "Elena Vance" to "Monte Carlo Tactician",
        "Tariq Al-Mansoor" to "Endgame Specialist",
        "Sophia Sterling" to "Precision Contender"
    )
}
