package com.example.springboot.common;

import java.security.*;

public class MD5Util {
    private static final String SALT = "dorm2024";

    public static String md5(String a) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] c = md.digest((a + SALT).getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : c) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
}
