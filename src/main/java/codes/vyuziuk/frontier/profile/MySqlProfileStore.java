package codes.vyuziuk.frontier.profile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class MySqlProfileStore implements ProfileStore {
    private final DataSource dataSource;

    @Override
    public PlayerProfile loadOrCreate(UUID id) throws StoreException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("""
                 SELECT level, xp, gold
                 FROM frontier_profiles
                 WHERE uuid = ?
                 """)) {
            statement.setString(1, id.toString());

            try (var resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int level = resultSet.getInt("level");
                    int xp = resultSet.getInt("xp");
                    int gold = resultSet.getInt("gold");

                    return PlayerProfile.builder()
                            .id(id)
                            .level(level)
                            .xp(xp)
                            .gold(gold)
                            .build();
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load profile {}", id, e);
            throw new StoreException("Failed to load profile " + id, e);
        }

        var fresh = PlayerProfile.newDefault(id);
        save(fresh);
        return fresh;
    }

    @Override
    public void save(PlayerProfile profile) throws StoreException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("""
                 INSERT INTO frontier_profiles(uuid, level, xp, gold)
                 VALUES (?, ?, ?, ?)
                 ON DUPLICATE KEY UPDATE
                     name = VALUES(name),
                     level = VALUES(level),
                     xp = VALUES(xp),
                     gold = VALUES(gold)
                 """
             )) {
            statement.setString(1, profile.getId().toString());
            statement.setInt(2, profile.getLevel());
            statement.setInt(3, profile.getXp());
            statement.setInt(4, profile.getGold());

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to save profile {}", profile.getId(), e);
            throw new StoreException("Failed to save profile " + profile.getId(), e);
        }
    }
}
