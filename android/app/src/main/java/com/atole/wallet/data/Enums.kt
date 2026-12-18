package com.atole.wallet.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.atole.wallet.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AccountKind(@StringRes val label: Int) {
    @SerialName("account") ACCOUNT(R.string.kind_account),
    @SerialName("budget") BUDGET(R.string.kind_budget),
    @SerialName("reserve") RESERVE(R.string.kind_reserve),
    @SerialName("savings") SAVINGS(R.string.kind_savings),
    @SerialName("goal") GOAL(R.string.kind_goal),
    @SerialName("investment") INVESTMENT(R.string.kind_investment),
    ;

    val isGoal get() = this == GOAL || this == SAVINGS || this == RESERVE
}

@Serializable
enum class Artwork(@DrawableRes val drawable: Int) {
    @SerialName("bauhaus_red") BAUHAUS_RED(R.drawable.art_bauhaus_red),
    @SerialName("bauhaus_blue") BAUHAUS_BLUE(R.drawable.art_bauhaus_blue),
    @SerialName("crypto_glow") CRYPTO_GLOW(R.drawable.art_crypto_glow),
    @SerialName("green_stripes") GREEN_STRIPES(R.drawable.art_green_stripes),
    @SerialName("emerald_split") EMERALD_SPLIT(R.drawable.art_emerald_split),
    @SerialName("slate_split") SLATE_SPLIT(R.drawable.art_slate_split),
    @SerialName("coral_blocks") CORAL_BLOCKS(R.drawable.art_coral_blocks),
    @SerialName("violet_waves") VIOLET_WAVES(R.drawable.art_violet_waves),
    @SerialName("pink_orb") PINK_ORB(R.drawable.art_pink_orb),
    @SerialName("sand_arcs") SAND_ARCS(R.drawable.art_sand_arcs),
    @SerialName("periwinkle_grid") PERIWINKLE_GRID(R.drawable.art_periwinkle_grid),
    @SerialName("obsidian") OBSIDIAN(R.drawable.art_obsidian),
}

@Serializable
enum class MovementIcon {
    @SerialName("briefcase") BRIEFCASE,
    @SerialName("cart") CART,
    @SerialName("coffee") COFFEE,
    @SerialName("wifi") WIFI,
    @SerialName("zap") ZAP,
    @SerialName("landmark") LANDMARK,
    @SerialName("file") FILE,
    @SerialName("trending") TRENDING,
    @SerialName("shield") SHIELD,
    @SerialName("plane") PLANE,
    @SerialName("gift") GIFT,
    @SerialName("gem") GEM,
    @SerialName("chart") CHART,
    @SerialName("coins") COINS,
    @SerialName("soup") SOUP,
    @SerialName("bike") BIKE,
    @SerialName("music") MUSIC,
    @SerialName("cloud") CLOUD,
    @SerialName("dumbbell") DUMBBELL,
    @SerialName("pill") PILL,
    @SerialName("home") HOME,
    @SerialName("cap") CAP,
    @SerialName("wallet") WALLET,
    @SerialName("receipt") RECEIPT,
}
