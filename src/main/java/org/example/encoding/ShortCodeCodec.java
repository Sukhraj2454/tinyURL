package org.example.encoding;

public interface ShortCodeCodec {
    String encode(long value);

    long decode(String value);

    void validate(String value);
}
