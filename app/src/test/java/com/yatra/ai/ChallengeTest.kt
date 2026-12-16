package com.yatra.ai

import com.yatra.ai.data.remote.Request
import com.yatra.ai.local.*
import org.junit.Test
import java.io.File

class ChallengeTest {
    // Opt in explicitly. Never feed a reference rubric to the model.
    @Test fun exportChallengeInputs() {
        val out = File("build/cp7d")
        org.junit.Assume.assumeTrue(File(out, "export.enabled").isFile)
        val rows = File("../ai-lab/evaluations/cp7d-challenge.tsv").readLines().drop(1)
        check(rows.size == 18)
        for (row in rows) {
            val (id, _, _, question) = row.split('\t')
            check(id.matches(Regex("[a-z]+")))
            val notes = destinationsIn(question).map { it.note }
            val request = Request(question, null, false, emptyList())
            File(out, "$id.prompt").writeText(promptFor(request, notes))
        }
    }
}
