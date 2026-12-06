package uk.ac.tees.mad.s3633826.pocketplant

import org.junit.Assert.assertEquals
import org.junit.Test
import uk.ac.tees.mad.s3633826.pocketplant.data.LightAdvice
import uk.ac.tees.mad.s3633826.pocketplant.data.LightLevel
import uk.ac.tees.mad.s3633826.pocketplant.data.lightAdvice
import uk.ac.tees.mad.s3633826.pocketplant.data.lightLevel

class LightGuideTest {

    @Test
    fun levelsChangeAtTheRightLux() {
        assertEquals(LightLevel.LOW, lightLevel(499))
        assertEquals(LightLevel.MEDIUM, lightLevel(500))
        assertEquals(LightLevel.BRIGHT, lightLevel(2500))
        assertEquals(LightLevel.VERY_BRIGHT, lightLevel(10000))
    }

    @Test
    fun sunPlantInADarkRoomIsTooDark() {
        assertEquals(LightAdvice.TOO_DARK, lightAdvice("full sun", 800))
        assertEquals(LightAdvice.GOOD, lightAdvice("full sun", 20000))
    }

    @Test
    fun shadePlantInStrongLightIsTooBright() {
        assertEquals(LightAdvice.TOO_BRIGHT, lightAdvice("full shade", 8000))
        assertEquals(LightAdvice.GOOD, lightAdvice("full shade", 800))
        assertEquals(LightAdvice.TOO_DARK, lightAdvice("full shade", 50))
    }

    @Test
    fun plantThatLikesBothIsNeverTooBright() {
        assertEquals(LightAdvice.GOOD, lightAdvice("Full sun, part shade", 300))
        assertEquals(LightAdvice.GOOD, lightAdvice("Full sun, part shade", 30000))
    }

    @Test
    fun plantWithNoSunlightInfoGivesNoAdvice() {
        assertEquals(LightAdvice.UNKNOWN, lightAdvice("", 1000))
    }
}
