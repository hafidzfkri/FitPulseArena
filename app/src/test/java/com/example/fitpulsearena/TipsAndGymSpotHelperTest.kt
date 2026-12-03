package com.example.fitpulsearena

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TipsAndGymSpotHelperTest {

    @Test
    fun `validateNewTip rejects blank title and builds trimmed POST payload when valid`() {
        assertNull(TipsAndGymSpotHelper.validateNewTip("   ", "Isi catatan", userId = 2))

        val valid = TipsAndGymSpotHelper.validateNewTip(
            title = "  Jaga tempo eksentrik 3 detik pada Squat  ",
            body = "  Fokuskan dorongan dari tengah telapak kaki.  ",
            userId = 2
        )
        assertNotNull(valid)
        assertEquals("Jaga tempo eksentrik 3 detik pada Squat", valid!!.title)
        assertEquals("Fokuskan dorongan dari tengah telapak kaki.", valid.body)
        assertEquals(2, valid.userId)
    }

    @Test
    fun `formatCoachDisplayLabel formats coach directory row cleanly`() {
        val coach = CoachUser(
            id = 1,
            name = "Leanne Graham",
            username = "Bret",
            email = "leanne@arena.fit"
        )
        assertEquals(
            "Coach Leanne Graham (@Bret)",
            TipsAndGymSpotHelper.formatCoachDisplayLabel(coach)
        )
    }

    @Test
    fun `buildNearbyGymSpots returns user marker plus three surrounding gym and calisthenics spots`() {
        val spots = TipsAndGymSpotHelper.buildNearbyGymSpots(-6.208763, 106.845599)

        assertEquals(4, spots.size)
        assertTrue(spots.first().isUserLocation)
        assertEquals(3, spots.count { !it.isUserLocation })
        spots.drop(1).forEach { gym ->
            val latDiff = kotlin.math.abs(gym.latitude - (-6.208763))
            val lonDiff = kotlin.math.abs(gym.longitude - 106.845599)
            assertTrue(latDiff in 0.0005..0.01)
            assertTrue(lonDiff in 0.0005..0.01)
            assertTrue(gym.title.isNotBlank())
            assertTrue(gym.snippet.isNotBlank())
        }
    }
}
