package com.mycompany.lab_10.dao.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/**
 * Creates the CareLink tables from {@code db/schema.sql}. Safe to run repeatedly.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class SchemaInstaller {

    private static final String SCRIPT = "/db/schema.sql";

    private SchemaInstaller() {
    }

    /**
     * Runs every statement in the schema script.
     *
     * @param db target database; the schema named in its url must already exist
     */
    public static void install(Database db) {
        try (Connection c = db.open(); Statement st = c.createStatement()) {
            for (String sql : statements()) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the schema", e);
        }
    }

    /**
     * @param db target database
     * @return true when no enterprise has been stored yet
     */
    public static boolean isEmpty(Database db) {
        try (Connection c = db.open(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM enterprise")) {
            return rs.next() && rs.getLong(1) == 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not inspect the database", e);
        }
    }

    private static String[] statements() {
        try (InputStream in = SchemaInstaller.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new DataAccessException("Schema script " + SCRIPT + " is missing from the build.");
            }
            StringBuilder text = new StringBuilder();
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (!line.strip().startsWith("--")) {
                    text.append(line).append('\n');
                }
            }
            return Arrays.stream(text.toString().split(";"))
                    .map(String::strip).filter(s -> !s.isEmpty()).toArray(String[]::new);
        } catch (IOException e) {
            throw new DataAccessException("Could not read the schema script: " + e.getMessage());
        }
    }
}
