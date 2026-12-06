package com.example.engine

enum class ReactionAnimStyle {
    PULSE_HEART,
    WOBBLE_HAPPY,
    SHAKE_SHOCK,
    TEARS_FLOW,
    FLOAT_Z,
    CLAP_BOUNCE,
    SPIN_DIZZY,
    SPARKLE_POP,
    WINK_GLINT,
    PUNCH_THRUST,
    DISCO_SPIN
}

data class ReactionEmojiDef(
    val id: String,
    val label: String,
    val animStyle: ReactionAnimStyle,
    val chatPhrase: String
)

object ReactionCatalog {
    val all: List<ReactionEmojiDef> = listOf(
        ReactionEmojiDef("blowkiss", "Blowkiss", ReactionAnimStyle.PULSE_HEART, "Sending a blowkiss"),
        ReactionEmojiDef("kiss", "Kiss", ReactionAnimStyle.PULSE_HEART, "Sweet kiss"),
        ReactionEmojiDef("shocked", "Shocked", ReactionAnimStyle.SHAKE_SHOCK, "Completely shocked!"),
        ReactionEmojiDef("cry", "Cry", ReactionAnimStyle.TEARS_FLOW, "Crying over that move"),

        ReactionEmojiDef("like", "Like", ReactionAnimStyle.PULSE_HEART, "Loved that!"),
        ReactionEmojiDef("grin", "Grin", ReactionAnimStyle.WOBBLE_HAPPY, "Big smile"),
        ReactionEmojiDef("lol", "Lol", ReactionAnimStyle.TEARS_FLOW, "Laughing out loud!"),
        ReactionEmojiDef("sleep", "Sleep", ReactionAnimStyle.FLOAT_Z, "Getting sleepy…"),

        ReactionEmojiDef("clap", "Clap", ReactionAnimStyle.CLAP_BOUNCE, "Bravo! Applause"),
        ReactionEmojiDef("gift_me", "Gift Me", ReactionAnimStyle.SPARKLE_POP, "Drop a royal gift!"),
        ReactionEmojiDef("thinking", "Thinking", ReactionAnimStyle.WOBBLE_HAPPY, "Calculating next move…"),
        ReactionEmojiDef("dizzy", "Dizzy", ReactionAnimStyle.SPIN_DIZZY, "Feeling dizzy!"),

        ReactionEmojiDef("chuckle", "Chuckle", ReactionAnimStyle.WOBBLE_HAPPY, "Hehe, nice one"),
        ReactionEmojiDef("wink", "Wink", ReactionAnimStyle.WINK_GLINT, "Got a plan ;)"),
        ReactionEmojiDef("celebrate", "Celebrate", ReactionAnimStyle.SPARKLE_POP, "Time to celebrate!"),
        ReactionEmojiDef("hug", "Hug", ReactionAnimStyle.CLAP_BOUNCE, "Warm hugs!"),

        ReactionEmojiDef("nervous", "Nervous", ReactionAnimStyle.SHAKE_SHOCK, "Getting nervous…"),
        ReactionEmojiDef("snore", "Snore", ReactionAnimStyle.FLOAT_Z, "Fast asleep…"),
        ReactionEmojiDef("electric_shock", "Volt", ReactionAnimStyle.SHAKE_SHOCK, "Electrified!"),
        ReactionEmojiDef("disco", "Disco", ReactionAnimStyle.DISCO_SPIN, "Party vibes!"),

        ReactionEmojiDef("punch", "Punch", ReactionAnimStyle.PUNCH_THRUST, "Playful knockout!"),
        ReactionEmojiDef("whistle", "Whistle", ReactionAnimStyle.WOBBLE_HAPPY, "Smooth move!"),
        ReactionEmojiDef("good_job", "Good Job", ReactionAnimStyle.CLAP_BOUNCE, "Well played!"),
        ReactionEmojiDef("smirk", "Smirk", ReactionAnimStyle.WINK_GLINT, "Easy win ahead"),

        ReactionEmojiDef("panic", "Panic", ReactionAnimStyle.SHAKE_SHOCK, "Total panic!"),
        ReactionEmojiDef("tongue_out", "Cheeky", ReactionAnimStyle.WINK_GLINT, "Too fast for you!"),
        ReactionEmojiDef("wow", "Wow", ReactionAnimStyle.SPARKLE_POP, "Unbelievable roll!"),
        ReactionEmojiDef("salute", "Salute", ReactionAnimStyle.CLAP_BOUNCE, "Respect & salute!"),

        ReactionEmojiDef("aha", "Aha!", ReactionAnimStyle.SPARKLE_POP, "Aha! I see it!"),
        ReactionEmojiDef("excellent", "Excellent", ReactionAnimStyle.CLAP_BOUNCE, "100/100 Masterpiece!"),
        ReactionEmojiDef("pleading", "Pleading", ReactionAnimStyle.TEARS_FLOW, "Please spare my pawn!"),
        ReactionEmojiDef("angry", "Furious", ReactionAnimStyle.SHAKE_SHOCK, "Watch out next turn!")
    )

    val quickInMatchIds: List<String> = listOf(
        "lol",
        "wink",
        "shocked",
        "clap",
        "celebrate",
        "good_job",
        "thinking",
        "blowkiss"
    )

    fun byId(id: String): ReactionEmojiDef? = all.firstOrNull { it.id == id }
}
