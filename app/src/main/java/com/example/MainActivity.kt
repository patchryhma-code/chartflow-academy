package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppSection
import com.example.ui.components.ChartFlowBottomNavBar
import com.example.ui.components.ChartFlowDrawerContent
import com.example.ui.components.ChartFlowTopBar
import com.example.ui.screens.BasicsScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.ManageStudioScreen
import com.example.ui.theme.ChartFlowTheme
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Rose900
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate900
import com.example.viewmodel.AcademyViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ChartFlowTheme {
                ChartFlowAcademyApp()
            }
        }
    }
}

@Composable
fun ChartFlowAcademyApp(
    viewModel: AcademyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Intercept system back button to close drawer first, then navigate back through sections
    BackHandler(enabled = drawerState.isOpen || uiState.currentSection != AppSection.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChartFlowDrawerContent(
                currentSection = uiState.currentSection,
                completedCount = uiState.completedCount,
                totalCount = uiState.totalLessonsCount,
                completionFraction = uiState.completionFraction,
                onSelectSection = { section ->
                    viewModel.navigateTo(section)
                    scope.launch { drawerState.close() }
                },
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Slate900,
            topBar = {
                ChartFlowTopBar(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onLogoClick = { viewModel.navigateTo(AppSection.HOME) }
                )
            },
            bottomBar = {
                ChartFlowBottomNavBar(
                    currentSection = uiState.currentSection,
                    onSelectSection = { viewModel.navigateTo(it) }
                )
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isStatusError) Rose900 else Emerald900,
                        contentColor = Slate50
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentSection,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                    },
                    label = "section_transition"
                ) { section ->
                    when (section) {
                        AppSection.HOME -> HomeScreen(
                            uiState = uiState,
                            onNavigate = viewModel::navigateTo
                        )
                        AppSection.BASICS -> BasicsScreen(
                            concepts = uiState.basics,
                            onSaveConcept = viewModel::saveBasicConcept,
                            onDeleteConcept = viewModel::deleteBasicConcept,
                            onStartLessons = { viewModel.navigateTo(AppSection.LESSONS) },
                            onOpenGlossary = { viewModel.navigateTo(AppSection.GLOSSARY) }
                        )
                        AppSection.LESSONS -> LessonsScreen(
                            uiState = uiState,
                            onSelectLesson = viewModel::selectLesson,
                            onToggleComplete = viewModel::toggleLessonComplete,
                            onRecordQuizScore = viewModel::recordQuizScore,
                            onSaveLesson = viewModel::saveLesson,
                            onOpenStudio = { viewModel.navigateTo(AppSection.MANAGE) }
                        )
                        AppSection.CALCULATOR -> CalculatorScreen(
                            uiState = uiState,
                            onUpdateInputs = viewModel::updateCalculatorInputs,
                            onApplyPreset = viewModel::applyCalculatorPreset,
                            onSavePreset = viewModel::saveCurrentAsPreset,
                            onDeletePreset = viewModel::deleteCalculatorPreset
                        )
                        AppSection.GLOSSARY -> GlossaryScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::updateGlossaryQuery,
                            onCategoryChange = viewModel::updateGlossaryCategory,
                            onSaveTerm = viewModel::saveGlossaryTerm,
                            onDeleteTerm = viewModel::deleteGlossaryTerm
                        )
                        AppSection.MANAGE -> ManageStudioScreen(
                            uiState = uiState,
                            onSaveLesson = viewModel::saveLesson,
                            onDeleteLesson = viewModel::deleteLesson,
                            onResetLessons = viewModel::resetLessonsToDefault,
                            onSaveBasic = viewModel::saveBasicConcept,
                            onDeleteBasic = viewModel::deleteBasicConcept,
                            onResetBasics = viewModel::resetBasicsToDefault,
                            onSaveGlossary = viewModel::saveGlossaryTerm,
                            onDeleteGlossary = viewModel::deleteGlossaryTerm,
                            onResetGlossary = viewModel::resetGlossaryToDefault,
                            onResetAll = viewModel::resetAllToDefaults,
                            onGetExportJson = viewModel::getExportJson,
                            onImportJson = viewModel::importFromJson,
                            onCopiedNotice = {
                                viewModel.notifyMessage("Academy JSON backup copied to clipboard.")
                            }
                        )
                    }
                }
            }
        }
    }
}
