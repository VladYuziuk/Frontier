package codes.vyuziuk.frontier.db;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DbConfig {
    String url;
    String username;
    String password;
}
