package com.eido.select

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.intelligence.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ModelStorageTest {
    @Test fun truncatedImportNeverReplacesInstalledModel() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ModelStore(context)
        val descriptor = ModelCatalog.models.first()
        val previousSize = store.file(descriptor).length()
        val fixture = context.cacheDir.resolve("invalid-model-fixture.bin").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        try {
            try {
                store.import(descriptor, Uri.fromFile(fixture)) {}
                fail("Truncated model accepted")
            } catch (
                _: IllegalArgumentException
            ) { }
            assertEquals(previousSize, store.file(descriptor).length())
            assertFalse(context.filesDir.resolve("models/${descriptor.id}.part").exists())
        } finally {
            fixture.delete()
        }
        Unit
    }
}
