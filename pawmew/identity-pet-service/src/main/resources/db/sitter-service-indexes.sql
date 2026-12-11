-- Each sitter may offer one undeleted service per species and service type.
CREATE UNIQUE INDEX IF NOT EXISTS uq_sitter_services_offering
    ON sitter_services (sitter_id, animal_category_id, service_type)
    WHERE deleted_at IS NULL;
