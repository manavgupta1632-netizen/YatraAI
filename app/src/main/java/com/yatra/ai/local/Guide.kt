package com.yatra.ai.local

import androidx.room.*

@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity
data class GuideNote(val place: String, val note: String)

@Dao
abstract class GuideDao {
    @Query("SELECT count(*) FROM GuideNote")
    abstract suspend fun count(): Int
    @Insert abstract suspend fun add(rows: List<GuideNote>)
    @Query("SELECT * FROM GuideNote WHERE GuideNote MATCH :query LIMIT 3")
    abstract suspend fun find(query: String): List<GuideNote>

    @Transaction
    open suspend fun retrieve(text: String): List<GuideNote> {
        if (count() == 0) add(seed)
        val terms = searchTerms(text)
        return if (terms.isEmpty()) emptyList() else find(terms)
    }
}

@Database(entities = [GuideNote::class], version = 1)
abstract class GuideDatabase : RoomDatabase() {
    abstract fun notes(): GuideDao
}

internal val seed = listOf(
    GuideNote("Puri पुरी", "In Odisha. Pair the beach with a visit to the Jagannath temple area. Check entry rules locally."),
    GuideNote("Jaipur जयपुर", "In Rajasthan. Group Hawa Mahal and City Palace in the old city. Allow a separate outing for Amber Fort."),
    GuideNote("Darjeeling दार्जिलिंग", "In West Bengal. Consider tea gardens and the Himalayan railway. Mountain visibility varies."),
    GuideNote("Meghalaya Shillong Sohra Cherrapunji मेघालय", "Shillong is a useful base. Sohra is also called Cherrapunji. Nohkalikai Falls is near Sohra. Confirm weather and road access locally."),
    GuideNote("Bhubaneswar भुवनेश्वर", "In Odisha. Consider the Old Town temple district and the Udayagiri and Khandagiri caves.")
)
internal fun searchTerms(text: String): String {
    val words = Regex("[\\p{L}\\p{M}]+").findAll(text.lowercase()).map { it.value }.toSet()
    return seed.flatMap { it.place.lowercase().split(' ') }.filter { it in words }
        .joinToString(" OR ") { "\"$it\"" }
}
