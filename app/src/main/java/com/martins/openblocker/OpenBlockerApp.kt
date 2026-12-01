package com.martins.openblocker

import android.app.Application
import androidx.room.Room
import com.martins.openblocker.data.local.AppDatabase
import com.martins.openblocker.data.prefs.SettingsDataStore
import com.martins.openblocker.data.repository.BlockListRepository

class OpenBlockerApp : Application() {

    private val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "openblocker.db").build()
    }

    val repository by lazy { BlockListRepository(database.blockedSiteDao()) }

    val settings by lazy { SettingsDataStore(this) }
}