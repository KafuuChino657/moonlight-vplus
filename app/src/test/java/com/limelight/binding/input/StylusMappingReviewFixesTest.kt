package com.limelight.binding.input

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StylusMappingReviewFixesTest {
    @Test
    fun canceledUpAndPointerUpAreRecognized() {
        assertTrue(isCanceledUpAction(StylusMotionActions.UP, STYLUS_MOTION_FLAG_CANCELED))
        assertTrue(isCanceledUpAction(StylusMotionActions.POINTER_UP, STYLUS_MOTION_FLAG_CANCELED))
        assertFalse(isCanceledUpAction(StylusMotionActions.MOVE, STYLUS_MOTION_FLAG_CANCELED))
        assertFalse(isCanceledUpAction(StylusMotionActions.CANCEL, STYLUS_MOTION_FLAG_CANCELED))
        assertFalse(isCanceledUpAction(StylusMotionActions.UP, 0))
        assertFalse(isCanceledUpAction(StylusMotionActions.POINTER_UP, 0))
    }

    @Test
    fun nativeTouchSendOutcomeDistinguishesUnsupportedFromTransientFailure() {
        assertEquals(StylusTouchSendOutcome.SENT, classifyTouchSendOutcome(0))
        assertEquals(
            StylusTouchSendOutcome.UNSUPPORTED,
            classifyTouchSendOutcome(STYLUS_LI_ERR_UNSUPPORTED)
        )
        assertEquals(StylusTouchSendOutcome.FAILED, classifyTouchSendOutcome(-1))
        assertEquals(StylusTouchSendOutcome.FAILED, classifyTouchSendOutcome(-2))
        assertEquals(StylusTouchSendOutcome.FAILED, classifyTouchSendOutcome(-5502))
    }

    @Test
    fun historySelectionIsAscendingAndSkipsNonMonotonicOrFutureSamples() {
        assertArrayEquals(
            intArrayOf(0, 1, 2),
            selectAscendingHistoryIndices(longArrayOf(100L, 110L, 120L), 130L)
        )
        // Non-monotonic history: skip 105 (<= 110) and 140 (>= current).
        assertArrayEquals(
            intArrayOf(0, 1, 3),
            selectAscendingHistoryIndices(longArrayOf(100L, 110L, 105L, 120L, 140L), 130L)
        )
        // Duplicate/equal timestamps are skipped; sample equal to current is not replayed.
        assertArrayEquals(
            intArrayOf(0, 2),
            selectAscendingHistoryIndices(longArrayOf(100L, 100L, 120L, 130L), 130L)
        )
        assertArrayEquals(intArrayOf(), selectAscendingHistoryIndices(longArrayOf(200L), 130L))
        assertArrayEquals(intArrayOf(), selectAscendingHistoryIndices(longArrayOf(), 130L))
    }

    @Test
    fun fallbackPulseIsPreemptedByNewContactAndClearedAfterPenUp() {
        val state = StylusFallbackTouchState()
        assertFalse(state.contactActive)
        assertFalse(state.hasPendingPulse())

        // Tap lifts -> contact ends but the 100 ms left-button pulse stays pending.
        state.onDown()
        assertTrue(state.contactActive)
        state.onUp(pulsePendingAfterUp = true)
        assertFalse(state.contactActive)
        assertTrue(state.hasPendingPulse())

        // A new contact preempts the pending pulse before it can release the next drag.
        state.onDown()
        assertTrue(state.contactActive)
        assertFalse(state.hasPendingPulse())

        // Pen up in the pulse window, then releaseAll/cancel: pulse must be tracked and cleared.
        state.onUp(pulsePendingAfterUp = true)
        assertTrue(state.hasPendingPulse())
        state.onCancel()
        assertFalse(state.hasPendingPulse())
        assertFalse(state.contactActive)

        // Active contact cancel also clears state.
        state.onDown()
        state.onCancel()
        assertFalse(state.contactActive)
        assertFalse(state.hasPendingPulse())
    }
}
