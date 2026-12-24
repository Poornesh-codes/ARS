package com.ars.activityrecognition

import android.app.Application
import com.ars.activityrecognition.data.local.ArsDatabase
import com.ars.activityrecognition.data.local.SessionRepository

class ArsApplication : Application() {
    val database by lazy { ArsDatabase.getInstance(this) }
    val repository by lazy { SessionRepository(database.arsDao()) }
}
