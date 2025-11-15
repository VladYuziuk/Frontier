package codes.vyuziuk.frontier.db;

import lombok.experimental.UtilityClass;

import javax.sql.DataSource;
import java.sql.SQLException;

@UtilityClass
public class DbMigrations {

    public void runSchema(DataSource dataSource) {
        String sql = SqlResource.readSql("sql/V1__create_profiles.sql");

        String[] statements = sql.split("(?m);\\s*$");

        try (var connection = dataSource.getConnection()) {
            try (var statement = connection.createStatement()) {
                for (String stmt : statements) {
                    String trimmed = stmt.trim();
                    if (trimmed.isEmpty()) continue;
                    statement.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to run schema", e);
        }
    }
}
