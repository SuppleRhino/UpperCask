package com.supplerhino.uppercask.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Base64

class BackupCodecTest {

    private val log = WhiskeyLog(
        id = "log-1",
        labelPhoto = "photo-abc.jpg",
        brand = "Lagavulin",
        name = "16 Year Old",
        ageYears = 16,
        type = WhiskeyType.SINGLE_MALT,
        country = "Scotland",
        region = "Islay",
        priceAmount = 82.5,
        priceMode = PriceMode.PER_BOTTLE,
        colour = 58,
        legs = 64,
        noseTags = listOf("Peat", "Brine", "Vanilla"),
        flavourTags = listOf("Smoke", "Dried Fruit", "Honey"),
        rating = 8.7,
        abv = 43.0,
        caskTypes = listOf("Bourbon", "Sherry"),
        notes = "Sea spray and bonfire.",
        isFavorite = true,
        createdAt = 1_700_000_000_000,
        updatedAt = 1_700_000_100_000,
    )

    private val photoBase64: String = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3, 4, 5, 6, 7))
    private val data = AppData(
        logs = listOf(log),
        settings = UserSettings(tasterName = "Dean", currency = "GBP", theme = ThemeMode.DARK),
    )

    @Test
    fun backupRoundTripKeepsLogsPhotosAndSettings() {
        val text = BackupCodec.encodeBackup(
            data = data,
            photos = mapOf("photo-abc.jpg" to photoBase64),
            exportedAt = "2026-12-27T10:00:00Z",
        )
        val decoded = BackupCodec.decodeBackup(text)

        assertEquals("uppercask", decoded.app)
        assertEquals(2, decoded.formatVersion)
        assertEquals("2026-12-27T10:00:00Z", decoded.exportedAt)
        assertEquals(data, decoded.data)
        assertEquals(mapOf("photo-abc.jpg" to photoBase64), decoded.photos)
    }

    @Test
    fun emptyBackupIsValid() {
        val text = BackupCodec.encodeBackup(AppData(), exportedAt = "2026-12-27T10:00:00Z")
        val decoded = BackupCodec.decodeBackup(text)
        assertTrue(decoded.data.logs.isEmpty())
        assertTrue(decoded.photos.isEmpty())
    }

    @Test
    fun defaultFileNameUsesTheAppName() {
        assertEquals("uppercask-backup-2026-12-27.json", BackupCodec.defaultFileName(LocalDate.of(2026, 12, 27)))
    }

    @Test
    fun rejectsFileThatIsNotJson() {
        val error = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup("not a backup at all")
        }
        assertTrue(error.message!!.contains("isn't an UpperCask backup"))
    }

    @Test
    fun rejectsAnotherAppsEnvelope() {
        val text = BackupCodec.encodeBackup(data).replace("\"app\": \"uppercask\"", "\"app\": \"other\"")
        val error = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(text)
        }
        assertTrue(error.message!!.contains("isn't an UpperCask backup"))
    }

    @Test
    fun rejectsNewerAndOlderFormats() {
        val newer = BackupCodec.encodeBackup(data).replace("\"formatVersion\": 2", "\"formatVersion\": 99")
        val newerError = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(newer)
        }
        assertTrue(newerError.message!!.contains("newer version"))

        val older = BackupCodec.encodeBackup(data).replace("\"formatVersion\": 2", "\"formatVersion\": 1")
        val olderError = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(older)
        }
        assertTrue(olderError.message!!.contains("older version"))
    }

    @Test
    fun rejectsDuplicateIdsAndMissingIdentity() {
        val duplicate = data.copy(logs = listOf(log, log.copy(name = "Copy")))
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(duplicate))
        }

        val noBrand = data.copy(logs = listOf(log.copy(brand = "   ")))
        val brandError = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(noBrand))
        }
        assertTrue(brandError.message!!.contains("brand name"))

        val noName = data.copy(logs = listOf(log.copy(name = "")))
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(noName))
        }
    }

    @Test
    fun rejectsInvalidRatingsAndRanges() {
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(data.copy(logs = listOf(log.copy(rating = 0.0)))))
        }
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(data.copy(logs = listOf(log.copy(rating = 10.5)))))
        }
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(data.copy(logs = listOf(log.copy(abv = 120.0)))))
        }
        assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeBackup(BackupCodec.encodeBackup(data.copy(logs = listOf(log.copy(ageYears = -1)))))
        }
    }

    @Test
    fun sanitizesCosmeticProblemsWithoutLosingLogs() {
        val messy = AppData(
            logs = listOf(
                log.copy(
                    brand = "  Lagavulin  ",
                    name = "  16 Year Old ",
                    colour = 150,
                    legs = -5,
                    rating = 8.73,
                    noseTags = listOf(" Vanilla ", "Vanilla", "", "Not Listed"),
                    flavourTags = listOf(" Smoke ", "Smoke"),
                    caskTypes = listOf("Bourbon", " Bourbon ", "Amburana"),
                    notes = "  Sea spray.  ",
                ),
            ),
            settings = UserSettings(tasterName = "  Dean  ", currency = "XYZ", theme = ThemeMode.LIGHT),
        )

        val decoded = BackupCodec.decodeBackup(
            BackupCodec.encodeBackup(messy, photos = mapOf("photo-abc.jpg" to photoBase64)),
        ).data
        val clean = decoded.logs.single()

        assertEquals("Lagavulin", clean.brand)
        assertEquals("16 Year Old", clean.name)
        assertEquals(100, clean.colour)
        assertEquals(0, clean.legs)
        assertEquals(8.7, clean.rating, 0.0)
        assertEquals(listOf("Vanilla", "Not Listed"), clean.noseTags)
        assertEquals(listOf("Smoke"), clean.flavourTags)
        assertEquals(listOf("Bourbon", "Amburana"), clean.caskTypes)
        assertEquals("Sea spray.", clean.notes)
        assertEquals("Dean", decoded.settings.tasterName)
        assertEquals("USD", decoded.settings.currency)
        assertEquals(ThemeMode.LIGHT, decoded.settings.theme)
    }

    @Test
    fun unrecordedColourAndLegsStayNull() {
        val plain = data.copy(logs = listOf(log.copy(colour = null, legs = null)))
        val decoded = BackupCodec.decodeBackup(
            BackupCodec.encodeBackup(plain, photos = mapOf("photo-abc.jpg" to photoBase64)),
        ).data.logs.single()
        assertNull(decoded.colour)
        assertNull(decoded.legs)
    }

    @Test
    fun missingOrUnusedPhotosAreHandledGracefully() {
        // Photo referenced by the log is missing from the archive: log survives without it.
        val missing = BackupCodec.decodeBackup(BackupCodec.encodeBackup(data, photos = emptyMap()))
        assertNull(missing.data.logs.single().labelPhoto)
        assertTrue(missing.photos.isEmpty())

        // An unused photo in the archive is dropped.
        val unused = BackupCodec.decodeBackup(
            BackupCodec.encodeBackup(
                data.copy(logs = listOf(log.copy(labelPhoto = null))),
                photos = mapOf("photo-abc.jpg" to photoBase64),
            ),
        )
        assertTrue(unused.photos.isEmpty())
    }

    @Test
    fun damagedPhotosAreRejected() {
        val badBase64 = BackupCodec.encodeBackup(data, photos = mapOf("photo-abc.jpg" to "!!!not base64!!!"))
        assertThrows(BackupCodec.BackupException::class.java) { BackupCodec.decodeBackup(badBase64) }

        val badName = BackupCodec.encodeBackup(data, photos = mapOf("../evil.jpg" to photoBase64))
        assertThrows(BackupCodec.BackupException::class.java) { BackupCodec.decodeBackup(badName) }

        val emptyBytes = BackupCodec.encodeBackup(data, photos = mapOf("photo-abc.jpg" to ""))
        assertThrows(BackupCodec.BackupException::class.java) { BackupCodec.decodeBackup(emptyBytes) }
    }

    @Test
    fun storedRoundTripNeedsAvailablePhotoFiles() {
        val text = BackupCodec.encodeStored(data)
        assertEquals(data, BackupCodec.decodeStored(text, availablePhotos = setOf("photo-abc.jpg")))
        assertNull(BackupCodec.decodeStored(text, availablePhotos = emptySet()).logs.single().labelPhoto)

        val error = assertThrows(BackupCodec.BackupException::class.java) {
            BackupCodec.decodeStored("{ this is broken")
        }
        assertTrue(error.message!!.contains("isn't valid"))
    }
}
