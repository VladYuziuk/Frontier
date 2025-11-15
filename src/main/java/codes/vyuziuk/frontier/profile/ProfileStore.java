package codes.vyuziuk.frontier.profile;

import java.util.UUID;

public interface ProfileStore {
    PlayerProfile loadOrCreate(UUID id) throws StoreException;
    void save(PlayerProfile profile) throws StoreException;
}
