-- ============================================================================
-- Portfolio API - Add optional architecture diagram to Project (Flyway V4)
-- ============================================================================

ALTER TABLE project
    ADD COLUMN architecture_diagram TEXT;
