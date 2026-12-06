package uk.ac.tees.mad.s3633826.pocketplant.data

enum class LightLevel { LOW, MEDIUM, BRIGHT, VERY_BRIGHT }

enum class LightAdvice { TOO_DARK, GOOD, TOO_BRIGHT, UNKNOWN }

fun lightLevel(lux: Int): LightLevel = when {
    lux < 500 -> LightLevel.LOW
    lux < 2500 -> LightLevel.MEDIUM
    lux < 10000 -> LightLevel.BRIGHT
    else -> LightLevel.VERY_BRIGHT
}

// A rough guide only. The sunlight text comes from Perenual, for example "full sun, part shade".
fun lightAdvice(sunlight: String, lux: Int): LightAdvice {
    val text = sunlight.lowercase()
    val likesSun = "sun" in text
    val likesShade = "shade" in text
    if (!likesSun && !likesShade) return LightAdvice.UNKNOWN

    val lowest = if (likesShade) 200 else 2500
    val highest = if (likesSun) Int.MAX_VALUE else 5000
    return when {
        lux < lowest -> LightAdvice.TOO_DARK
        lux > highest -> LightAdvice.TOO_BRIGHT
        else -> LightAdvice.GOOD
    }
}
