package codes.vyuziuk.frontier.profile;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

@Slf4j
public class ProfileManager {
    private final ProfileStore store;
    private final Map<UUID, PlayerProfile> cache = new ConcurrentHashMap<>();
    private final Set<UUID> dirty = ConcurrentHashMap.newKeySet();

    private final ExecutorService ioPool = Executors.newFixedThreadPool(2);
    private final ScheduledExecutorService autosave = Executors.newSingleThreadScheduledExecutor();

    public ProfileManager(ProfileStore store) {
        this.store = store;
        autosave.scheduleAtFixedRate(this::saveDirtyAll, 30, 30, TimeUnit.SECONDS);
    }

    public void loadAsync(UUID id, Runnable onReady, Runnable onFail) {
        ioPool.submit(() -> {
            try {
                PlayerProfile profile = store.loadOrCreate(id);
                cache.put(id, profile);
                if (onReady != null) onReady.run();
            } catch (StoreException e) {
                log.error("Profile load failed for {}", id, e);
                if (onFail != null) onFail.run();
            }
        });
    }

    public PlayerProfile get(UUID id) {
        return cache.get(id);
    }

    public void update(UUID id, UnaryOperator<PlayerProfile> updater) {
        cache.compute(id, (key, oldProfile) -> {
            if (oldProfile == null) {
                oldProfile = PlayerProfile.newDefault(key);
            }

            PlayerProfile updated = updater.apply(oldProfile);

            if (!updated.equals(oldProfile)) {
                dirty.add(key);
            }

            return updated;
        });
    }

    public void forProfile(UUID id, Consumer<PlayerProfile> action) {
        PlayerProfile profile = cache.get(id);
        if (profile != null) action.accept(profile);
    }

    public void markDirty(UUID id) {
        dirty.add(id);
    }

    public void saveDirtyAll() {
        for (UUID id : dirty) {
            PlayerProfile profile = cache.get(id);
            if (profile == null) {
                dirty.remove(id);
                continue;
            }
            try {
                store.save(profile);
                dirty.remove(id);
            } catch (StoreException e) {
                log.error("Failed to autosave profile {}", id, e);
            }
        }
    }

    public void unload(UUID id) {
        PlayerProfile profile = cache.remove(id);
        dirty.remove(id);
        if (profile != null) {
            try {
                store.save(profile);
            } catch (StoreException e) {
                log.error("Failed to save profile on unload {}", id, e);
            }
        }
    }

    public void shutdown() {
        try {
            saveDirtyAll();
        } finally {
            autosave.shutdown();
            ioPool.shutdown();
        }
    }
}
