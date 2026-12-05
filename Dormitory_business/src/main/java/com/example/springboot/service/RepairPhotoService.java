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
    @Value("${file.upload-dir:./data/files/}") private String root;

    private Path path(String filename) {
        if (filename == null || !filename.matches("repair-[a-f0-9-]{36}\\.jpg")) throw new IllegalArgumentException("请上传有效报修照片");
        return Paths.get(root).toAbsolutePath().normalize().resolve("repair-photos").resolve(filename);
    }

    public String upload(MultipartFile file, String purpose, HttpSession session) throws IOException {
        if ("BEFORE".equals(purpose)) SessionAuth.requireRole(session, "stu");
        else if ("AFTER".equals(purpose)) SessionAuth.requireRole(session, "worker");
        else throw new IllegalArgumentException("照片用途不正确");
        if (file == null || file.isEmpty() || file.getSize() > 2 * 1024 * 1024) throw new IllegalArgumentException("照片不能为空，且不得超过 2MB");
        BufferedImage source;
        try (InputStream stream = file.getInputStream(); javax.imageio.stream.ImageInputStream input = ImageIO.createImageInputStream(stream)) {
            if (input == null) throw new IllegalArgumentException("文件不是有效图片");
            java.util.Iterator<javax.imageio.ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("请上传 JPG 或 PNG 有效照片");
            javax.imageio.ImageReader reader = readers.next();
            try {
                if (!java.util.Set.of("jpeg", "jpg", "png").contains(reader.getFormatName().toLowerCase(java.util.Locale.ROOT))) throw new IllegalArgumentException("仅支持 JPG 或 PNG 照片");
                reader.setInput(input);
                if ((long)reader.getWidth(0) * reader.getHeight(0) > 20000000) throw new IllegalArgumentException("图片尺寸过大，请压缩后上传");
                source = reader.read(0);
            } finally { reader.dispose(); }
        }
        BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D graphics = rgb.createGraphics();
        try { graphics.setColor(java.awt.Color.WHITE); graphics.fillRect(0, 0, rgb.getWidth(), rgb.getHeight()); graphics.drawImage(source, 0, 0, null); }
        finally { graphics.dispose(); }
        String filename = "repair-" + UUID.randomUUID() + ".jpg";
        Path target = path(filename);
        Files.createDirectories(target.getParent());
        try {
            ImageIO.write(rgb, "jpg", target.toFile());
            jdbc.update("INSERT INTO repair_photo (filename,owner_username,purpose) VALUES (?,?,?)", filename, SessionAuth.username(session), purpose);
        } catch (Exception e) { Files.deleteIfExists(target); throw e; }
        return filename;
    }

    public void requireOwned(String filename, String username, String purpose) {
        Path target = path(filename);
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM repair_photo WHERE filename=? AND owner_username=? AND purpose=?", Integer.class, filename, username, purpose);
        if (count == null || count != 1 || !Files.isRegularFile(target)) throw new IllegalArgumentException("请先上传本人的" + ("BEFORE".equals(purpose) ? "现场" : "修后") + "照片");
    }

    public byte[] read(String filename, HttpSession session) throws IOException {
        SessionAuth.requireRole(session, "admin", "dormManager", "stu", "worker");
        Path target = path(filename);
        boolean allowed = SessionAuth.hasRole(session, "admin", "worker");
        String username = SessionAuth.username(session);
        if (!allowed && SessionAuth.hasRole(session, "stu")) {
            allowed = jdbc.queryForObject("SELECT COUNT(*) FROM repair_photo WHERE filename=? AND owner_username=?", Integer.class, filename, username) > 0
                    || jdbc.queryForObject("SELECT COUNT(*) FROM repair WHERE repairer=? AND (before_photo=? OR after_photo=?)", Integer.class, username, filename, filename) > 0;
        }
        if (!allowed && SessionAuth.hasRole(session, "dormManager")) {
            Integer build = SessionAuth.dormBuildId(session);
            allowed = jdbc.queryForObject("SELECT COUNT(*) FROM repair WHERE dormbuild_id=? AND (before_photo=? OR after_photo=?)", Integer.class, build, filename, filename) > 0
                    || jdbc.queryForObject("SELECT COUNT(*) FROM ai_repair_request WHERE dormbuild_id=? AND before_photo=?", Integer.class, build, filename) > 0;
        }
        if (!allowed) throw new SecurityException("无权查看此照片");
        if (!Files.isRegularFile(target)) throw new IllegalArgumentException("照片不存在");
        return Files.readAllBytes(target);
    }
}
