package com.busted_moments.client

import java.util.regex.Pattern

object Patterns {
    val PRODUCTION: Pattern =
        Pattern.compile("(?:[ⒷⒸⓀⒿ] )?\\+(?<amount>[0-9]*) (?<resource>Emeralds|Ore|Wood|Fish|Crops) per Hour");
    val UPGRADE: Pattern = Pattern.compile("- (?<upgrade>.+) \\[Lv. (?<level>.+)]")
    val STORAGE: Pattern = Pattern.compile("((?<type>[ⒷⒸⓀⒿ]) )?(?<stored>[0-9]+)/(?<capacity>[0-9]+) stored")
    val TREASURY: Pattern = Pattern.compile(". Treasury Bonus: (?<treasury>.+)%")
    val GUILD_MANAGE_MENU_TITLE: Pattern = Pattern.compile("^(?<guild>.+): Manage$")
    val TERRITORY_MENU_TITLE: Pattern = Pattern.compile("^(?<guild>.+): Territories$")
    val SELECT_TERRITORIES_MENU_TITLE: Pattern = Pattern.compile("Select Territories")

    val ATTACK_SCREEN_TITLE: Pattern = Pattern.compile("Attacking: (?<territory>.+)")
    val TIMER_START: Pattern = Pattern.compile("^§cThe war for (?<territory>.+) will start in (?<timer>.+).$")
    val TERRITORY_DEFENSE: Pattern = Pattern.compile("^§3.+§b (?<territory>.+) defense is (?<defense>.+)")
}