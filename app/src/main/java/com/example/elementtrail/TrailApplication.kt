package com.example.elementtrail

import android.app.Application
import androidx.room.Room
import com.example.elementtrail.data.PubChemSource
import com.example.elementtrail.data.StudyRepository
import com.example.elementtrail.data.TrailDatabase

class TrailApplication : Application() {
    val repository by lazy {
        val db = Room.databaseBuilder(this, TrailDatabase::class.java, "element-trail.db").build()
        StudyRepository(db, PubChemSource())
    }
}
