package com.example.springboot.common;

import org.springframework.boot.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.*;
import java.util.Locale;

@Component
public class RepairSchemaUpgrade implements ApplicationRunner {
    @Resource private DataSource dataSource;
    @Resource private JdbcTemplate jdbc;

    @Override
    public void run(ApplicationArguments a) throws Exception {
        jdbc.execute(
                "CREATE TABLE IF NOT EXISTS maintenance_worker (username VARCHAR(30) PRIMARY KEY, password VARCHAR(100) NOT NULL, name VARCHAR(50) NOT NULL, phone_num VARCHAR(20) NOT NULL, active INT NOT NULL DEFAULT 1)");
        jdbc.execute(
                "CREATE TABLE IF NOT EXISTS repair_photo (filename VARCHAR(100) PRIMARY KEY, owner_username VARCHAR(30) NOT NULL, purpose VARCHAR(10) NOT NULL)");
        addColumn("repair", "before_photo", "VARCHAR(100)");
        addColumn("repair", "after_photo", "VARCHAR(100)");
        addColumn("repair", "handled_by", "VARCHAR(30)");
        addColumn("ai_repair_request", "before_photo", "VARCHAR(100)");
    }

    private void addColumn(String b, String c, String d) throws Exception {
        boolean e = false, f = false;
        try (Connection g = dataSource.getConnection()) {
            DatabaseMetaData h = g.getMetaData();
            try (ResultSet i = h.getColumns(g.getCatalog(), null, "%", "%")) {
                while (i.next()) {
                    if (b.equals(i.getString("TABLE_NAME").toLowerCase(Locale.ROOT))) {
                        e = true;
                        if (c.equalsIgnoreCase(i.getString("COLUMN_NAME"))) f = true;
                    }
                }
            }
        }
        if (e && !f) jdbc.execute("ALTER TABLE " + b + " ADD COLUMN " + c + " " + d);
    }
}
