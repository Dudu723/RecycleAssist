package com.dadu.recyclingassist

import android.app.Application
import com.dadu.recyclingassist.ui.utils.FirebaseDataInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class RecyclingAssistApplication : Application() {

    @Inject
    lateinit var firebaseDataInitializer: FirebaseDataInitializer

    override fun onCreate() {
        super.onCreate()

        // Check if we need to populate the database with initial data
        // This will only add data if the database is empty
        firebaseDataInitializer.checkAndPopulateSampleDataIfNeeded()

        // Add the 3 new stations (this will check if they exist first)
        firebaseDataInitializer.addNewStations()
    }
}