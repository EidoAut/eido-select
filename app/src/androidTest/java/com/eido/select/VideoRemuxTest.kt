/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide video remux test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.test.platform.app.InstrumentationRegistry
import java.nio.ByteBuffer
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Normalize browser fragmented MP4 metadata without changing encoded video samples. */
class VideoRemuxTest {
    /**
     * Regression: normalize edited video.
     */
    @Test fun normalizeEditedVideo() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("videoRemux") == "true")
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        val source = directory.resolve("review.mp4")
        check(source.length() in 1..MAX_FILE_BYTES)
        val extractor = MediaExtractor()
        val muxer = MediaMuxer(
            directory.resolve("review-normalized.mp4").path,
            MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        )
        try {
            extractor.setDataSource(source.path)
            val track = (0 until extractor.trackCount).first {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            }
            val output = muxer.addTrack(extractor.getTrackFormat(track))
            extractor.selectTrack(track)
            muxer.start()
            val buffer = ByteBuffer.allocate(MAX_SAMPLE_BYTES)
            val info = MediaCodec.BufferInfo()
            val origin = extractor.sampleTime
            var count = 0
            while (extractor.sampleTime >= 0) {
                check(++count <= MAX_SAMPLES)
                buffer.clear()
                val size = extractor.readSampleData(buffer, 0)
                check(size in 1..MAX_SAMPLE_BYTES)
                info.set(0, size, extractor.sampleTime - origin, extractor.sampleFlags)
                muxer.writeSampleData(output, buffer, info)
                extractor.advance()
            }
            check(count > 0)
            muxer.stop()
        } finally {
            extractor.release()
            muxer.release()
        }
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val MAX_FILE_BYTES = 16L * 1024 * 1024
        const val MAX_SAMPLE_BYTES = 1024 * 1024
        const val MAX_SAMPLES = 180 * 60
    }
}
