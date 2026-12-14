package uk.ac.tees.mad.s3633826.pocketplant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uk.ac.tees.mad.s3633826.pocketplant.navigation.Destinations
import uk.ac.tees.mad.s3633826.pocketplant.screens.AddPlantScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.LightMeterScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.MyPlantsScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.PlantDetailScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.SplashScreen
import uk.ac.tees.mad.s3633826.pocketplant.viewmodel.PlantsViewModel
import uk.ac.tees.mad.s3633826.pocketplant.viewmodel.SearchViewModel

@Composable
fun PocketPlantApp() {
    val navController = rememberNavController()
    val viewModel: PlantsViewModel = viewModel()

    NavHost(navController = navController, startDestination = Destinations.SPLASH) {
        composable(Destinations.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Destinations.MY_PLANTS) {
                        popUpTo(Destinations.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(Destinations.MY_PLANTS) {
            val plants by viewModel.plants.collectAsStateWithLifecycle()
            MyPlantsScreen(
                plants = plants,
                onAddClick = { navController.navigate(Destinations.ADD_PLANT) },
                onDelete = { viewModel.deletePlant(it) },
                onUndo = { viewModel.restorePlant(it) },
                onPlantClick = { navController.navigate(Destinations.plantDetail(it.id)) },
            )
        }
        composable(Destinations.ADD_PLANT) {
            val searchViewModel: SearchViewModel = viewModel()
            val search by searchViewModel.state.collectAsStateWithLifecycle()
            AddPlantScreen(
                search = search,
                onSearch = { searchViewModel.search(it) },
                onPick = { searchViewModel.pick(it) },
                onClearPick = { searchViewModel.clear() },
                onBack = { navController.popBackStack() },
                onSave = { plant ->
                    viewModel.addPlant(plant)
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = Destinations.PLANT_DETAIL,
            arguments = listOf(navArgument("plantId") { type = NavType.LongType }),
        ) { entry ->
            val plants by viewModel.plants.collectAsStateWithLifecycle()
            val plantId = entry.arguments?.getLong("plantId")
            PlantDetailScreen(
                plant = plants.find { it.id == plantId },
                onBack = { navController.popBackStack() },
                onMeasureLight = { navController.navigate(Destinations.lightMeter(it.id)) },
                onRename = { plant, nickname -> viewModel.renamePlant(plant, nickname) },
            )
        }
        composable(
            route = Destinations.LIGHT_METER,
            arguments = listOf(navArgument("plantId") { type = NavType.LongType }),
        ) { entry ->
            val plants by viewModel.plants.collectAsStateWithLifecycle()
            val plant = plants.find { it.id == entry.arguments?.getLong("plantId") }
            LightMeterScreen(
                plant = plant,
                onBack = { navController.popBackStack() },
                onSave = { lux ->
                    if (plant != null) viewModel.saveLight(plant, lux)
                    navController.popBackStack()
                },
            )
        }
    }
}
