package org.example.project.data

actual interface ILocationService {
    actual suspend fun getCurrentLocation(): LocationData?
}