package com.example.springboot.common;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class PasswordUtil {
    private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

    private PasswordUtil() {}

    public static String encode(String a) {
        return BCRYPT.encode(a);
    }

    public static boolean matches(String b, String c) {
        if (b == null || c == null) {
            return false;
        }
        if (isBcrypt(c)) {
            return BCRYPT.matches(b, c);
        }
        return MD5Util.md5(b).equals(c);
    }

    public static boolean needsUpgrade(String d) {
        return d != null && !isBcrypt(d);
    }

    public static boolean isBcrypt(String e) {
        return e != null && (e.startsWith("$2a$") || e.startsWith("$2b$") || e.startsWith("$2y$"));
    }
}
