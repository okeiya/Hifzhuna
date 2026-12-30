package com.hifzhuna.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
sealed interface HifzhunaRoute {

    @Serializable
    data object Home : HifzhunaRoute

    @Serializable
    data object MushafIndex : HifzhunaRoute

    @Serializable
    data object HafalanList : HifzhunaRoute

    @Serializable
    data object Pengaturan : HifzhunaRoute

    @Serializable
    data class MushafReader(
        val surahId: Int,
        val initialAyah: Int = 1
    ) : HifzhunaRoute

    @Serializable
    data object TajwidList : HifzhunaRoute

    @Serializable
    data class TajwidDetail(
        val materialId: Int
    ) : HifzhunaRoute

    @Serializable
    data class HafalanDetail(
        val targetId: Long
    ) : HifzhunaRoute

    @Serializable
    data class SetorHafalan(
        val targetId: Long
    ) : HifzhunaRoute

    @Serializable
    data object TambahTarget : HifzhunaRoute

    @Serializable
    data object AboutTanzil : HifzhunaRoute
}

enum class BottomNavDestination(
    val route: HifzhunaRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = HifzhunaRoute.Home,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    MUSHAF(
        route = HifzhunaRoute.MushafIndex,
        label = "Mushaf",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    HAFALAN(
        route = HifzhunaRoute.HafalanList,
        label = "Hafalan",
        selectedIcon = Icons.Filled.FactCheck,
        unselectedIcon = Icons.Outlined.FactCheck
    ),
    PENGATURAN(
        route = HifzhunaRoute.Pengaturan,
        label = "Pengaturan",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}