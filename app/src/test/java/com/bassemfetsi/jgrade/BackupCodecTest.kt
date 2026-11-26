package com.bassemfetsi.jgrade

import com.bassemfetsi.jgrade.domain.*
import org.junit.Assert.*
import org.junit.Test

class BackupCodecTest {
    private val data = BackupData(
        grades = mapOf("si.s1.algo" to mapOf(Component.CC to 12.25, Component.EXAM to 0.0)),
        overrides = mapOf("si.s1.elective" to SubjectOverride("Anglais \"B2\"", TeachingUnit.UET, Assessment.TD_EXAM)),
        settings = AppSettings(ThemeMode.DARK, 9.5, "ia.s2"),
        language = "ar",
    )
    private fun rejects(text: String) { assertThrows(BackupException::class.java) { BackupCodec.decode(text) } }

    @Test fun roundTrip() = assertEquals(data, BackupCodec.decode(BackupCodec.encode(data)))
    @Test fun rejectsGarbage() { rejects(""); rejects("[]"); rejects("{}"); rejects("hello") }
    @Test fun rejectsOutOfRange() = rejects(BackupCodec.encode(data).replace("12.25", "42"))
    @Test fun rejectsUnknownSubject() = rejects(BackupCodec.encode(data).replace("si.s1.algo", "si.s9.zzz"))
    @Test fun rejectsBadWeights() = rejects(BackupCodec.encode(data).replace("\"TD\":40", "\"TD\":10"))
    @Test fun rejectsNewerVersion() = rejects(BackupCodec.encode(data).replace("\"version\":1", "\"version\":2"))
}
