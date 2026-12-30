package com.hifzhuna.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hifzhuna.app.core.designsystem.HifzhunaTheme

@Immutable
data class HifzhunaScreenSlots(
    val homeScreen: @Composable (NavHostController) -> Unit,
    val mushafIndexScreen: @Composable (NavHostController) -> Unit,
    val hafalanListScreen: @Composable (NavHostController) -> Unit,
    val pengaturanScreen: @Composable (NavHostController) -> Unit,
    val mushafReaderScreen: @Composable (NavHostController, HifzhunaRoute.MushafReader) -> Unit,
    val tajwidListScreen: @Composable (NavHostController) -> Unit,
    val tajwidDetailScreen: @Composable (NavHostController, HifzhunaRoute.TajwidDetail) -> Unit,
    val hafalanDetailScreen: @Composable (NavHostController, HifzhunaRoute.HafalanDetail) -> Unit,
    val setorHafalanScreen: @Composable (NavHostController, HifzhunaRoute.SetorHafalan) -> Unit,
    val tambahTargetScreen: @Composable (NavHostController) -> Unit,
    val aboutTanzilScreen: @Composable (NavHostController) -> Unit
)

@Composable
fun HifzhunaAppShell(
    screenSlots: HifzhunaScreenSlots,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = isTopLevelDestination(currentDestination)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                HifzhunaBottomBar(
                    currentDestination = currentDestination,
                    onNavigateToTab = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        HifzhunaNavHost(
            navController = navController,
            screenSlots = screenSlots,
            contentPadding = innerPadding
        )
    }
}

@Composable
fun HifzhunaBottomBar(
    currentDestination: NavDestination?,
    onNavigateToTab: (BottomNavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = HifzhunaTheme.colors.cardBorder
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            BottomNavDestination.entries.forEach { tab ->
                val isSelected = currentDestination
                    ?.hierarchy
                    ?.any { it.hasRoute(tab.route::class) } == true

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigateToTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun HifzhunaNavHost(
    navController: NavHostController,
    screenSlots: HifzhunaScreenSlots,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HifzhunaRoute.Home,
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        composable<HifzhunaRoute.Home> {
            screenSlots.homeScreen(navController)
        }
        composable<HifzhunaRoute.MushafIndex> {
            screenSlots.mushafIndexScreen(navController)
        }
        composable<HifzhunaRoute.HafalanList> {
            screenSlots.hafalanListScreen(navController)
        }
        composable<HifzhunaRoute.Pengaturan> {
            screenSlots.pengaturanScreen(navController)
        }
        composable<HifzhunaRoute.MushafReader> { backStackEntry ->
            val route = backStackEntry.toRoute<HifzhunaRoute.MushafReader>()
            screenSlots.mushafReaderScreen(navController, route)
        }
        composable<HifzhunaRoute.TajwidList> {
            screenSlots.tajwidListScreen(navController)
        }
        composable<HifzhunaRoute.TajwidDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<HifzhunaRoute.TajwidDetail>()
            screenSlots.tajwidDetailScreen(navController, route)
        }
        composable<HifzhunaRoute.HafalanDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<HifzhunaRoute.HafalanDetail>()
            screenSlots.hafalanDetailScreen(navController, route)
        }
        composable<HifzhunaRoute.SetorHafalan> { backStackEntry ->
            val route = backStackEntry.toRoute<HifzhunaRoute.SetorHafalan>()
            screenSlots.setorHafalanScreen(navController, route)
        }
        composable<HifzhunaRoute.TambahTarget> {
            screenSlots.tambahTargetScreen(navController)
        }
        composable<HifzhunaRoute.AboutTanzil> {
            screenSlots.aboutTanzilScreen(navController)
        }
    }
}

private fun isTopLevelDestination(destination: NavDestination?): Boolean {
    if (destination == null) return true
    return BottomNavDestination.entries.any { tab ->
        destination.hierarchy.any { it.hasRoute(tab.route::class) }
    }
}