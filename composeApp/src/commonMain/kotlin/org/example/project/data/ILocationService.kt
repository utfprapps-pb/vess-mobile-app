package org.example.project.data

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String?
)

interface ILocationService {
    suspend fun getCurrentLocation(): LocationData?
}