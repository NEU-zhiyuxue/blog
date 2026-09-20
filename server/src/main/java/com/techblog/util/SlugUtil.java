package com.techblog.util;

import java.security.SecureRandom;

public final class SlugUtil {
    private static final char[] ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private SlugUtil() {}

    public static String random(int length) {
        char[] buf = new char[length];
        for (int i = 0; i < length; i++) {
            buf[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        }
        return new String(buf);
    }

    /** Account style: word-like + hyphen + short random, e.g. author-a1b2c3 */
    public static String accountSlug(String hint) {
        String base = hint == null ? "author" : hint.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        if (base.isEmpty()) {
            base = "author";
        }
        if (base.length() > 16) {
            base = base.substring(0, 16);
        }
        return base + "-" + random(6);
    }

    public static String kbSlug() {
        return random(6);
    }

    public static String docSlug() {
        return random(16);
    }
}
