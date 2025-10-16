package com.dadu.recyclingassist.ui.utils

import com.dadu.recyclingassist.domain.model.RecyclingStation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataInitializer @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val stationCollection = firestore.collection("recycling_stations")

    fun checkAndPopulateSampleDataIfNeeded() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val snapshot = stationCollection.limit(1).get().await()
                if (snapshot.isEmpty) {
                    populateSampleData()
                }
            } catch (e: Exception) {
                // Handle error silently or log it
                println("Error checking for existing data: ${e.message}")
            }
        }
    }

    // NEW METHOD: Add specific new stations
    fun addNewStations() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                addNewStationsData()
            } catch (e: Exception) {
                println("Error adding new stations: ${e.message}")
            }
        }
    }

    private suspend fun populateSampleData() {
        val sampleStations = listOf(
            RecyclingStation(
                id = "station_1",
                name = "EcoCenter Cluj",
                description = "Main recycling center with comprehensive facilities",
                location = LatLng(46.7712, 23.6236), // Cluj-Napoca center
                materialsAccepted = listOf("plastic", "metal", "paper", "glass", "cardboard"),
                openingHours = "Mon-Fri: 8:00-18:00, Sat: 9:00-14:00",
                isOpen24Hours = false,
                contactInfo = "Tel: +40 264 123 456",
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_2",
                name = "Green Point Manastur",
                description = "Neighborhood recycling point",
                location = LatLng(46.7854, 23.5686), // Manastur district
                materialsAccepted = listOf("plastic", "paper", "glass"),
                openingHours = "24/7",
                isOpen24Hours = true,
                contactInfo = null,
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_3",
                name = "Recycling Hub Gheorgheni",
                description = "Modern recycling facility with metal processing",
                location = LatLng(46.7906, 23.6085), // Gheorgheni district
                materialsAccepted = listOf("metal", "cardboard", "plastic"),
                openingHours = "Mon-Sat: 7:00-19:00",
                isOpen24Hours = false,
                contactInfo = "Tel: +40 264 789 012",
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_4",
                name = "Paper Collection Point",
                description = "Specialized paper and cardboard collection",
                location = LatLng(46.7588, 23.6159), // Centru district
                materialsAccepted = listOf("paper", "cardboard"),
                openingHours = "Mon-Fri: 9:00-17:00",
                isOpen24Hours = false,
                contactInfo = "Tel: +40 264 345 678",
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_5",
                name = "Glass Recycling Floresti",
                description = "Glass collection point",
                location = LatLng(46.7893, 23.5234), // Floresti area
                materialsAccepted = listOf("glass"),
                openingHours = "Tue-Sun: 10:00-16:00",
                isOpen24Hours = false,
                contactInfo = null,
                imageUrl = null
            )
        )

        for (station in sampleStations) {
            try {
                val stationData = hashMapOf(
                    "name" to station.name,
                    "description" to station.description,
                    "location" to GeoPoint(station.location.latitude, station.location.longitude),
                    "materialsAccepted" to station.materialsAccepted,
                    "openingHours" to station.openingHours,
                    "isOpen24Hours" to station.isOpen24Hours,
                    "contactInfo" to station.contactInfo,
                    "imageUrl" to station.imageUrl
                )

                stationCollection.document(station.id).set(stationData).await()
                println("Added station: ${station.name}")
            } catch (e: Exception) {
                println("Error adding station ${station.name}: ${e.message}")
            }
        }
    }

    private suspend fun addNewStationsData() {
        val newStations = listOf(
            RecyclingStation(
                id = "station_6",
                name = "FSEGA Eco Station",
                description = "University recycling point for students and faculty. Eco-friendly campus initiative.",
                location = LatLng(46.7732, 23.5908), // Near FSEGA Cluj
                materialsAccepted = listOf("paper", "plastic", "cardboard", "metal"),
                openingHours = "Mon-Fri: 7:30-20:00, Weekend: 10:00-18:00",
                isOpen24Hours = false,
                contactInfo = "FSEGA Verde: +40 264 418 652",
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_7",
                name = "Iulius Mall Collection Hub",
                description = "Shopping center recycling facility. Convenient location for shoppers.",
                location = LatLng(46.7714, 23.6058), // Near Iulius Mall Cluj
                materialsAccepted = listOf("plastic", "glass", "paper", "cardboard"),
                openingHours = "Daily: 10:00-22:00",
                isOpen24Hours = false,
                contactInfo = "Iulius Mall Info: +40 264 264 264",
                imageUrl = null
            ),
            RecyclingStation(
                id = "station_8",
                name = "Marasti Eco Point",
                description = "Residential area recycling center serving the Marasti neighborhood.",
                location = LatLng(46.7650, 23.5980), // Marasti district
                materialsAccepted = listOf("plastic", "metal", "paper", "glass", "cardboard"),
                openingHours = "Mon-Sat: 8:00-17:00, Sun: 9:00-15:00",
                isOpen24Hours = false,
                contactInfo = "Marasti Verde: +40 264 555 123",
                imageUrl = null
            )
        )

        for (station in newStations) {
            try {
                // Check if station already exists
                val existingDoc = stationCollection.document(station.id).get().await()
                if (!existingDoc.exists()) {
                    val stationData = hashMapOf(
                        "name" to station.name,
                        "description" to station.description,
                        "location" to GeoPoint(station.location.latitude, station.location.longitude),
                        "materialsAccepted" to station.materialsAccepted,
                        "openingHours" to station.openingHours,
                        "isOpen24Hours" to station.isOpen24Hours,
                        "contactInfo" to station.contactInfo,
                        "imageUrl" to station.imageUrl
                    )

                    stationCollection.document(station.id).set(stationData).await()
                    println("Added NEW station: ${station.name}")
                } else {
                    println("Station ${station.name} already exists, skipping...")
                }
            } catch (e: Exception) {
                println("Error adding new station ${station.name}: ${e.message}")
            }
        }
    }
}