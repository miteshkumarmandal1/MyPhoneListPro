package com.mkm.myphonelistpro

import android.app.Application
import com.mkm.myphonelistpro.data.ContactDatabase
import com.mkm.myphonelistpro.data.ContactRepository
import com.mkm.myphonelistpro.data.SettingsDataStore
import com.mkm.myphonelistpro.utils.CallScreeningStore

class MyApp : Application() {

    // Global singletons
    lateinit var settingsDataStore: SettingsDataStore
    lateinit var callScreeningStore: CallScreeningStore
    lateinit var database: ContactDatabase
    lateinit var repository: ContactRepository

    override fun onCreate() {
        super.onCreate()

        // Initialize global app-level objects
        settingsDataStore = SettingsDataStore(applicationContext)
        callScreeningStore = CallScreeningStore(applicationContext)

        database = ContactDatabase.getDatabase(applicationContext)

        repository = ContactRepository(
            database.contactDao(),
            database.statusDao(),
            settingsDataStore
        )
    }
}
