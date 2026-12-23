package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ClubHomeScreen
import com.example.ui.screens.GameAnalysisScreen
import com.example.ui.screens.OpeningsScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.TrapsScreen
import com.example.ui.theme.BrassContainer
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.WalnutDark

@Composable
fun DamaClubApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoVoid)
    ) {
        val useRail = maxWidth >= 700.dp

        if (useRail) {
            Scaffold(
                containerColor = EspressoVoid,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(containerColor = WalnutDark) {
                        ClubTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BrassLight,
                                    selectedTextColor = BrassLight,
                                    indicatorColor = BrassContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        ActiveTabContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 640.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = EspressoVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = WalnutDark,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        ClubTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrassGold,
                                    selectedTextColor = BrassLight,
                                    indicatorColor = BrassContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                ActiveTabContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    uiState: DamaUiState,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    if (uiState.analysis.isOpen) {
        GameAnalysisScreen(
            analysis = uiState.analysis,
            showSquareNumbers = uiState.prefs.showSquareNumbers,
            onBack = viewModel::closeAnalysis,
            onSelectPly = viewModel::selectAnalysisPly,
            onToggleBestArrow = viewModel::toggleAnalysisBestMoveArrow,
            onFlip = viewModel::flipAnalysisBoard,
            onNextMistake = viewModel::jumpToNextMistake,
            onRetryFromHere = viewModel::retryFromAnalysisPosition,
            modifier = modifier
        )
        return
    }

    when (uiState.activeTab) {
        ClubTab.CLUB -> ClubHomeScreen(
            uiState = uiState,
            onPlayVariant = { variant -> viewModel.selectVariant(variant, jumpToPlay = true) },
            onOpenOpenings = { variant -> viewModel.openVariantOpenings(variant) },
            onOpenTraps = { variant -> viewModel.openVariantTraps(variant) },
            onOpenAllTraps = {
                viewModel.setTrapFilterVariant(null)
                viewModel.selectTab(ClubTab.TRAPS)
            },
            modifier = modifier
        )
        ClubTab.PLAY -> PlayScreen(
            uiState = uiState,
            onSquareTap = viewModel::onPlaySquareTap,
            onUndo = viewModel::undoMove,
            onHint = viewModel::requestHint,
            onFlip = viewModel::flipPlayBoard,
            onToggleNumbers = viewModel::toggleSquareNumbers,
            onAnalyze = viewModel::analyzeCurrentGame,
            onToggleLiveAnalysis = viewModel::toggleLiveAnalysis,
            onShowBestMove = viewModel::showLiveBestMoveOnBoard,
            onNewGame = { variant, mode, diff, color ->
                viewModel.startNewGame(
                    variant = variant,
                    mode = mode,
                    difficulty = diff,
                    humanColor = color
                )
            },
            onOpenOpenings = { variant -> viewModel.openVariantOpenings(variant) },
            modifier = modifier
        )
        ClubTab.OPENINGS -> OpeningsScreen(
            uiState = uiState,
            onSelectStartGroup = viewModel::setOpeningStartGroup,
            onSelectOpening = viewModel::openOpeningExplorer,
            onCloseExplorer = viewModel::closeOpeningExplorer,
            onSetMistakeMode = viewModel::setOpeningMistakeMode,
            onStepTo = viewModel::stepOpeningTo,
            onFlipBoard = viewModel::flipOpeningBoard,
            onToggleMastered = viewModel::toggleOpeningMastered,
            onPracticeFromHere = viewModel::practiceOpeningPosition,
            modifier = modifier
        )
        ClubTab.TRAPS -> TrapsScreen(
            uiState = uiState,
            onFilterVariant = viewModel::setTrapFilterVariant,
            onSelectTrap = viewModel::openTrap,
            onCloseTrap = viewModel::closeTrap,
            onSquareTap = viewModel::onTrapSquareTap,
            onHint = viewModel::revealTrapHint,
            onReset = viewModel::resetCurrentTrap,
            onFlip = viewModel::flipTrapBoard,
            onNextTrap = viewModel::openNextTrap,
            modifier = modifier
        )
    }
}

@Composable
private fun TabIcon(tab: ClubTab, selected: Boolean) {
    val icon = when (tab) {
        ClubTab.CLUB -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        ClubTab.PLAY -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
        ClubTab.OPENINGS -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
        ClubTab.TRAPS -> if (selected) Icons.Rounded.WarningAmber else Icons.Outlined.WarningAmber
    }
    Icon(icon, contentDescription = tab.label)
}
