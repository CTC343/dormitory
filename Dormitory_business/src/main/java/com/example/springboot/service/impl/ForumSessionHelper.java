package com.example.springboot.service.impl;

import com.example.springboot.entity.*;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class ForumSessionHelper {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ForumSessionHelper() {}

    static String now() {
        return LocalDateTime.now().format(FORMATTER);
    }

    static String identity(HttpSession a) {
        Object b = a.getAttribute("Identity");
        return b == null ? "" : b.toString();
    }

    static boolean isManager(HttpSession c) {
        String d = identity(c);
        return "admin".equals(d) || "dormManager".equals(d);
    }

    static String username(HttpSession e) {
        Object f = e.getAttribute("User");
        if (f instanceof Student) {
            return ((Student) f).getUsername();
        }
        if (f instanceof Admin) {
            return ((Admin) f).getUsername();
        }
        if (f instanceof DormManager) {
            return ((DormManager) f).getUsername();
        }
        return "";
    }

    static String name(HttpSession g) {
        Object h = g.getAttribute("User");
        if (h instanceof Student) {
            return ((Student) h).getName();
        }
        if (h instanceof Admin) {
            return ((Admin) h).getName();
        }
        if (h instanceof DormManager) {
            return ((DormManager) h).getName();
        }
        return username(g);
    }
}
