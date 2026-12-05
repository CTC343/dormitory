package com.example.springboot.common;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.*;
import java.util.Locale;

/** Additive upgrades for both existing MySQL installations and the local H2 profile. */
@Component
public class RepairSchemaUpgrade implements ApplicationRunner {
    @Resource private DataSource dataSource;
    @Resource private JdbcTemplate jdbc;

    @Override public void run(ApplicationArguments args) throws Exception {
        jdbc.execute("CREATE TABLE IF NOT EXISTS maintenance_worker (username VARCHAR(30) PRIMARY KEY, password VARCHAR(100) NOT NULL, name VARCHAR(50) NOT NULL, phone_num VARCHAR(20) NOT NULL, active INT NOT NULL DEFAULT 1)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS repair_photo (filename VARCHAR(100) PRIMARY KEY, owner_username VARCHAR(30) NOT NULL, purpose VARCHAR(10) NOT NULL)");
        addColumn("repair", "before_photo", "VARCHAR(100)");
        addColumn("repair", "after_photo", "VARCHAR(100)");
        addColumn("repair", "handled_by", "VARCHAR(30)");
        addColumn("ai_repair_request", "before_photo", "VARCHAR(100)");
    }

    private void addColumn(String table, String column, String type) throws Exception {
        boolean exists = false, found = false;
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            try (ResultSet columns = meta.getColumns(connection.getCatalog(), null, "%", "%")) {
                while (columns.next()) {
                    if (table.equals(columns.getString("TABLE_NAME").toLowerCase(Locale.ROOT))) {
                        exists = true;
                        if (column.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) found = true;
                    }
                }
            }
        }
        if (exists && !found) jdbc.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
    }
}
