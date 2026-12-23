package com.atole.wallet.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseTest {
    @Test fun comparesVersionsByNumber() {
        assertTrue(isNewer("1.1.0", "1.0.0"))
        assertTrue(isNewer("v1.10", "1.9.3"))
        assertFalse(isNewer("1.0.0", "1.0.0"))
        assertFalse(isNewer("1.0", "1.0.0"))
        assertFalse(isNewer("1.0.0", "1.1.0"))
    }

    @Test fun parsesReleaseNotes() = assertEquals(
        listOf(
            Note(NoteKind.HEADING, "Wallet 1.0"),
            Note(NoteKind.TEXT, "Primera **versión**."),
            Note(NoteKind.BULLET, "Tarjetas"),
            Note(NoteKind.HEADING, "Importante"),
        ),
        parseNotes("**Wallet 1.0**\r\n\r\nPrimera **versión**.\r\n- Tarjetas\r\n## Importante\r\n"),
    )
}
