-- Hibernate creates the tables first. PostgreSQL partial indexes enforce
-- uniqueness only for accounts that have not been soft-deleted.
CREATE UNIQUE INDEX IF NOT EXISTS uq_users_email_active
    ON users (email) WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_users_phone_active
    ON users (phone) WHERE deleted_at IS NULL;
