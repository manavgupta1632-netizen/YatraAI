package com.yatra.ai

import com.yatra.ai.local.*
import org.junit.*
import java.io.IOException

class TransferPolicyTest {
    @Test fun resumeRequiresExactRange() {
        check(transferOffset(206, "bytes 5-9/10", 5, 10) == 5L)
        for (bad in listOf(null, "bytes 4-9/10", "bytes 5-9/11", "bytes 5-7/10")) {
            check(runCatching { transferOffset(206, bad, 5, 10) }.exceptionOrNull() is IOException)
        }
        check(runCatching { transferOffset(416, null, 5, 10) }.isFailure)
    }
    @Test fun fullResponseRestarts() { check(transferOffset(200, null, 5, 10) == 0L) }
    @Test fun preserveFreeSpace() {
        checkSpace(100000005, 5)
        check(runCatching { checkSpace(100000004, 5) }.isFailure)
    }
}
