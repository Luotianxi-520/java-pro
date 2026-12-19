package edu.course.dormrepair;

import java.sql.DriverManager;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

class MySqlConnectionTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "REPAIR_DB_USER", matches = ".+")
    void connectsToLocalDatabase() throws Exception {
        String password = System.getenv("REPAIR_DB_PASSWORD");
        assertNotNull(password, "Set REPAIR_DB_PASSWORD for the local demo account");
        var credentials = new Properties();
        credentials.setProperty("user", System.getenv("REPAIR_DB_USER"));
        credentials.setProperty("password", password);
        try (var connection = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:" + System.getenv().getOrDefault("REPAIR_DB_PORT", "3306")
                        + "/dorm_repair?connectTimeout=5000&socketTimeout=5000",
                credentials);
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT DATABASE(), 1")) {
            assertTrue(result.next());
            assertEquals("dorm_repair", result.getString(1));
            assertEquals(1, result.getInt(2));
        }
    }
}
