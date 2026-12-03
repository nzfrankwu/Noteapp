package com.nzfrankwu.noteapp.domain.ink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 3 Dec: a picture picked by a finger hold goes back to the tool in use once it's let go. */
class PicturePickTest {
    @Test
    fun aPickWithThePen_goesBackToThePen() {
        val before = PicturePick.remember(EditorTool.PEN_1, textMode = false, already = null)
        assertEquals(PicturePick.Before(EditorTool.PEN_1, false), PicturePick.restore(EditorTool.LASSO, before))
    }

    @Test
    fun textMode_comesBackToo() {
        val before = PicturePick.remember(EditorTool.HIGHLIGHTER, textMode = true, already = null)
        assertEquals(PicturePick.Before(EditorTool.HIGHLIGHTER, true), PicturePick.restore(EditorTool.LASSO, before))
    }

    @Test
    fun withTheLassoAlreadyChosen_itStaysTheLasso() {
        assertNull(PicturePick.remember(EditorTool.LASSO, textMode = false, already = null))
    }

    @Test
    fun aSecondPick_keepsTheFirstTool() {
        val first = PicturePick.remember(EditorTool.PEN_2, textMode = false, already = null)
        // The second picture is picked while the lasso is on (because of the first pick).
        assertEquals(first, PicturePick.remember(EditorTool.LASSO, textMode = false, already = first))
    }

    @Test
    fun anotherToolChosenMeanwhile_isKept() {
        val before = PicturePick.remember(EditorTool.PEN_1, textMode = false, already = null)
        assertNull(PicturePick.restore(EditorTool.ERASER, before))
    }
}
