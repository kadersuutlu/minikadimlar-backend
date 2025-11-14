CREATE TABLE IF NOT EXISTS health_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_health_categories_name ON health_categories(name);

-- add created_at and ensure it is populated for both existing and new rows
ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE health_categories ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
UPDATE health_categories SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;

INSERT INTO health_categories(name) VALUES ('tooth');
INSERT INTO health_categories(name) VALUES ('fever');
INSERT INTO health_categories(name) VALUES ('vaccine');
INSERT INTO health_categories(name) VALUES ('medicine');
