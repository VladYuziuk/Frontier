package codes.vyuziuk.frontier.profile;

import lombok.Builder;
import lombok.Value;
import lombok.With;

import java.util.UUID;

@Value
@With
@Builder(toBuilder = true)
public class PlayerProfile {
    UUID id;

    int level;
    int xp;
    int gold;

    public static PlayerProfile newDefault(UUID id) {
        return PlayerProfile.builder()
                .id(id)
                .level(1)
                .xp(0)
                .gold(0)
                .build();
    }
}
