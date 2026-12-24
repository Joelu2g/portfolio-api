-- ============================================================================
-- Portfolio API - Initial PostgreSQL Schema (Flyway V1)
-- ============================================================================

CREATE TABLE user_admin (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(30)  NOT NULL DEFAULT 'ADMIN',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE profile (
    id                  BIGSERIAL PRIMARY KEY,
    full_name           VARCHAR(150) NOT NULL,
    title_fr            VARCHAR(255) NOT NULL,
    title_en            VARCHAR(255) NOT NULL,
    bio_fr              TEXT,
    bio_en              TEXT,
    location            VARCHAR(150),
    availability_status VARCHAR(100),
    cv_url_fr           VARCHAR(500),
    cv_url_en           VARCHAR(500),
    email_public        VARCHAR(150) NOT NULL,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE project (
    id             BIGSERIAL PRIMARY KEY,
    slug           VARCHAR(150) NOT NULL UNIQUE,
    title_fr       VARCHAR(200) NOT NULL,
    title_en       VARCHAR(200) NOT NULL,
    summary_fr     TEXT         NOT NULL,
    summary_en     TEXT         NOT NULL,
    description_fr TEXT,
    description_en TEXT,
    category       VARCHAR(50)  NOT NULL,
    status         VARCHAR(50)  NOT NULL,
    role_fr        VARCHAR(255),
    role_en        VARCHAR(255),
    tech_stack     TEXT,
    github_url     VARCHAR(500),
    live_url       VARCHAR(500),
    image_url      VARCHAR(500),
    is_featured    BOOLEAN      NOT NULL DEFAULT FALSE,
    is_published   BOOLEAN      NOT NULL DEFAULT FALSE,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE experience (
    id             BIGSERIAL PRIMARY KEY,
    organization   VARCHAR(150) NOT NULL,
    role_fr        VARCHAR(200) NOT NULL,
    role_en        VARCHAR(200) NOT NULL,
    start_date     DATE         NOT NULL,
    end_date       DATE,
    is_current     BOOLEAN      NOT NULL DEFAULT FALSE,
    description_fr TEXT,
    description_en TEXT,
    type           VARCHAR(50)  NOT NULL,
    visible        BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE education (
    id            BIGSERIAL PRIMARY KEY,
    institution   VARCHAR(200) NOT NULL,
    degree_fr     VARCHAR(200) NOT NULL,
    degree_en     VARCHAR(200) NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE,
    details_fr    TEXT,
    details_en    TEXT,
    visible       BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INTEGER      NOT NULL DEFAULT 0,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE skill (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    display_order INTEGER      NOT NULL DEFAULT 0,
    visible       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_skill_name_category UNIQUE (name, category)
);

CREATE TABLE project_skill (
    project_id BIGINT NOT NULL,
    skill_id   BIGINT NOT NULL,
    PRIMARY KEY (project_id, skill_id),
    CONSTRAINT fk_project_skill_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_skill_skill   FOREIGN KEY (skill_id)   REFERENCES skill (id)   ON DELETE CASCADE
);

CREATE TABLE social_link (
    id            BIGSERIAL PRIMARY KEY,
    platform      VARCHAR(100) NOT NULL,
    url           VARCHAR(500) NOT NULL,
    icon          VARCHAR(100),
    visible       BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INTEGER      NOT NULL DEFAULT 0
);

CREATE TABLE contact_message (
    id           BIGSERIAL PRIMARY KEY,
    sender_name  VARCHAR(150) NOT NULL,
    sender_email VARCHAR(150) NOT NULL,
    subject      VARCHAR(255) NOT NULL,
    message      TEXT         NOT NULL,
    is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
    is_archived  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE analytics_event (
    id         BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(50)  NOT NULL,
    page_path  VARCHAR(255),
    project_id BIGINT,
    ip_hash    VARCHAR(64),
    user_agent VARCHAR(500),
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_analytics_event_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE SET NULL
);

-- Indexes
CREATE INDEX idx_project_published_order ON project (is_published, display_order);
CREATE INDEX idx_project_category ON project (category);
CREATE INDEX idx_project_skill_skill_id ON project_skill (skill_id);
CREATE INDEX idx_experience_visible_order ON experience (visible, display_order, start_date DESC);
CREATE INDEX idx_education_visible_order ON education (visible, display_order, start_date DESC);
CREATE INDEX idx_skill_category_order ON skill (category, display_order);
CREATE INDEX idx_contact_message_status_created ON contact_message (is_archived, is_read, created_at DESC);
CREATE INDEX idx_analytics_event_type_created ON analytics_event (event_type, created_at DESC);
CREATE INDEX idx_analytics_event_project_id ON analytics_event (project_id);
