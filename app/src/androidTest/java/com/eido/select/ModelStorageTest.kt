package com.eido.select

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.ModelStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ModelStorageTest {
    @Test fun truncatedImportNeverReplacesInstalledModel() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ModelStore(context)
        val descriptor = IntegratedModel.descriptor
        val previousSize = store.file(descriptor).length()
        val fixture = byteArrayOf(1, 2, 3)
        try {
            try {
                store.install(descriptor, fixture.inputStream(), {})
                fail("Truncated model accepted")
            } catch (
                _: IllegalArgumentException
            ) { }
            assertEquals(previousSize, store.file(descriptor).length())
            assertFalse(context.filesDir.resolve("models/${descriptor.id}.part").exists())
        } finally {
            fixture.fill(0)
        }
        Unit
    }
}
