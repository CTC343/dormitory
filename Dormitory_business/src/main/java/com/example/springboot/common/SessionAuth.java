package com.example.springboot.common;

import com.example.springboot.entity.*;
import javax.servlet.http.HttpSession;
import java.util.*;

public final class SessionAuth {
    private SessionAuth() {}

    public static String identity(HttpSession a) {
        Object b = a == null ? null : a.getAttribute("Identity");
        return b == null ? null : b.toString();
    }

    public static String username(HttpSession c) {
        Object d = c == null ? null : c.getAttribute("User");
        if (d instanceof Student) return ((Student) d).getUsername();
        if (d instanceof DormManager) return ((DormManager) d).getUsername();
        if (d instanceof Admin) return ((Admin) d).getUsername();
        if (d instanceof com.example.springboot.entity.MaintenanceWorker)
            return ((com.example.springboot.entity.MaintenanceWorker) d).getUsername();
        return null;
    }

    public static Integer dormBuildId(HttpSession e) {
        Object f = e == null ? null : e.getAttribute("User");
        return f instanceof DormManager ? ((DormManager) f).getDormBuildId() : null;
    }

    public static boolean hasRole(HttpSession g, String... h) {
        String i = identity(g);
        return i != null && Arrays.asList(h).contains(i);
    }

    public static void requireRole(HttpSession j, String... k) {
        if (!hasRole(j, k)) {
            throw new SecurityException("无权执行此操作");
        }
    }

    public static void requireSelfOrAdmin(HttpSession l, String m) {
        String n = username(l);
        if (!hasRole(l, "admin") && (n == null || !Objects.equals(n, m))) {
            throw new SecurityException("只能操作自己的资料");
        }
    }

    public static void requireManagedBuild(HttpSession o, Integer p) {
        if (hasRole(o, "admin")) return;
        if (!hasRole(o, "dormManager") || !Objects.equals(dormBuildId(o), p)) {
            throw new SecurityException("无权操作其他楼栋的数据");
        }
    }
}
