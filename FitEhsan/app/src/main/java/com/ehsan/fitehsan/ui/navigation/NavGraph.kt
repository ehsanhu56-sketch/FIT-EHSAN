package com.ehsan.fitehsan.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ehsan.fitehsan.R
import com.ehsan.fitehsan.di.AppContainer
import com.ehsan.fitehsan.ui.components.BottomItem
import com.ehsan.fitehsan.ui.components.GlassBackground
import com.ehsan.fitehsan.ui.components.GlassBottomBar
import com.ehsan.fitehsan.ui.screens.exercise.ExerciseDetailScreen
import com.ehsan.fitehsan.ui.screens.home.HomeScreen
import com.ehsan.fitehsan.ui.screens.library.LibraryScreen
import com.ehsan.fitehsan.ui.screens.onboarding.OnboardingScreen
import com.ehsan.fitehsan.ui.screens.plans.PlansScreen
import com.ehsan.fitehsan.ui.screens.profile.ProfileScreen
import com.ehsan.fitehsan.ui.screens.progress.ProgressScreen
import com.ehsan.fitehsan.ui.screens.splash.SplashScreen
import com.ehsan.fitehsan.ui.screens.workout.WorkoutScreen
import com.ehsan.fitehsan.ui.viewmodel.FitViewModel
import com.ehsan.fitehsan.ui.viewmodel.StartupState

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val PLANS = "plans"
    const val LIBRARY = "library"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val EXERCISE = "exercise/{id}"
    const val WORKOUT = "workout/{day}"

    fun exercise(id: Int) = "exercise/$id"
    fun workout(day: Int) = "workout/$day"
}

private val TAB_ROUTES = listOf(
    Routes.HOME, Routes.PLANS, Routes.LIBRARY, Routes.PROGRESS, Routes.PROFILE
)

@Composable
fun FitEhsanNavHost(container: AppContainer) {
    val vm: FitViewModel = viewModel(factory = FitViewModel.factory(container))
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val startup by vm.startup.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val plan by vm.plan.collectAsStateWithLifecycle()
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val weights by vm.weights.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()

    var splashDone by rememberSaveable { mutableStateOf(false) }

    // Decides where to go after the splash, and reacts when onboarding finishes or data is reset.
    LaunchedEffect(splashDone, startup) {
        if (!splashDone) return@LaunchedEffect
        val route = navController.currentDestination?.route
        when (startup) {
            StartupState.Loading -> Unit
            StartupState.Ready -> {
                if (route == Routes.SPLASH || route == Routes.ONBOARDING) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            StartupState.NeedsOnboarding -> {
                if (route != Routes.ONBOARDING) {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (route != navController.currentDestination?.route) {
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val tabs = listOf(
        BottomItem(Routes.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        BottomItem(Routes.PLANS, stringResource(R.string.nav_plans), Icons.Rounded.CalendarMonth),
        BottomItem(Routes.LIBRARY, stringResource(R.string.nav_library), Icons.Rounded.FitnessCenter),
        BottomItem(Routes.PROGRESS, stringResource(R.string.nav_progress), Icons.Rounded.BarChart),
        BottomItem(Routes.PROFILE, stringResource(R.string.nav_profile), Icons.Rounded.Person)
    )

    GlassBackground {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(tween(350)) + scaleIn(initialScale = 0.96f, animationSpec = tween(350)) },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(200)) + scaleOut(targetScale = 0.96f, animationSpec = tween(250)) }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = { splashDone = true })
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(onComplete = vm::completeOnboarding)
            }

            composable(Routes.HOME) {
                profile?.let { p ->
                    HomeScreen(
                        profile = p,
                        plan = plan,
                        exercises = exercises,
                        stats = stats,
                        onStartWorkout = { day -> navController.navigate(Routes.workout(day)) },
                        onOpenPlans = { navigateToTab(Routes.PLANS) }
                    )
                }
            }

            composable(Routes.PLANS) {
                PlansScreen(
                    plan = plan,
                    exercises = exercises,
                    onStartWorkout = { day -> navController.navigate(Routes.workout(day)) },
                    onOpenExercise = { id -> navController.navigate(Routes.exercise(id)) }
                )
            }

            composable(Routes.LIBRARY) {
                LibraryScreen(
                    exercises = exercises,
                    onOpenExercise = { id -> navController.navigate(Routes.exercise(id)) }
                )
            }

            composable(Routes.PROGRESS) {
                ProgressScreen(
                    stats = stats,
                    sessions = sessions,
                    weights = weights,
                    onAddWeight = vm::addWeight
                )
            }

            composable(Routes.PROFILE) {
                profile?.let { p ->
                    ProfileScreen(
                        profile = p,
                        onSave = vm::updateProfile,
                        onReset = vm::resetAll
                    )
                }
            }

            composable(
                route = Routes.EXERCISE,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
                enterTransition = {
                    slideInVertically(tween(400)) { it / 6 } + fadeIn(tween(400))
                },
                popExitTransition = {
                    slideOutVertically(tween(300)) { it / 6 } + fadeOut(tween(250))
                }
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: -1
                ExerciseDetailScreen(
                    exercise = exercises.firstOrNull { it.id == id },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.WORKOUT,
                arguments = listOf(navArgument("day") { type = NavType.IntType }),
                enterTransition = {
                    slideInVertically(tween(450)) { it / 6 } + fadeIn(tween(450))
                },
                popExitTransition = {
                    slideOutVertically(tween(300)) { it / 6 } + fadeOut(tween(250))
                }
            ) { entry ->
                val dayNumber = entry.arguments?.getInt("day") ?: 1
                WorkoutScreen(
                    day = plan?.days?.firstOrNull { it.dayNumber == dayNumber },
                    exercises = exercises,
                    weightKg = profile?.weightKg ?: 70f,
                    onFinish = { session ->
                        vm.saveSession(session)
                        navController.popBackStack()
                    },
                    onExit = { navController.popBackStack() }
                )
            }
        }

        AnimatedVisibility(
            visible = currentRoute in TAB_ROUTES,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(350)) { it } + fadeIn(tween(350)),
            exit = slideOutVertically(tween(250)) { it } + fadeOut(tween(200))
        ) {
            GlassBottomBar(
                items = tabs,
                selectedRoute = currentRoute,
                onSelect = navigateToTab
            )
        }
    }
}
