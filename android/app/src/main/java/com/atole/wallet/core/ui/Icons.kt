package com.atole.wallet.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.atole.wallet.data.MovementIcon
import com.composables.icons.lucide.Bike
import com.composables.icons.lucide.Briefcase
import com.composables.icons.lucide.ChartColumn
import com.composables.icons.lucide.Cloud
import com.composables.icons.lucide.Coffee
import com.composables.icons.lucide.Coins
import com.composables.icons.lucide.Dumbbell
import com.composables.icons.lucide.FileText
import com.composables.icons.lucide.Gem
import com.composables.icons.lucide.Gift
import com.composables.icons.lucide.GraduationCap
import com.composables.icons.lucide.House
import com.composables.icons.lucide.Landmark
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Music
import com.composables.icons.lucide.Pill
import com.composables.icons.lucide.Plane
import com.composables.icons.lucide.Receipt
import com.composables.icons.lucide.ShieldCheck
import com.composables.icons.lucide.ShoppingCart
import com.composables.icons.lucide.Soup
import com.composables.icons.lucide.TrendingUp
import com.composables.icons.lucide.Wallet
import com.composables.icons.lucide.Wifi
import com.composables.icons.lucide.Zap

val MovementIcon.vector: ImageVector
    get() = when (this) {
        MovementIcon.BRIEFCASE -> Lucide.Briefcase
        MovementIcon.CART -> Lucide.ShoppingCart
        MovementIcon.COFFEE -> Lucide.Coffee
        MovementIcon.WIFI -> Lucide.Wifi
        MovementIcon.ZAP -> Lucide.Zap
        MovementIcon.LANDMARK -> Lucide.Landmark
        MovementIcon.FILE -> Lucide.FileText
        MovementIcon.TRENDING -> Lucide.TrendingUp
        MovementIcon.SHIELD -> Lucide.ShieldCheck
        MovementIcon.PLANE -> Lucide.Plane
        MovementIcon.GIFT -> Lucide.Gift
        MovementIcon.GEM -> Lucide.Gem
        MovementIcon.CHART -> Lucide.ChartColumn
        MovementIcon.COINS -> Lucide.Coins
        MovementIcon.SOUP -> Lucide.Soup
        MovementIcon.BIKE -> Lucide.Bike
        MovementIcon.MUSIC -> Lucide.Music
        MovementIcon.CLOUD -> Lucide.Cloud
        MovementIcon.DUMBBELL -> Lucide.Dumbbell
        MovementIcon.PILL -> Lucide.Pill
        MovementIcon.HOME -> Lucide.House
        MovementIcon.CAP -> Lucide.GraduationCap
        MovementIcon.WALLET -> Lucide.Wallet
        MovementIcon.RECEIPT -> Lucide.Receipt
    }
