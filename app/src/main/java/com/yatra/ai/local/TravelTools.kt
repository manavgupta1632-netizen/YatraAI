package com.yatra.ai.local

import com.yatra.ai.data.remote.Request
import com.yatra.ai.shared.rupees

private const val MONEY = """(?:₹|inr\s*|rs\.?\s*)\s*([1-9][0-9]{0,6}|[1-9][0-9]?(?:,[0-9]{2})?,[0-9]{3})"""
private const val PEOPLE = """([1-9][0-9]?)"""
private fun String.amount() = replace(",", "").toInt()

private enum class Language { EN, HI, MIXED }

private data class Split(val language: Language, val pattern: Regex, val plusSpeaker: Boolean = false)

// Only accept a single total, an explicit group and an equal-share request.
private const val FARE = """(?:(?:[\p{L}\p{M}]+ ){1,4}(?:ki |ka )?)?(?:cab|taxi|auto|room|hotel|bill) ka total $MONEY hai[.,] """
private const val SHARE = """ (?:dost|friends|log) hain[.,] (?:equal split (?:mein|me) (?:mera|har ek ka) kitna|equally split karo|equal split karo)"""

private val splits = listOf(
    Split(Language.MIXED, Regex("""${FARE}mere saath $PEOPLE$SHARE"""), true),
    Split(Language.MIXED, Regex("""${FARE}hum $PEOPLE$SHARE""")),
    Split(Language.EN, Regex("""(?:please )?split $MONEY (?:equally )?(?:among|between|for) $PEOPLE (?:people|travellers|friends)(?: equally)?""")),
    Split(Language.EN, Regex("""split $MONEY (?:between|among) (?:me|myself) and $PEOPLE (?:friends|others)"""), true),
    Split(Language.HI, Regex("""$MONEY (?:को )?$PEOPLE (?:लोगों|दोस्तों) में (?:बराबर )?(?:बाँटो|बांटो|बाँटें|बांटें)""")),
    Split(Language.MIXED, Regex("""$MONEY (?:ko )?$PEOPLE (?:logon|doston|logo|log) (?:me|mein) (?:equal |equally )?(?:split karo|baanto)""")),
    Split(Language.MIXED, Regex("""$MONEY (?:ko )?mere aur $PEOPLE doston (?:me|mein) (?:equal )?split karo"""), true)
)

private fun splitCost(total: Int, people: Int, language: Language): String {
    val share = rupees(total / people)
    val extra = total % people
    val prefix = rupees(total) + " ÷ $people"
    if (extra == 0) return when (language) {
        Language.EN -> "$prefix = $share each."
        Language.HI -> "$prefix = $share प्रति व्यक्ति।"
        Language.MIXED -> "$prefix = $share per person."
    }
    val lower = people - extra
    val higher = rupees(total / people + 1)
    return when (language) {
        Language.EN -> "$prefix · Whole-rupee split\n$lower × $share + $extra × $higher = " + rupees(total)
        Language.HI -> "$prefix · पूरे रुपयों में बँटवारा\n$lower × $share + $extra × $higher = " + rupees(total)
        Language.MIXED -> "$prefix · Poore rupaye mein split\n$lower × $share + $extra × $higher = " + rupees(total)
    }
}

private val quotes = listOf(
    Language.EN to Regex("""(?:we're|we are) a group of $PEOPLE(?: in [\p{L} ]+)?[.] our guide quoted $MONEY each[.] can we keep the total within $MONEY"""),
    Language.HI to Regex("""(?:[\p{L}\p{M} ]+ में )?हम $PEOPLE लोग हैं। गाइड ने हर व्यक्ति के $MONEY माँगे हैं। क्या $MONEY में काम चल जाएगा"""),
    Language.MIXED to Regex("""(?:[\p{L} ]+ mein )?hum $PEOPLE log hain[.] guide ka charge $MONEY per person hai[.] budget $MONEY hai[.] fit hoga"""),
    Language.EN to Regex("""$PEOPLE (?:people|travellers|tickets) (?:at|for) $MONEY each[,.]? (?:budget|limit) $MONEY"""),
    Language.HI to Regex("""$PEOPLE (?:लोग|टिकट)[, ]+$MONEY (?:प्रति व्यक्ति|प्रति टिकट)[, ]+बजट $MONEY"""),
    Language.MIXED to Regex("""$PEOPLE (?:log|tickets)[, ]+$MONEY (?:each|per person)[, ]+budget $MONEY""")
)

private fun compareQuote(count: Int, rate: Int, cap: Int, language: Language): String {
    val total = count * rate // At most 99 × 9,999,999.
    val gap = rupees(kotlin.math.abs(cap - total))
    val replies = when (language) {
        Language.EN -> listOf("$gap over budget.", "That uses the entire budget.", "$gap left.")
        Language.HI -> listOf("बजट से $gap ज़्यादा हैं।", "पूरा बजट लग जाएगा।", "$gap बचेंगे।")
        Language.MIXED -> listOf("Budget se $gap zyada hai.", "Poora budget lag jayega.", "$gap bachenge.")
    }
    return "$count × " + rupees(rate) + " = " + rupees(total) + ". " + replies[cap.compareTo(total) + 1]
}

private val current = Regex("""\b(?:now|today|currently|live|tonight|abhi|aaj)\b|अभी|आज""")
private val status = Regex("""\b(?:queue|wait time|delays?|availability|available|open|closed|cancelled|running|khula|band|bheed)\b|कतार|भीड़|खुला|बंद|उपलब्ध""")
private val inquiry = Regex("""^(?:is|are|how long|how busy|what is|what's|kya|क्या|कितनी)\s|(?:hai|hain|है|हैं)$""")
private val mixed = Regex("""\b(?:aaj|abhi|hai|hain|kya|kitni)\b""")

internal fun travelToolAnswer(request: Request): String? {
    if (request.live || request.rankStops || request.turns.isNotEmpty()) return null
    val q = request.question.lowercase().trim().trimEnd('.', '?', '।').replace(Regex("\\s+"), " ")
    for (rule in splits) {
        val (total, number) = rule.pattern.matchEntire(q)?.destructured ?: continue
        return splitCost(total.amount(), number.toInt() + if (rule.plusSpeaker) 1 else 0, rule.language)
    }
    for ((language, pattern) in quotes) {
        val (count, rate, cap) = pattern.matchEntire(q)?.destructured ?: continue
        return compareQuote(count.toInt(), rate.amount(), cap.amount(), language)
    }
    if (current.containsMatchIn(q) && status.containsMatchIn(q) && inquiry.containsMatchIn(q)) {
        return when {
            q.any { it in '\u0900'..'\u097f' } -> "मैं ऑफ़लाइन हूँ। अभी की स्थिति की पुष्टि नहीं कर सकता। निकलने से पहले वहाँ के स्टाफ़ से पूछ लें या आधिकारिक सूचना देख लें।"
            mixed.containsMatchIn(q) -> "Main offline hoon, abhi ka status confirm nahi kar sakta. Nikalne se pehle staff se pooch lo ya official update dekh lo."
            else -> "I’m offline and can’t confirm the current status. Check with staff or the operator’s latest notice before leaving."
        }
    }
    return null
}
