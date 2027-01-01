-- ============================================================================
-- Portfolio API - Auth Refresh & Revoked Access Tokens (Flyway V2)
-- ============================================================================

CREATE TABLE refresh_token (
    id                   BIGSERIAL PRIMARY KEY,
    user_admin_id        BIGINT      NOT NULL,
    token_hash           VARCHAR(64) NOT NULL,
    family_id            UUID        NOT NULL,
    expires_at           TIMESTAMP   NOT NULL,
    revoked              BOOLEAN     NOT NULL DEFAULT FALSE,
    revoked_at           TIMESTAMP,
    replaced_by_token_id BIGINT,
    created_at           TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_refresh_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_token_user_admin FOREIGN KEY (user_admin_id)
        REFERENCES user_admin (id) ON DELETE CASCADE,
    CONSTRAINT fk_refresh_token_replaced_by FOREIGN KEY (replaced_by_token_id)
        REFERENCES refresh_token (id) ON DELETE SET NULL
);

CREATE INDEX idx_refresh_token_user_id ON refresh_token (user_admin_id);
CREATE INDEX idx_refresh_token_family_id ON refresh_token (family_id);
CREATE INDEX idx_refresh_token_expires_at ON refresh_token (expires_at);

CREATE TABLE revoked_auth_token (
    id            BIGSERIAL PRIMARY KEY,
    jti           VARCHAR(64) NOT NULL,
    user_admin_id BIGINT      NOT NULL,
    expires_at    TIMESTAMP   NOT NULL,
    revoked_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason        VARCHAR(50),

    CONSTRAINT uq_revoked_auth_token_jti UNIQUE (jti),
    CONSTRAINT fk_revoked_auth_token_user_admin FOREIGN KEY (user_admin_id)
        REFERENCES user_admin (id) ON DELETE CASCADE
);

CREATE INDEX idx_revoked_auth_token_user_id ON revoked_auth_token (user_admin_id);
CREATE INDEX idx_revoked_auth_token_expires_at ON revoked_auth_token (expires_at);
