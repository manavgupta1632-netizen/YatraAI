package com.yatra.ai.local

import androidx.room.*

@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity
data class GuideNote(val place: String, val note: String)

@Dao
abstract class GuideDao {
    @Query("SELECT count(*) FROM GuideNote")
    abstract suspend fun count(): Int
    @Query("DELETE FROM GuideNote")
    abstract suspend fun clearNotes()
    @Insert abstract suspend fun add(rows: List<GuideNote>)
    @Query("SELECT * FROM GuideNote WHERE place MATCH :query LIMIT 3")
    abstract suspend fun find(query: String): List<GuideNote>

    @Transaction
    open suspend fun retrieve(text: String): List<GuideNote> {
        if (count() != seed.size) {
            clearNotes()
            add(seed)
        }
        val terms = searchTerms(text)
        return if (terms.isEmpty()) emptyList() else find(terms)
    }
}

@Database(entities = [GuideNote::class], version = 1)
abstract class GuideDatabase : RoomDatabase() {
    abstract fun notes(): GuideDao
}

internal const val guideReviewed = "16 Dec 2026"

internal data class Waterfall(val name: String, val nearbyTown: String)

internal data class DestinationGuide(
    val aliases: String,
    val region: String,
    val stops: List<String>,
    val advice: String,
    val source: String,
    val waterfall: Waterfall? = null
) {
    val name = aliases.substringBefore(' ')
    val keys = aliases.lowercase().split(' ')
    val note = GuideNote(aliases, "In $region. " + stops.joinToString(", ") + ". " + advice)
}

internal val catalogue = listOf(
    DestinationGuide("Puri पुरी", "Odisha", listOf("Puri Beach", "Jagannath temple area"),
        "Pair the Golden Beach seafront with the Jagannath temple area. Confirm entry rules locally.",
        "https://odishatourism.gov.in/en/destinations/puri"),
    DestinationGuide("Jaipur जयपुर", "Rajasthan", listOf("Hawa Mahal", "City Palace", "Amber Fort"),
        "Pair Hawa Mahal with City Palace in the old city. Allow a separate outing for Amber Fort.",
        "https://www.tourism.rajasthan.gov.in/jaipur.html"),
    DestinationGuide("Darjeeling दार्जिलिंग दार्जीलिंग", "West Bengal", listOf("Tea gardens", "Himalayan railway", "Tiger Hill"),
        "Check visibility before a Tiger Hill sunrise outing. Confirm railway availability locally.",
        "https://www.incredibleindia.gov.in/en/west-bengal/darjeeling"),
    DestinationGuide("Meghalaya Shillong Sohra Cherrapunji मेघालय शिलांग सोहरा चेरापूंजी", "Meghalaya", listOf("Shillong", "Sohra", "Nohkalikai Falls"),
        "Sohra is also called Cherrapunji. Nohkalikai Falls is near Sohra. Check road access before leaving Shillong.",
        "https://www.incredibleindia.gov.in/en/meghalaya/cherrapunjee/nohkalikai-falls",
        waterfall = Waterfall("Nohkalikai Falls", "Sohra")),
    DestinationGuide("Bhubaneswar भुवनेश्वर", "Odisha", listOf("Old Town", "Udayagiri caves", "Khandagiri caves"),
        "Group Udayagiri and Khandagiri caves together. Visit the Old Town temple district separately.",
        "https://odishatourism.gov.in/en/destinations/bhubaneswar"),
    DestinationGuide("Agra आगरा", "Uttar Pradesh", listOf("Taj Mahal", "Agra Fort"),
        "Allow separate visits for the Taj Mahal and Agra Fort. Confirm monument opening days before departure.",
        "https://agra.nic.in/tourist-places/"),
    DestinationGuide("Varanasi Banaras Benares Kashi वाराणसी बनारस काशी", "Uttar Pradesh", listOf("Ganga ghats", "Sarnath"),
        "Plan the riverfront ghats together. Leave time for a separate trip to Sarnath.",
        "https://varanasi.nic.in/tourist-places/"),
    DestinationGuide("Udaipur उदयपुर", "Rajasthan", listOf("City Palace", "Lake Pichola", "Bagore Ki Haveli"),
        "Combine the City Palace and Lake Pichola. Confirm performances at Bagore Ki Haveli locally.",
        "https://www.incredibleindia.gov.in/en/rajasthan/udaipur"),
    DestinationGuide("Mysuru Mysore मैसूर मैसूरु", "Karnataka", listOf("Mysore Palace", "Mysore Zoo", "Chamundi Hill"),
        "Allow time for both the palace and zoo. Plan Chamundi Hill as a separate outing.",
        "https://mysore.nic.in/en/tourism/"),
    DestinationGuide("Amritsar अमृतसर", "Punjab", listOf("Golden Temple", "Attari border"),
        "Allow time for the Golden Temple. Confirm visitor access before travelling to Attari near the Wagah border.",
        "https://amritsar.nic.in/tourist-places/")
)
internal val seed = catalogue.map { it.note }

internal fun guideFor(city: String) = catalogue.find { city.trim().lowercase() in it.keys }

internal fun destinationsIn(text: String): List<DestinationGuide> =
    Regex("[\\p{L}\\p{M}]+").findAll(text.lowercase())
        .mapNotNull { guideFor(it.value) }.distinct().toList()

internal fun searchTerms(text: String): String =
    destinationsIn(text).take(3).joinToString(" OR ") { "\"" + it.name.lowercase() + "\"" }
