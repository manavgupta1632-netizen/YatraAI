package com.yatra.ai.data.repository

import com.yatra.ai.core.database.SavedTripDao
import com.yatra.ai.domain.model.SavedTrip
import com.yatra.ai.core.database.SavedTripEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class SavedTripsRepository @Inject constructor(private val dao: SavedTripDao) {
    suspend fun add(id: String, title: String, city: String) =
        dao.add(SavedTripEntity(id, title.trim(), city))

    suspend fun setCompleted(id: String, done: Boolean) = dao.setCompleted(id, done)

    val trips = dao.observeAll().map { rows ->
        rows.map { SavedTrip(it.id, it.title, it.destination, it.completed, it.itinerary) }
    }
}
