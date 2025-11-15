package codes.vyuziuk.frontier;

import codes.vyuziuk.frontier.db.Database;
import codes.vyuziuk.frontier.db.DbConfig;
import codes.vyuziuk.frontier.db.DbMigrations;
import codes.vyuziuk.frontier.profile.MySqlProfileStore;
import codes.vyuziuk.frontier.profile.ProfileManager;
import codes.vyuziuk.frontier.profile.ProfileStore;
import lombok.Getter;
import org.allaymc.api.eventbus.EventHandler;
import org.allaymc.api.eventbus.event.player.PlayerJoinEvent;
import org.allaymc.api.eventbus.event.player.PlayerQuitEvent;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.server.Server;

public class FrontierCore extends Plugin {
    @Getter
    private ProfileManager profileManager;

    @Override
    public void onEnable() {
        DbConfig config = DbConfig.builder()
                .url("jdbc:mysql://localhost:3306/frontier?useSSL=false&serverTimezone=UTC")
                .username("")
                .password("")
                .build();

        Database.init(config);

        DbMigrations.runSchema(Database.getDataSource());

        ProfileStore store = new MySqlProfileStore(Database.getDataSource());
        profileManager = new ProfileManager(store);

        Server.getInstance().getEventBus().registerListener(this);
    }

    @Override
    public void onDisable() {
        if (profileManager != null) {
            profileManager.shutdown();
        }

        Database.shutdown();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        profileManager.loadAsync(
                event.getPlayer().getLoginData().getUuid(),
                () -> {},
                () -> {}
        );
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        profileManager.unload(event.getPlayer().getLoginData().getUuid());
    }
}
