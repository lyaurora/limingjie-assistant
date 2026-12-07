package com.landosol.toolbox.labyrinth.vision

import com.landosol.toolbox.automation.capture.CaptureState
import com.landosol.toolbox.automation.capture.CaptureStateRegistry
import com.landosol.toolbox.automation.capture.computeCaptureSize
import com.landosol.toolbox.labyrinth.labyrinthBattleRosterScrollX
import com.landosol.toolbox.labyrinth.node.NodeAnchorDefinitions
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneWideScreenAdaptationTest {
    @After
    fun tearDown() {
        CaptureStateRegistry.clear()
    }

    @Test
    fun `high-DPI phone displays downscale proportionally to 1080p short edge`() {
        assertEquals(2400 to 1080, computeCaptureSize(2800, 1260))
        assertEquals(2400 to 1080, computeCaptureSize(3200, 1440))
        assertEquals(2400 to 1080, computeCaptureSize(2400, 1080))
        assertEquals(1920 to 1080, computeCaptureSize(1920, 1080))
        assertEquals(1280 to 720, computeCaptureSize(1280, 720))
    }

    @Test
    fun `gesture scale restores physical coordinates when capture is downscaled`() {
        CaptureStateRegistry.update(
            CaptureState.Running(
                width = 2400,
                height = 1080,
                startedAt = 1L,
                physicalWidth = 2800,
                physicalHeight = 1260,
                safeHorizontalInsetPx = 107,
            ),
        )
        val (sx, sy) = CaptureStateRegistry.gestureScale()
        assertEquals(2800f / 2400f, sx, 1e-4f)
        assertEquals(1260f / 1080f, sy, 1e-4f)
        assertEquals(107, CaptureStateRegistry.safeHorizontalInsetPx(2400, 1080))
    }

    @Test
    fun `safe edge mapper skips 16_9 and maps 20_9 left and right HUD anchors accurately`() {
        val standard = EntryReferenceSize(1920, 1080)
        assertTrue(
            ReferenceSafeEdgeMapper.mapCandidates(
                frameWidth = 1920,
                frameHeight = 1080,
                referenceSize = standard,
                referenceRect = EntryReferenceRect(1700, 36, 192, 50),
                mapping = EntryReferenceMapping.FIT_RIGHT,
                reportedInsetPx = 0,
            ).isEmpty(),
        )

        val battleMenu = ReferenceSafeEdgeMapper.mapCandidates(
            frameWidth = 2400,
            frameHeight = 1080,
            referenceSize = standard,
            referenceRect = EntryReferenceRect(1700, 36, 192, 50),
            mapping = EntryReferenceMapping.FIT_RIGHT,
            reportedInsetPx = 107,
        ).first()
        assertEquals(EntryPixelRect(2073, 36, 192, 50), battleMenu)

        val dawnStart = ReferenceSafeEdgeMapper.mapCandidates(
            frameWidth = 2400,
            frameHeight = 1080,
            referenceSize = standard,
            referenceRect = EntryReferenceRect(1118, 578, 130, 58),
            mapping = EntryReferenceMapping.FIT_RIGHT,
            reportedInsetPx = 107,
        ).first()
        assertEquals(EntryPixelRect(1491, 578, 130, 58), dawnStart)

        val nodeChars = ReferenceSafeEdgeMapper.mapCandidates(
            frameWidth = 2400,
            frameHeight = 1080,
            referenceSize = standard,
            referenceRect = EntryReferenceRect(37, 927, 115, 126),
            mapping = EntryReferenceMapping.FIT_LEFT,
            reportedInsetPx = 107,
        ).first()
        assertEquals(EntryPixelRect(144, 927, 115, 126), nodeChars)

        // Even when Android reports a slightly different DisplayCutout inset (e.g. 100 px on
        // iQOO 12), the Unity safe-area inset (107 px) must still be evaluated first, alongside
        // the reported inset and 0 px.
        val insetsWhenCutoutDiffers = ReferenceSafeEdgeMapper.candidateInsets(
            frameWidth = 2400,
            frameHeight = 1080,
            referenceSize = standard,
            reportedInsetPx = 100,
        )
        assertEquals(listOf(107.0, 100.0, 0.0), insetsWhenCutoutDiffers)
    }

    @Test
    fun `2400x1080 map nodes use exact 280x350 standard geometry while keeping 2780x1264 legacy path`() {
        val col3Row1 = NodeAnchorDefinitions.NODE_ICON_RECTS.first { it.column == 3 && it.row == 1 }
        val phoneRect = requireNotNull(NodeAnchorDefinitions.getNodeIconRect(col3Row1, 2400, 1080))
        assertEquals(EntryPixelRect(1600, 70, 280, 350), phoneRect)

        val legacyWideRect = requireNotNull(NodeAnchorDefinitions.getNodeIconRect(col3Row1, 2780, 1264))
        assertEquals(EntryPixelRect(2040, 50, 300, 390), legacyWideRect)
    }

    @Test
    fun `battle roster scroll stays inside centred 16_9 dialog on 20_9 screens`() {
        assertEquals(1440f, labyrinthBattleRosterScrollX(1920, 1080), 0.01f)
        assertEquals(960f, labyrinthBattleRosterScrollX(1280, 720), 0.01f)
        assertEquals(1680f, labyrinthBattleRosterScrollX(2400, 1080), 0.01f)
    }
}
