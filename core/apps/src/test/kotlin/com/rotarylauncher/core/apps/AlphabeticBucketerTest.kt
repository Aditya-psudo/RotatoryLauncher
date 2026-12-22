package com.rotarylauncher.core.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class AlphabeticBucketerTest {

    @Test
    fun `latin and symbol app names map to expected buckets`() {
        val bucketer = AlphabeticBucketer(Locale.US)
        assertEquals("C", bucketer.bucketFor("Camera"))
        assertEquals("S", bucketer.bucketFor("Settings"))
        assertEquals("#", bucketer.bucketFor("1Password"))
        assertEquals("#", bucketer.bucketFor("*Dialer"))
        assertEquals("#", bucketer.bucketFor(""))
    }

    @Test
    fun `non-latin app names map to locale script buckets`() {
        val jaBucketer = AlphabeticBucketer(Locale.JAPANESE)
        val jaBucket = jaBucketer.bucketFor("カメラ")
        assertTrue("Expected non-blank Japanese bucket, got '$jaBucket'", jaBucket.isNotBlank())
        assertTrue("Expected Japanese bucket labels to contain Latin fallback and '#' too", "#" in jaBucketer.bucketLabels())

        val ruBucketer = AlphabeticBucketer(Locale.forLanguageTag("ru-RU"))
        val ruBucket = ruBucketer.bucketFor("Камера")
        assertEquals("К", ruBucket)
    }
}
