package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan

enum class AssetCategory(val label: String, val shortTag: String) {
    DRESS_UP_BUNDLES("Dress-Up Bundles", "BUNDLES"),
    EVO_GUNS("Evo Guns", "EVO GUNS"),
    EMOTES("Emotes", "EMOTES")
}

enum class EvoSubCategory(val label: String) {
    ALL("All (26)"),
    AR("AR"),
    SMG("SMG"),
    SHOTGUN("Shotgun"),
    SNIPER_OTHERS("Sniper & Others"),
    UPCOMING("Upcoming")
}

enum class RarityTier(
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    EPIC("EPIC", NeonCyan, Color(0xFF0077FF)),
    LEGENDARY("LEGENDARY", LegendaryGold, Color(0xFFFF6B00)),
    MYTHIC("MYTHIC", ElectricPurple, CyberCrimson),
    MYTHIC_PLUS("MYTHIC+", Color(0xFFBC13FE), Color(0xFF00F3FF)),
    ULTRA_MYTHIC("ULTRA MYTHIC", Color(0xFFFF8C00), Color(0xFFFF0055))
}

enum class AssetArtworkType {
    // Dress-Up Bundles
    SAKURA_S1,
    HIPHOP_S2,
    SAMURAI_S3,
    REVELRY_S10,
    GOLDEN_SHADE_S7,
    SCORPIO_EVO_BUNDLE,

    // 26 Evo Guns
    AK47_BLUE_FLAME_DRACO,
    SCAR_MEGALODON_ALPHA,
    XM8_DESTINY_GUARDIAN,
    FAMAS_DEMONIC_GRIN,
    M4A1_INFERNAL_DRACO,
    AN94_EVIL_HOWLER,
    GROZA_BANG_POPBLASTER,
    PARAFAL_LORE_CYCLONE,
    AUG_MARS_LANDCRUSHER,
    MP40_PREDATORY_COBRA,
    UMP_BOOYAH_DAY_2021,
    MP5_PLATINUM_DIVINITY,
    MP40_CHROMASONIC,
    THOMPSON_CINDERED_COLOSSUS,
    P90_GILDED_CORROSION,
    UMP_BOOYAH_CLASSIC,
    M1014_GREEN_FLAME_DRACO,
    M1887_STERLING_CONQUEROR,
    M1014_SCORPIO_SHATTER,
    M1887_CRIMSON_HEIR,
    WOODPECKER_MAJESTIC_PROWLER,
    AWM_WAVEBREAKER_KAZE,
    M60_DREAMBREAKER,
    G18_CONQUEROR,
    DEAGLE_SOLAR_ECLIPSE,
    AC80_CYBERNETIC_VIPER,

    // Emotes
    THRONE_EMOTE,
    PIRATE_FLAG_EMOTE,
    ROSE_EMOTE,
    DRACO_SUMMON_EMOTE,
    COBRA_RAGE_EMOTE,
    MEGALODON_BITE_EMOTE
}

data class VaultAsset(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: AssetCategory,
    val rarity: RarityTier,
    val pointCost: Int,
    val artwork: AssetArtworkType,
    val evoSubCategory: EvoSubCategory? = null,
    val maxLevel: Int? = null,
    val primaryThemeColor: Color = rarity.primaryColor,
    val secondaryThemeColor: Color = rarity.secondaryColor,
    val categoryId: String = category.name,
    val imageBase64: String? = null
)

data class LiveClaimEntry(
    val id: Long,
    val playerHandle: String,
    val itemName: String,
    val rarity: RarityTier,
    val serverRegion: String,
    val secondsAgo: Int
)

enum class LogSeverity {
    INFO,
    SUCCESS,
    WARNING,
    PROCESS
}

data class TerminalLogLine(
    val tag: String,
    val message: String,
    val severity: LogSeverity
)

sealed class AdRewardPurpose {
    data object BonusVaultPoints : AdRewardPurpose()
    data class FreeUnlockItem(val asset: VaultAsset) : AdRewardPurpose()
}

