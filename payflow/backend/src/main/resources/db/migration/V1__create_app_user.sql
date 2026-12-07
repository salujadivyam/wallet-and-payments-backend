CREATE TABLE payflow.app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email TEXT NOT NULL CHECK (btrim(email) <> '' AND email = btrim(email)),
    password_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX app_user_email_unique
    ON payflow.app_user (lower(email));

GRANT SELECT ON payflow.app_user TO payflow_app;
GRANT INSERT (email, password_hash) ON payflow.app_user TO payflow_app;