package com.yatra.ai.local

import com.yatra.ai.data.remote.Request
import com.yatra.ai.shared.rupees

internal const val GUIDE_ANSWER_MARKER = "\n\nOffline guide · "
internal const val GUIDE_CONTEXT_MARKER = "\n\nOffline guide consulted · "

internal fun replyGuides(reply: String) = reply
    .substringAfterLast(GUIDE_ANSWER_MARKER, reply.substringAfterLast(GUIDE_CONTEXT_MARKER, ""))
    .split(", ").mapNotNull(::guideFor)

// Only handle complete first-turn requests. Extra constraints need the conversational engine.
internal fun guideAnswer(request: Request, notes: List<GuideNote>): String? {
    if (request.live || request.rankStops || request.turns.isNotEmpty()) return null
    val note = notes.singleOrNull() ?: return null
    val q = request.question.trim().trimEnd('.', '?', '।').lowercase().replace(Regex("\\s+"), " ")
    val guide = destinationsIn(q).singleOrNull()?.takeIf { it.note == note } ?: return null
    val city = guide.keys.joinToString("|", "(?:", ")", transform = Regex::escape)
    guide.waterfall?.let { (falls, town) ->
        if ("shillong" in q || "शिलांग" in q) return null
        when {
            Regex("(?:which|what) waterfalls? (?:can i (?:visit|see)|should i visit|is) (?:in|near) $city").matches(q) ->
                return "$falls is near $town. Check road access before leaving Shillong."
            Regex("$city (?:mein |ke paas )?(?:waterfalls?|jharna) (?:dekhne ke liye kahan (?:jaun|jau)|kahan hai|kaunsa hai)").matches(q) ->
                return "$falls, $town ke paas hai. Shillong se nikalne se pehle raaste ka haal pooch lena."
            Regex("(?:$city में )?$city (?:में|के पास) (?:किस झरने को देख सकते हैं|कौन सा झरना है|कौन सा झरना देखें)").matches(q) ->
                return "$falls सोहरा के पास है। शिलांग से निकलने से पहले रास्ते की स्थिति पूछ लें।"
        }
    }
    // A Meghalaya-wide plan would ignore a request limited to one town.
    if (guide.name == "Meghalaya" && !q.contains("meghalaya") && !q.contains("मेघालय")) return null
    val amount = """(?:₹|inr|rs\.?)\s*([1-9]\d{0,6}|[1-9]\d?(?:,\d\d)?,\d{3})"""
    val en = """(?:please )?(?:suggest|plan|create|give me) (?:a )?(one|two|three|[123])[- ]days? (?:veg|vegetarian) (?:itinerary|trip|plan) (?:for|in|to) $city (?:under|within|with a budget of) $amount"""
    val hi = """$city (?:में|के लिए) (एक|दो|तीन|[123]) दिन का शाकाहारी (?:प्लान|यात्रा कार्यक्रम) $amount (?:में|के अंदर) (?:बताओ|बनाओ|बताइए)"""
    val mixed = """$city (?:mein|ke liye) (ek|do|teen|[123]) din ka (?:veg|vegetarian) (?:plan|trip) $amount (?:mein|ke andar) (?:batao|banao)"""
    val (language, match) = listOf("en" to en, "hi" to hi, "mixed" to mixed).firstNotNullOfOrNull { (lang, pattern) ->
        Regex(pattern).matchEntire(q)?.let { lang to it }
    } ?: return null
    val (duration, total) = match.destructured
    val days = when (duration) {
        "one", "एक", "ek" -> 1
        "two", "दो", "do" -> 2
        "three", "तीन", "teen" -> 3
        else -> duration.toInt()
    }
    val budget = total.replace(",", "").toIntOrNull() ?: return null
    if (days > guide.stops.size || budget !in days..9_999_999) return null
    val daily = rupees(budget / days)
    val cap = rupees(budget)
    val (day, advice) = when (language) {
        "hi" -> "दिन" to
            "कुल $cap में रोज़ की सीमा $daily रखें। पहले आने-जाने और ठहरने का खर्च जाँच लें। अपनी पसंद का खाना चुनें और पूछें कि क्या वह पूरी तरह शाकाहारी है।"
        "mixed" -> "Din" to
            "Total $cap mein roz ki limit $daily rakho. Pehle travel aur stay ka kharcha check kar lo. Apni pasand ki dish ke liye pooch lo ki woh poori tarah veg hai ya nahi."
        else -> "Day" to
            "Aim for up to $daily a day from your $cap total. Check travel and lodging costs first. Pick a dish you like and ask if it’s fully vegetarian."
    }
    return guide.stops.take(days).mapIndexed { i, stop -> "$day " + (i + 1) + " · $stop" }
        .joinToString("\n") + "\n\n" + advice
}
