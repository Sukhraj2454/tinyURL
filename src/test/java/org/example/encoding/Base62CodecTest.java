package org.example.encoding;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Base62CodecTest {
    private final Base62Codec codec = new Base62Codec();

    @Test
    void shouldEncodeKnownValues() {
        assertEquals("a", codec.encode(0));
        assertEquals("b", codec.encode(1));
        assertEquals("9", codec.encode(61));
        assertEquals("ba", codec.encode(62));
        assertEquals("bb", codec.encode(63));
    }

    @Test
    void shouldRoundTripValues() {
        long[] values = {0L, 1L, 61L, 62L, 1_000L, 9_999_999L, Long.MAX_VALUE};
        for (long value : values) {
            String encoded = codec.encode(value);
            assertEquals(value, codec.decode(encoded));
        }
    }

    @Test
    void shouldRejectInvalidEncodeInput() {
        assertThrows(IllegalArgumentException.class, () -> codec.encode(-1));
    }

    @Test
    void shouldRejectInvalidDecodeInput() {
        assertThrows(NullPointerException.class, () -> codec.decode(null));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(""));
        assertThrows(IllegalArgumentException.class, () -> codec.decode("ab_"));
    }
}
