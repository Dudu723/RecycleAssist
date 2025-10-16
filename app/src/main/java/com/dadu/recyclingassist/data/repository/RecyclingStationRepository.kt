package com.dadu.recyclingassist.data.repository

import com.dadu.recyclingassist.domain.model.RecyclingStation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecyclingStationRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val stationCollection = firestore.collection("recycling_stations")

    fun getAllStations(): Flow<List<RecyclingStation>> = callbackFlow {
        val subscription = stationCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                // Handle error
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val stations = snapshot.documents.mapNotNull { document ->
                    val id = document.id
                    val name = document.getString("name") ?: return@mapNotNull null
                    val description = document.getString("description") ?: ""
                    val geoPoint = document.getGeoPoint("location")
                    val location = if (geoPoint != null) {
                        LatLng(geoPoint.latitude, geoPoint.longitude)
                    } else {
                        return@mapNotNull null
                    }

                    @Suppress("UNCHECKED_CAST")
                    val materialsAccepted = document.get("materialsAccepted") as? List<String> ?: listOf()
                    val openingHours = document.getString("openingHours")
                    val isOpen24Hours = document.getBoolean("isOpen24Hours") ?: false
                    val contactInfo = document.getString("contactInfo")
                    val imageUrl = document.getString("imageUrl")

                    RecyclingStation(
                        id = id,
                        name = name,
                        description = description,
                        location = location,
                        materialsAccepted = materialsAccepted,
                        openingHours = openingHours,
                        isOpen24Hours = isOpen24Hours,
                        contactInfo = contactInfo,
                        imageUrl = imageUrl
                    )
                }

                trySend(stations)
            }
        }

        awaitClose { subscription.remove() }
    }

    fun getStationsByMaterial(material: String): Flow<List<RecyclingStation>> = callbackFlow {
        val subscription = stationCollection
            .whereArrayContains("materialsAccepted", material)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Handle error
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val stations = snapshot.documents.mapNotNull { document ->
                        val id = document.id
                        val name = document.getString("name") ?: return@mapNotNull null
                        val description = document.getString("description") ?: ""
                        val geoPoint = document.getGeoPoint("location")
                        val location = if (geoPoint != null) {
                            LatLng(geoPoint.latitude, geoPoint.longitude)
                        } else {
                            return@mapNotNull null
                        }

                        @Suppress("UNCHECKED_CAST")
                        val materialsAccepted = document.get("materialsAccepted") as? List<String> ?: listOf()
                        val openingHours = document.getString("openingHours")
                        val isOpen24Hours = document.getBoolean("isOpen24Hours") ?: false
                        val contactInfo = document.getString("contactInfo")
                        val imageUrl = document.getString("imageUrl")

                        RecyclingStation(
                            id = id,
                            name = name,
                            description = description,
                            location = location,
                            materialsAccepted = materialsAccepted,
                            openingHours = openingHours,
                            isOpen24Hours = isOpen24Hours,
                            contactInfo = contactInfo,
                            imageUrl = imageUrl
                        )
                    }

                    trySend(stations)
                }
            }

        awaitClose { subscription.remove() }
    }

    suspend fun addStation(station: RecyclingStation) {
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

        stationCollection.add(stationData).await()
    }

    suspend fun deleteStation(stationId: String) {
        stationCollection.document(stationId).delete().await()
    }
}