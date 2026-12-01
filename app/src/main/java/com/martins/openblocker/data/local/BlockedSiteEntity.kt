package com.martins.openblocker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_sites")
data class BlockedSiteEntity(
    @PrimaryKey val domain: String
)