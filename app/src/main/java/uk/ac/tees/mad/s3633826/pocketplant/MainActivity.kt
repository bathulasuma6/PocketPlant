package uk.ac.tees.mad.s3633826.pocketplant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import uk.ac.tees.mad.s3633826.pocketplant.ui.theme.PocketPlantTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketPlantTheme {
                PocketPlantApp()
            }
        }
    }
}
