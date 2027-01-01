-- ============================================================================
-- Portfolio API - Add Hero Background Image URL to Profile (Flyway V3)
-- ============================================================================

ALTER TABLE profile
    ADD COLUMN hero_image_url VARCHAR(500);
