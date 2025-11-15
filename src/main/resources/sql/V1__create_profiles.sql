CREATE TABLE IF NOT EXISTS frontier_profiles (
    uuid  CHAR(36) PRIMARY KEY,
    level INT NOT NULL,
    xp    INT NOT NULL,
    gold  INT NOT NULL,

    INDEX idx_profiles_gold (gold),
    INDEX idx_profiles_level (level)
);