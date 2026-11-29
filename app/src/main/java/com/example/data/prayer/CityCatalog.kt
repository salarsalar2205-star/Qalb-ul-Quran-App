package com.example.data.prayer

object CityCatalog {
    val cities: List<CityLocation> = listOf(
        CityLocation("makkah", "Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("madinah", "Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityLocation("riyadh", "Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("dubai", "Dubai", "United Arab Emirates", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("doha", "Doha", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("istanbul", "Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("cairo", "Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("amman", "Amman", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("jerusalem", "Jerusalem", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("casablanca", "Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("karachi", "Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("lahore", "Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityLocation("islamabad", "Islamabad", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CityLocation("peshawar", "Peshawar", "Pakistan", 34.0151, 71.5249, "Asia/Karachi"),
        CityLocation("kabul", "Kabul", "Afghanistan", 34.5553, 69.2075, "Asia/Kabul"),
        CityLocation("dhaka", "Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityLocation("delhi", "New Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityLocation("mumbai", "Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityLocation("kualalumpur", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("jakarta", "Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        CityLocation("london", "London", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
        CityLocation("paris", "Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("berlin", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("madrid", "Madrid", "Spain", 40.4168, -3.7038, "Europe/Madrid"),
        CityLocation("newyork", "New York", "United States", 40.7128, -74.0060, "America/New_York"),
        CityLocation("chicago", "Chicago", "United States", 41.8781, -87.6298, "America/Chicago"),
        CityLocation("houston", "Houston", "United States", 29.7604, -95.3698, "America/Chicago"),
        CityLocation("losangeles", "Los Angeles", "United States", 34.0522, -118.2437, "America/Los_Angeles"),
        CityLocation("toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("vancouver", "Vancouver", "Canada", 49.2827, -123.1207, "America/Vancouver"),
        CityLocation("sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityLocation("melbourne", "Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        CityLocation("tokyo", "Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
        CityLocation("capetown", "Cape Town", "South Africa", -33.9249, 18.4241, "Africa/Johannesburg"),
        CityLocation("lagos", "Lagos", "Nigeria", 6.5244, 3.3792, "Africa/Lagos")
    )

    val popularQuickCities: List<CityLocation> by lazy {
        listOf(
            "makkah", "madinah", "islamabad", "peshawar", "karachi",
            "lahore", "dubai", "riyadh", "london", "newyork"
        ).map { findById(it) }
    }

    val commonTimezones: List<String> = listOf(
        "Asia/Riyadh",
        "Asia/Dubai",
        "Asia/Karachi",
        "Asia/Kabul",
        "Asia/Dhaka",
        "Asia/Kolkata",
        "Asia/Kuala_Lumpur",
        "Asia/Jakarta",
        "Asia/Tokyo",
        "Europe/Istanbul",
        "Europe/London",
        "Europe/Paris",
        "Europe/Berlin",
        "Africa/Cairo",
        "America/New_York",
        "America/Chicago",
        "America/Los_Angeles",
        "America/Toronto",
        "Australia/Sydney"
    )

    fun findById(id: String): CityLocation {
        return cities.find { it.id == id } ?: cities.first()
    }

    fun findNearestCity(latitude: Double, longitude: Double): Pair<CityLocation, Double> {
        if (!latitude.isFinite() || !longitude.isFinite()) {
            return cities.first() to 0.0
        }
        val safeLat = latitude.coerceIn(-90.0, 90.0)
        val safeLon = longitude.coerceIn(-180.0, 180.0)
        var bestCity = cities.first()
        var bestDistanceKm = Double.MAX_VALUE
        for (city in cities) {
            val dLat = Math.toRadians(city.latitude - safeLat)
            val dLon = Math.toRadians(city.longitude - safeLon)
            val a = (kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
                kotlin.math.cos(Math.toRadians(safeLat)) *
                kotlin.math.cos(Math.toRadians(city.latitude)) *
                kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)).coerceIn(0.0, 1.0)
            val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1.0 - a))
            val distanceKm = 6371.0 * c
            if (distanceKm < bestDistanceKm) {
                bestDistanceKm = distanceKm
                bestCity = city
            }
        }
        return bestCity to bestDistanceKm
    }
}
