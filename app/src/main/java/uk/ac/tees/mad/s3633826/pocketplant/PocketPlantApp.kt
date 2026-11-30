package uk.ac.tees.mad.s3633826.pocketplant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import uk.ac.tees.mad.s3633826.pocketplant.navigation.Destinations
import uk.ac.tees.mad.s3633826.pocketplant.screens.AddPlantScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.MyPlantsScreen
import uk.ac.tees.mad.s3633826.pocketplant.screens.SplashScreen
import uk.ac.tees.mad.s3633826.pocketplant.viewmodel.PlantsViewModel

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
            )
        }
        composable(Destinations.ADD_PLANT) {
            AddPlantScreen(
                onBack = { navController.popBackStack() },
                onSave = { commonName, nickname ->
                    viewModel.addPlant(commonName, nickname)
                    navController.popBackStack()
                },
            )
        }
    }
}
