package com.example.fitpulsearena

/**
 * Model DTO JSONPlaceholder untuk daftar pelatih (Praktek_8: User).
 */
data class CoachUser(
    val id: Int,
    val name: String,
    val username: String,
    val email: String
)

/**
 * Model DTO JSONPlaceholder untuk tips & catatan latihan (Praktek_8 & Praktek_9: Post).
 */
data class TrainingTipPost(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)

/**
 * Payload body untuk request POST /posts (Praktek_8: PostBaru).
 */
data class NewTrainingTipRequest(
    val title: String,
    val body: String,
    val userId: Int
)

/**
 * Informasi pin lokasi pada layar Nearby Gym & Spot Finder (Praktek_11).
 */
data class GymSpotMarkerInfo(
    val title: String,
    val snippet: String,
    val latitude: Double,
    val longitude: Double,
    val isUserLocation: Boolean
)

/**
 * Helper murni untuk validasi catatan baru, pemformatan label pelatih,
 * dan pembangkitan koordinat spot latihan di sekitar posisi GPS pengguna.
 */
object TipsAndGymSpotHelper {

    const val DEFAULT_FALLBACK_LAT = -6.200000
    const val DEFAULT_FALLBACK_LON = 106.816666

    fun validateNewTip(
        title: String,
        body: String,
        userId: Int = 1
    ): NewTrainingTipRequest? {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return null
        val cleanBody = body.trim().ifEmpty {
            "Catatan pribadi latihan dari FitPulse Arena."
        }
        return NewTrainingTipRequest(
            title = cleanTitle,
            body = cleanBody,
            userId = userId
        )
    }

    fun formatCoachDisplayLabel(coach: CoachUser): String =
        "Coach ${coach.name} (@${coach.username})"

    fun buildNearbyGymSpots(
        userLat: Double,
        userLon: Double
    ): List<GymSpotMarkerInfo> = listOf(
        GymSpotMarkerInfo(
            title = "Lokasi Saya",
            snippet = "Posisi GPS perangkat saat ini",
            latitude = userLat,
            longitude = userLon,
            isUserLocation = true
        ),
        GymSpotMarkerInfo(
            title = "FitPulse Strength Club",
            snippet = "Barbell, squat rack & dumbbell lengkap",
            latitude = userLat + 0.0024,
            longitude = userLon + 0.0018,
            isUserLocation = false
        ),
        GymSpotMarkerInfo(
            title = "Taman Kalistenik & Pull-Up Spot",
            snippet = "Area bodyweight outdoor & lari interval",
            latitude = userLat - 0.0019,
            longitude = userLon + 0.0026,
            isUserLocation = false
        ),
        GymSpotMarkerInfo(
            title = "Arena Conditioning Studio",
            snippet = "Kettlebell, turf sled & zona mobilitas",
            latitude = userLat + 0.0015,
            longitude = userLon - 0.0028,
            isUserLocation = false
        )
    )
}