object VaultCatalog {
    val allAssets: List<VaultAsset> = listOf(
        // Dress-Up Bundles (S1 - S10 Elite Pass & Evo)
        VaultAsset(
            id = "bundle_sakura_s1",
            name = "Sakura Blossom",
            subtitle = "Season 1 Elite Pass",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.MYTHIC,
            pointCost = 650,
            artwork = AssetArtworkType.SAKURA_S1,
            primaryThemeColor = Color(0xFFFF66B2),
            secondaryThemeColor = NeonCyan
        ),
        VaultAsset(
            id = "bundle_hiphop_s2",
            name = "Hip Hop Legend",
            subtitle = "Season 2 Elite Pass",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.MYTHIC,
            pointCost = 800,
            artwork = AssetArtworkType.HIPHOP_S2,
            primaryThemeColor = ElectricPurple,
            secondaryThemeColor = LegendaryGold
        ),
        VaultAsset(
            id = "bundle_samurai_s3",
            name = "Crimson Samurai",
            subtitle = "Season 3 Doomsday",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.LEGENDARY,
            pointCost = 550,
            artwork = AssetArtworkType.SAMURAI_S3,
            primaryThemeColor = CyberCrimson,
            secondaryThemeColor = LegendaryGold
        ),
        VaultAsset(
            id = "bundle_golden_s7",
            name = "Golden Shade",
            subtitle = "Season 7 Steampunk",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.LEGENDARY,
            pointCost = 500,
            artwork = AssetArtworkType.GOLDEN_SHADE_S7,
            primaryThemeColor = LegendaryGold,
            secondaryThemeColor = NeonCyan
        ),
        VaultAsset(
            id = "bundle_anubis_s10",
            name = "Anubis Legend II",
            subtitle = "Season 10 Elite Pass",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.LEGENDARY,
            pointCost = 600,
            artwork = AssetArtworkType.REVELRY_S10,
            primaryThemeColor = NeonCyan,
            secondaryThemeColor = LegendaryGold
        ),
        VaultAsset(
            id = "bundle_scorpio_evo",
            name = "Scorpio Shatter",
            subtitle = "Evo Adaptive Bundle",
            category = AssetCategory.DRESS_UP_BUNDLES,
            rarity = RarityTier.MYTHIC_PLUS,
            pointCost = 900,
            artwork = AssetArtworkType.SCORPIO_EVO_BUNDLE,
            primaryThemeColor = Color(0xFFDC143C),
            secondaryThemeColor = LegendaryGold
        ),

        // ============================================================
        // COMPLETE DATABASE OF 26 EVO GUNS (RELEASED & UPCOMING)
        // ============================================================

        // 1. Assault Rifles (AR) - 9 guns
        VaultAsset(
            id = "evo_ak47_blue_flame_draco",
            name = "AK47 – Blue Flame Draco",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 800,
            artwork = AssetArtworkType.AK47_BLUE_FLAME_DRACO,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF00F3FF),
            secondaryThemeColor = Color(0xFF0066FF)
        ),
        VaultAsset(
            id = "evo_scar_megalodon_alpha",
            name = "SCAR – Megalodon Alpha",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 750,
            artwork = AssetArtworkType.SCAR_MEGALODON_ALPHA,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF003C),
            secondaryThemeColor = Color(0xFF4A4A68)
        ),
        VaultAsset(
            id = "evo_xm8_destiny_guardian",
            name = "XM8 – Destiny Guardian",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.XM8_DESTINY_GUARDIAN,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFFD700),
            secondaryThemeColor = Color(0xFF9D00FF)
        ),
        VaultAsset(
            id = "evo_famas_demonic_grin",
            name = "FAMAS – Demonic Grin",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.FAMAS_DEMONIC_GRIN,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFD500F9),
            secondaryThemeColor = Color(0xFF6B18B3)
        ),
        VaultAsset(
            id = "evo_m4a1_infernal_draco",
            name = "M4A1 – Infernal Draco",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 750,
            artwork = AssetArtworkType.M4A1_INFERNAL_DRACO,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF5500),
            secondaryThemeColor = Color(0xFFFF0000)
        ),
        VaultAsset(
            id = "evo_an94_evil_howler",
            name = "AN94 – Evil Howler",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.AN94_EVIL_HOWLER,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF39FF14),
            secondaryThemeColor = Color(0xFF344038)
        ),
        VaultAsset(
            id = "evo_groza_bang_popblaster",
            name = "Groza – Bang! Popblaster",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 750,
            artwork = AssetArtworkType.GROZA_BANG_POPBLASTER,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF1493),
            secondaryThemeColor = Color(0xFF00FFFF)
        ),
        VaultAsset(
            id = "evo_parafal_lore_cyclone",
            name = "PARAFAL – Lore Cyclone",
            subtitle = "AR • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.PARAFAL_LORE_CYCLONE,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF00FF87),
            secondaryThemeColor = Color(0xFF008080)
        ),
        VaultAsset(
            id = "evo_aug_mars_landcrusher",
            name = "AUG – Mars Landcrusher",
            subtitle = "AR • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 850,
            artwork = AssetArtworkType.AUG_MARS_LANDCRUSHER,
            evoSubCategory = EvoSubCategory.AR,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFFF3B30),
            secondaryThemeColor = Color(0xFFFF9500)
        ),

        // 2. Submachine Guns (SMG) - 7 guns
        VaultAsset(
            id = "evo_mp40_predatory_cobra",
            name = "MP40 – Predatory Cobra",
            subtitle = "SMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 850,
            artwork = AssetArtworkType.MP40_PREDATORY_COBRA,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF073A),
            secondaryThemeColor = Color(0xFF8E001A)
        ),
        VaultAsset(
            id = "evo_ump_booyah_day_2021",
            name = "UMP – Booyah Day 2021",
            subtitle = "SMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 650,
            artwork = AssetArtworkType.UMP_BOOYAH_DAY_2021,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFFCC00),
            secondaryThemeColor = Color(0xFFE0E0E0)
        ),
        VaultAsset(
            id = "evo_mp5_platinum_divinity",
            name = "MP5 – Platinum Divinity",
            subtitle = "SMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.MP5_PLATINUM_DIVINITY,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFE0F7FA),
            secondaryThemeColor = Color(0xFFFFD700)
        ),
        VaultAsset(
            id = "evo_mp40_chromasonic",
            name = "MP40 – Chromasonic",
            subtitle = "SMG • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC_PLUS,
            pointCost = 900,
            artwork = AssetArtworkType.MP40_CHROMASONIC,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFBC13FE),
            secondaryThemeColor = Color(0xFF00F3FF)
        ),
        VaultAsset(
            id = "evo_thompson_cindered_colossus",
            name = "Thompson – Cindered Colossus",
            subtitle = "SMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.THOMPSON_CINDERED_COLOSSUS,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF4500),
            secondaryThemeColor = Color(0xFF6B6B6B)
        ),
        VaultAsset(
            id = "evo_p90_gilded_corrosion",
            name = "P90 – Gilded Corrosion",
            subtitle = "SMG • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 800,
            artwork = AssetArtworkType.P90_GILDED_CORROSION,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFD4AF37),
            secondaryThemeColor = Color(0xFF7FFF00)
        ),
        VaultAsset(
            id = "evo_ump_booyah_classic",
            name = "UMP – Booyah Day Classic",
            subtitle = "SMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 600,
            artwork = AssetArtworkType.UMP_BOOYAH_CLASSIC,
            evoSubCategory = EvoSubCategory.SMG,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFFFF00),
            secondaryThemeColor = Color(0xFF525252)
        ),

        // 3. Shotguns (SG) - 4 guns
        VaultAsset(
            id = "evo_m1014_green_flame_draco",
            name = "M1014 – Green Flame Draco",
            subtitle = "SG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 800,
            artwork = AssetArtworkType.M1014_GREEN_FLAME_DRACO,
            evoSubCategory = EvoSubCategory.SHOTGUN,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF00FF66),
            secondaryThemeColor = Color(0xFF9B30FF)
        ),
        VaultAsset(
            id = "evo_m1887_sterling_conqueror",
            name = "M1887 – Sterling Conqueror",
            subtitle = "SG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 850,
            artwork = AssetArtworkType.M1887_STERLING_CONQUEROR,
            evoSubCategory = EvoSubCategory.SHOTGUN,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF8A2BE2),
            secondaryThemeColor = Color(0xFFC0C0C0)
        ),
        VaultAsset(
            id = "evo_m1014_scorpio_shatter",
            name = "M1014 – Scorpio Shatter",
            subtitle = "SG • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC_PLUS,
            pointCost = 900,
            artwork = AssetArtworkType.M1014_SCORPIO_SHATTER,
            evoSubCategory = EvoSubCategory.SHOTGUN,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFDC143C),
            secondaryThemeColor = Color(0xFFFFD700)
        ),
        VaultAsset(
            id = "evo_m1887_crimson_heir",
            name = "M1887 – Crimson Heir",
            subtitle = "SG • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC_PLUS,
            pointCost = 900,
            artwork = AssetArtworkType.M1887_CRIMSON_HEIR,
            evoSubCategory = EvoSubCategory.SHOTGUN,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFFF1E38),
            secondaryThemeColor = Color(0xFFE6B800)
        ),

        // 4. Marksman, Sniper, LMG & Pistols - 4 guns
        VaultAsset(
            id = "evo_woodpecker_majestic_prowler",
            name = "Woodpecker – Majestic Prowler",
            subtitle = "Marksman • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 750,
            artwork = AssetArtworkType.WOODPECKER_MAJESTIC_PROWLER,
            evoSubCategory = EvoSubCategory.SNIPER_OTHERS,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFFA500),
            secondaryThemeColor = Color(0xFFFFFFFF)
        ),
        VaultAsset(
            id = "evo_awm_wavebreaker_kaze",
            name = "AWM – Wavebreaker Kaze",
            subtitle = "Sniper • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 850,
            artwork = AssetArtworkType.AWM_WAVEBREAKER_KAZE,
            evoSubCategory = EvoSubCategory.SNIPER_OTHERS,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF00CED1),
            secondaryThemeColor = Color(0xFF1E90FF)
        ),
        VaultAsset(
            id = "evo_m60_dreambreaker",
            name = "M60 – Dreambreaker",
            subtitle = "LMG • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 700,
            artwork = AssetArtworkType.M60_DREAMBREAKER,
            evoSubCategory = EvoSubCategory.SNIPER_OTHERS,
            maxLevel = 7,
            primaryThemeColor = Color(0xFFFF69B4),
            secondaryThemeColor = Color(0xFF7B68EE)
        ),
        VaultAsset(
            id = "evo_g18_conqueror",
            name = "G18 – Conqueror",
            subtitle = "Pistol • Max Lv.7",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.LEGENDARY,
            pointCost = 600,
            artwork = AssetArtworkType.G18_CONQUEROR,
            evoSubCategory = EvoSubCategory.SNIPER_OTHERS,
            maxLevel = 7,
            primaryThemeColor = Color(0xFF00BFFF),
            secondaryThemeColor = Color(0xFFFFD700)
        ),

        // 5. Upcoming / Special Concept Evo Skins (2026-2027) - 2 guns
        VaultAsset(
            id = "evo_deagle_solar_eclipse",
            name = "Desert Eagle – Solar Eclipse",
            subtitle = "Upcoming • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.ULTRA_MYTHIC,
            pointCost = 950,
            artwork = AssetArtworkType.DEAGLE_SOLAR_ECLIPSE,
            evoSubCategory = EvoSubCategory.UPCOMING,
            maxLevel = 8,
            primaryThemeColor = Color(0xFFFF8C00),
            secondaryThemeColor = Color(0xFFFFD700)
        ),
        VaultAsset(
            id = "evo_ac80_cybernetic_viper",
            name = "AC80 – Cybernetic Viper",
            subtitle = "Upcoming • Max Lv.8",
            category = AssetCategory.EVO_GUNS,
            rarity = RarityTier.MYTHIC,
            pointCost = 850,
            artwork = AssetArtworkType.AC80_CYBERNETIC_VIPER,
            evoSubCategory = EvoSubCategory.UPCOMING,
            maxLevel = 8,
            primaryThemeColor = Color(0xFF00FF41),
            secondaryThemeColor = Color(0xFFA9A9A9)
        ),

        // Emotes (Classic + Max Evo)
        VaultAsset(
            id = "emote_throne",
            name = "Throne of Kings",
            subtitle = "Classic Veteran Emote",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.LEGENDARY,
            pointCost = 450,
            artwork = AssetArtworkType.THRONE_EMOTE,
            primaryThemeColor = LegendaryGold,
            secondaryThemeColor = Color(0xFFFF6B00)
        ),
        VaultAsset(
            id = "emote_pirate_flag",
            name = "Pirate's Flag",
            subtitle = "Classic Rare Emote",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.EPIC,
            pointCost = 300,
            artwork = AssetArtworkType.PIRATE_FLAG_EMOTE,
            primaryThemeColor = NeonCyan,
            secondaryThemeColor = ElectricPurple
        ),
        VaultAsset(
            id = "emote_flowers",
            name = "Flowers of Love",
            subtitle = "Classic Valentine Emote",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.EPIC,
            pointCost = 250,
            artwork = AssetArtworkType.ROSE_EMOTE,
            primaryThemeColor = Color(0xFFFF4D8D),
            secondaryThemeColor = NeonCyan
        ),
        VaultAsset(
            id = "emote_draco_summon",
            name = "Draco Summon Max",
            subtitle = "Evo Max Exclusive",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.MYTHIC,
            pointCost = 700,
            artwork = AssetArtworkType.DRACO_SUMMON_EMOTE,
            primaryThemeColor = NeonCyan,
            secondaryThemeColor = ElectricPurple
        ),
        VaultAsset(
            id = "emote_cobra_rage",
            name = "Cobra Rage Max",
            subtitle = "Evo Max Exclusive",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.MYTHIC,
            pointCost = 650,
            artwork = AssetArtworkType.COBRA_RAGE_EMOTE,
            primaryThemeColor = CyberCrimson,
            secondaryThemeColor = ElectricPurple
        ),
        VaultAsset(
            id = "emote_megalodon_bite",
            name = "Megalodon Bite Max",
            subtitle = "Evo Max Exclusive",
            category = AssetCategory.EMOTES,
            rarity = RarityTier.LEGENDARY,
            pointCost = 550,
            artwork = AssetArtworkType.MEGALODON_BITE_EMOTE,
            primaryThemeColor = NeonCyan,
            secondaryThemeColor = CyberCrimson
        )
    )

    val realisticGamerHandles: List<String> = listOf(
        "꧁༒☬BadBoy☬༒꧂",
        "SK_SABBIR_YT",
        "ᴮᴰ᭄✿ARAFAT࿐",
        "TOXIC_GAMER_99",
        "⚡Viper_X⚡",
        "₦ł₦J₳_FF",
        "★彡[Đ€VƗŁ]彡★",
        "么•Raistar_OP",
        "ツ_Kɪɴɢ_Sʜᴀᴅᴏᴡ",
        "༺₦Ї₦ℑ₳༻",
        "✿Qᴜᴇᴇɴ_Sᴀᴋᴜʀᴀ࿐",
        "亗_Gʜᴏsᴛ_X_亗",
        "꧁☆☬FRØST☬☆꧂",
        "『sʜʀᴋ』•Bʟᴀᴢᴇ"
    )

    val serverRegions: List<String> = listOf("SG-01", "IND-04", "BR-02", "MEA-03", "EU-01")
}
