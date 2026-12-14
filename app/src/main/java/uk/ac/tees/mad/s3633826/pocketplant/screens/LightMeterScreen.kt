package uk.ac.tees.mad.s3633826.pocketplant.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import uk.ac.tees.mad.s3633826.pocketplant.R
import uk.ac.tees.mad.s3633826.pocketplant.data.LightAdvice
import uk.ac.tees.mad.s3633826.pocketplant.data.LightLevel
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.data.lightAdvice
import uk.ac.tees.mad.s3633826.pocketplant.data.lightLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightMeterScreen(plant: Plant?, onBack: () -> Unit, onSave: (Int) -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val sensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    var lux by remember { mutableStateOf<Int?>(null) }

    // The sensor only runs while this screen is open and on top.
    LifecycleResumeEffect(sensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                lux = event.values[0].toInt()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.light_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.light_back_cd),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (sensor == null) {
                Text(stringResource(R.string.light_no_sensor))
                return@Column
            }

            Text(stringResource(R.string.light_hint))

            val reading = lux
            if (reading == null) {
                Text(stringResource(R.string.light_waiting))
            } else {
                Text(
                    text = stringResource(R.string.light_lux, reading),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = lightLevelText(reading),
                    style = MaterialTheme.typography.titleLarge,
                )
                val advice = lightAdviceText(plant?.sunlight.orEmpty(), reading)
                if (advice != null) {
                    Text(text = advice, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Button(
                onClick = { reading?.let(onSave) },
                enabled = reading != null && plant != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.light_save))
            }
        }
    }
}

@Composable
fun lightLevelText(lux: Int): String = stringResource(
    when (lightLevel(lux)) {
        LightLevel.LOW -> R.string.light_level_low
        LightLevel.MEDIUM -> R.string.light_level_medium
        LightLevel.BRIGHT -> R.string.light_level_bright
        LightLevel.VERY_BRIGHT -> R.string.light_level_very_bright
    },
)

@Composable
fun lightAdviceText(sunlight: String, lux: Int): String? = when (lightAdvice(sunlight, lux)) {
    LightAdvice.TOO_DARK -> stringResource(R.string.light_too_dark)
    LightAdvice.GOOD -> stringResource(R.string.light_good)
    LightAdvice.TOO_BRIGHT -> stringResource(R.string.light_too_bright)
    LightAdvice.UNKNOWN -> null
}
