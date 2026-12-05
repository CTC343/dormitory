package com.example.springboot.service;

import com.example.springboot.common.SessionAuth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Service
public class RepairPhotoService {
    @Resource private JdbcTemplate jdbc;

    @Value("${file.upload-dir:./data/files/}")
    private String root;

    private Path path(String b) {
        if (b == null || !b.matches("repair-[a-f0-9-]{36}\\.jpg"))
            throw new IllegalArgumentException("请上传有效报修照片");
        return Paths.get(root).toAbsolutePath().normalize().resolve("repair-photos").resolve(b);
    }

    public String upload(MultipartFile c, String d, HttpSession f) throws IOException {
        if ("BEFORE".equals(d)) SessionAuth.requireRole(f, "stu");
        else if ("AFTER".equals(d)) SessionAuth.requireRole(f, "worker");
        else throw new IllegalArgumentException("照片用途不正确");
        if (c == null || c.isEmpty() || c.getSize() > 2 * 1024 * 1024)
            throw new IllegalArgumentException("照片不能为空，且不得超过 2MB");
        BufferedImage g;
        try (InputStream h = c.getInputStream();
                javax.imageio.stream.ImageInputStream i = ImageIO.createImageInputStream(h)) {
            if (i == null) throw new IllegalArgumentException("文件不是有效图片");
            java.util.Iterator<javax.imageio.ImageReader> j = ImageIO.getImageReaders(i);
            if (!j.hasNext()) throw new IllegalArgumentException("请上传 JPG 或 PNG 有效照片");
            javax.imageio.ImageReader k = j.next();
            try {
                if (!java.util.Set.of("jpeg", "jpg", "png")
                        .contains(k.getFormatName().toLowerCase(java.util.Locale.ROOT)))
                    throw new IllegalArgumentException("仅支持 JPG 或 PNG 照片");
                k.setInput(i);
                if ((long) k.getWidth(0) * k.getHeight(0) > 20000000)
                    throw new IllegalArgumentException("图片尺寸过大，请压缩后上传");
                g = k.read(0);
            } finally {
                k.dispose();
            }
        }
        BufferedImage l =
                new BufferedImage(g.getWidth(), g.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D m = l.createGraphics();
        try {
            m.setColor(java.awt.Color.WHITE);
            m.fillRect(0, 0, l.getWidth(), l.getHeight());
            m.drawImage(g, 0, 0, null);
        } finally {
            m.dispose();
        }
        String n = "repair-" + UUID.randomUUID() + ".jpg";
        Path o = path(n);
        Files.createDirectories(o.getParent());
        try {
            ImageIO.write(l, "jpg", o.toFile());
            jdbc.update(
                    "INSERT INTO repair_photo (filename,owner_username,purpose) VALUES (?,?,?)",
                    n,
                    SessionAuth.username(f),
                    d);
        } catch (Exception e) {
            Files.deleteIfExists(o);
            throw e;
        }
        return n;
    }

    public void requireOwned(String p, String q, String r) {
        Path s = path(p);
        Integer t =
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM repair_photo WHERE filename=? AND owner_username=? AND purpose=?",
                        Integer.class,
                        p,
                        q,
                        r);
        if (t == null || t != 1 || !Files.isRegularFile(s))
            throw new IllegalArgumentException(
                    "请先上传本人的" + ("BEFORE".equals(r) ? "现场" : "修后") + "照片");
    }

    public byte[] read(String u, HttpSession v) throws IOException {
        SessionAuth.requireRole(v, "admin", "dormManager", "stu", "worker");
        Path w = path(u);
        boolean x = SessionAuth.hasRole(v, "admin", "worker");
        String y = SessionAuth.username(v);
        if (!x && SessionAuth.hasRole(v, "stu")) {
            x =
                    jdbc.queryForObject(
                                            "SELECT COUNT(*) FROM repair_photo WHERE filename=? AND owner_username=?",
                                            Integer.class,
                                            u,
                                            y)
                                    > 0
                            || jdbc.queryForObject(
                                            "SELECT COUNT(*) FROM repair WHERE repairer=? AND (before_photo=? OR after_photo=?)",
                                            Integer.class,
                                            y,
                                            u,
                                            u)
                                    > 0;
        }
        if (!x && SessionAuth.hasRole(v, "dormManager")) {
            Integer z = SessionAuth.dormBuildId(v);
            x =
                    jdbc.queryForObject(
                                            "SELECT COUNT(*) FROM repair WHERE dormbuild_id=? AND (before_photo=? OR after_photo=?)",
                                            Integer.class,
                                            z,
                                            u,
                                            u)
                                    > 0
                            || jdbc.queryForObject(
                                            "SELECT COUNT(*) FROM ai_repair_request WHERE dormbuild_id=? AND before_photo=?",
                                            Integer.class,
                                            z,
                                            u)
                                    > 0;
        }
        if (!x) throw new SecurityException("无权查看此照片");
        if (!Files.isRegularFile(w)) throw new IllegalArgumentException("照片不存在");
        return Files.readAllBytes(w);
    }
}
