package com.eido.select

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Decode the actual recorded MP4 to verify duration and inspect representative frames. */
class WalkthroughVideoReviewTest {
    @Test fun decodeRecordedGuide() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("videoReview") == "true")
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(directory.resolve("review.mp4").absolutePath)
            val duration = requireNotNull(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ).toLong()
            check(duration in MIN_DURATION..MAX_DURATION)
            REVIEW_TIMES.forEach { millis ->
                val frame = requireNotNull(
                    retriever.getFrameAtTime(millis * MICROS_PER_MILLI, MediaMetadataRetriever.OPTION_CLOSEST)
                )
                directory.resolve("video-frame-$millis.png").outputStream().use {
                    frame.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it)
                }
                frame.recycle()
            }
            val result = JSONObject().put("durationMillis", duration)
                .put("width", retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH))
                .put("height", retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))
            directory.resolve("video-review.json").writeText(result.toString())
        } finally {
            retriever.release()
        }
    }

    private companion object {
        const val MIN_DURATION = 45000L
        const val MAX_DURATION = 150000L
        const val MICROS_PER_MILLI = 1000L
        const val PNG_QUALITY = 100
        val REVIEW_TIMES = listOf(4000L, 14000L, 26000L, 40000L, 50000L)
    }
}
