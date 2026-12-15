package com.yatra.ai

import com.yatra.ai.ui.*
import com.yatra.ai.ui.screens.revise
import org.junit.Test

class PlannerTest {
    private val base = starter("Puri", 2000, 2)

    @Test fun budgetAndRevisions() {
        check(base.total == 2200 && base.balance == -200)
        val longer = checkNotNull(revise(base, "Make it 3 days under ₹6,000"))
        check(longer.total == 3800 && longer.balance == 2200)
        check(revise(longer, "2 days budget ₹2000") == base)
        check(revise(base, "10 days") == null)
        check(revise(base, "budget 0") == null)
        check(revise(base, "under 7k")?.budget == 7000)
    }

    @Test fun validatesModelAndKeepsLocalCosts() {
        check(parseSuggestion("B,A", base).days.first().first().activity == "Jagannath temple area")
        check(runCatching { parseSuggestion("B,B", base) }.isFailure)
        val result = parseSuggestion("""[["Jagannath temple area"],["Puri Beach"]]""", base)
        check(result.total == base.total && result.days.first().first().activity == "Jagannath temple area")
        for (bad in listOf("[]", "text", """[["Puri Beach"],["Puri Beach"]]""",
            """[["Puri Beach"],["Fake resort"]]""", """[["Puri Beach"],[]]""")) {
            check(runCatching { parseSuggestion(bad, base) }.isFailure)
        }
    }

    @Test fun planRoundTripAndBounds() {
        check(RoutePlan.decode(base.encode()) == base)
        check(runCatching { base.copy(days = listOf(listOf(Stop("Bus", -1)))).encode() }.isFailure)
        check(runCatching { RoutePlan.decode("{}") }.isFailure)
        check(runCatching { starter("", 500, 1) }.isFailure)
    }
}
