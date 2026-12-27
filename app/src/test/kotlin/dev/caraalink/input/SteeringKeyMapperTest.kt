package dev.caraalink.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SteeringKeyMapperTest {

    @Test
    fun `standard media keys keep their canonical keyCode`() {
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PLAY_PAUSE, SteeringKeyMapper.normalize(85))
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_STOP, SteeringKeyMapper.normalize(86))
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.normalize(87))
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.normalize(88))
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PLAY, SteeringKeyMapper.normalize(126))
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PAUSE, SteeringKeyMapper.normalize(127))
    }

    @Test
    fun `alternate next and previous keys normalize to MEDIA_NEXT and MEDIA_PREVIOUS`() {
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.normalize(166)) // CHANNEL_UP
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.normalize(261)) // NAVIGATE_NEXT
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.normalize(272)) // MEDIA_SKIP_FORWARD
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.normalize(274)) // MEDIA_STEP_FORWARD

        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.normalize(167)) // CHANNEL_DOWN
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.normalize(260)) // NAVIGATE_PREVIOUS
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.normalize(273)) // MEDIA_SKIP_BACKWARD
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.normalize(275)) // MEDIA_STEP_BACKWARD
    }

    @Test
    fun `voice and call keys are recognized as non-media steering keys`() {
        assertTrue(SteeringKeyMapper.isSteeringKey(SteeringKeyMapper.KEYCODE_VOICE_ASSIST))
        assertFalse(SteeringKeyMapper.isMediaKey(SteeringKeyMapper.KEYCODE_VOICE_ASSIST))
        assertTrue(SteeringKeyMapper.isSteeringKey(SteeringKeyMapper.KEYCODE_CALL))
        assertTrue(SteeringKeyMapper.isMediaKey(SteeringKeyMapper.KEYCODE_MEDIA_NEXT))
        assertNull(SteeringKeyMapper.normalize(9999))
    }

    @Test
    fun `parses JSON PXC key payloads and normalizes key codes`() {
        assertEquals(
            SteeringKeyMapper.KEYCODE_MEDIA_NEXT,
            SteeringKeyMapper.parsePxcKeyPayload("""{"keyCode": 261}""".toByteArray()),
        )
        assertEquals(
            SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS,
            SteeringKeyMapper.parsePxcKeyPayload("""{"btn": 167, "action": 0}""".toByteArray()),
        )
        assertNull(SteeringKeyMapper.parsePxcKeyPayload("""{"foo": "bar"}""".toByteArray()))
    }

    @Test
    fun `parses binary PXC key payloads`() {
        val le4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(87).array()
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_NEXT, SteeringKeyMapper.parsePxcKeyPayload(le4))

        val le8 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putInt(0).putInt(260).array()
        assertEquals(SteeringKeyMapper.KEYCODE_MEDIA_PREVIOUS, SteeringKeyMapper.parsePxcKeyPayload(le8))

        val unknown = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(12345).array()
        assertNull(SteeringKeyMapper.parsePxcKeyPayload(unknown))
    }
}
