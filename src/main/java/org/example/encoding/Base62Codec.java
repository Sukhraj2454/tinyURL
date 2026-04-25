package org.example.encoding;

import java.util.Objects;

public final class Base62Codec implements ShortCodeCodec {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int BASE = ALPHABET.length();
    private static final char[] ENCODE_TABLE = ALPHABET.toCharArray();
    private static final int[] DECODE_TABLE = buildDecodeTable();

    private static int[] buildDecodeTable() {
        int[] table = new int[128];
        for (int i = 0; i < table.length; i++) {
            table[i] = -1;
        }
        for (int i = 0; i < ENCODE_TABLE.length; i++) {
            table[ENCODE_TABLE[i]] = i;
        }
        return table;
    }

    @Override
    public String encode(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("Base62 only supports non-negative values.");
        }
        if (value == 0) {
            return String.valueOf(ENCODE_TABLE[0]);
        }

        long current = value;
        StringBuilder encoded = new StringBuilder(11);
        while (current > 0) {
            int idx = (int) (current % BASE);
            encoded.append(ENCODE_TABLE[idx]);
            current /= BASE;
        }
        return encoded.reverse().toString();
    }

    @Override
    public long decode(String value) {
        validate(value);

        long decoded = 0;
        for (int i = 0; i < value.length(); i++) {
            int charValue = DECODE_TABLE[value.charAt(i)];
            try {
                decoded = Math.addExact(Math.multiplyExact(decoded, BASE), charValue);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Base62 value is too large to fit in long.", ex);
            }
        }
        return decoded;
    }

    @Override
    public void validate(String value) {
        Objects.requireNonNull(value, "Base62 value cannot be null.");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Base62 value cannot be blank.");
        }

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= DECODE_TABLE.length || DECODE_TABLE[c] == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: '" + c + "'.");
            }
        }
    }
}
