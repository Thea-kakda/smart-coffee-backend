IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'identity')
BEGIN
    EXEC('CREATE SCHEMA [identity]');
END;

CREATE TABLE [identity].[users] (
    user_id uniqueidentifier PRIMARY KEY,
    full_name varchar(150) NOT NULL,
    email varchar(320) NOT NULL,
    normalized_email varchar(320) NOT NULL UNIQUE,
    phone varchar(30),
    preferred_language varchar(10) NOT NULL DEFAULT 'en-US',
    status varchar(20) NOT NULL DEFAULT 'ACTIVE',
    security_version bigint NOT NULL DEFAULT 0,
    created_at datetimeoffset NOT NULL,
    updated_at datetimeoffset NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    CONSTRAINT ck_user_status CHECK (status IN ('ACTIVE', 'DISABLED', 'LOCKED'))
);

CREATE TABLE [identity].[user_credentials] (
    user_id uniqueidentifier PRIMARY KEY REFERENCES [identity].[users](user_id),
    password_hash varchar(max) NOT NULL,
    failed_login_count int NOT NULL DEFAULT 0,
    locked_until datetimeoffset,
    password_changed_at datetimeoffset NOT NULL
);

CREATE TABLE [identity].[roles] (
    role_id uniqueidentifier PRIMARY KEY,
    role_code varchar(60) NOT NULL UNIQUE,
    role_name varchar(120) NOT NULL
);

CREATE TABLE [identity].[permissions] (
    permission_id uniqueidentifier PRIMARY KEY,
    permission_code varchar(120) NOT NULL UNIQUE
);

CREATE TABLE [identity].[role_permissions] (
    role_id uniqueidentifier NOT NULL REFERENCES [identity].[roles](role_id),
    permission_id uniqueidentifier NOT NULL REFERENCES [identity].[permissions](permission_id),
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE [identity].[user_role_assignments] (
    assignment_id uniqueidentifier PRIMARY KEY,
    user_id uniqueidentifier NOT NULL REFERENCES [identity].[users](user_id),
    role_id uniqueidentifier NOT NULL REFERENCES [identity].[roles](role_id),
    store_id uniqueidentifier,
    assigned_at datetimeoffset NOT NULL,
    expires_at datetimeoffset,
    revoked_at datetimeoffset,
    CONSTRAINT ck_assignment_expiry CHECK (expires_at IS NULL OR expires_at > assigned_at)
);

CREATE INDEX ix_assignment_user_store ON [identity].[user_role_assignments](user_id, store_id) WHERE revoked_at IS NULL;

CREATE TABLE [identity].[auth_sessions] (
    session_id uniqueidentifier PRIMARY KEY,
    user_id uniqueidentifier NOT NULL REFERENCES [identity].[users](user_id),
    token_family_id uniqueidentifier NOT NULL,
    refresh_token_hash char(64) NOT NULL UNIQUE,
    expires_at datetimeoffset NOT NULL,
    revoked_at datetimeoffset,
    created_at datetimeoffset NOT NULL,
    CONSTRAINT ck_session_expiry CHECK (expires_at > created_at)
);

CREATE INDEX ix_session_user_active ON [identity].[auth_sessions](user_id, expires_at) WHERE revoked_at IS NULL;



IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = N'identity')
BEGIN
    EXEC('CREATE SCHEMA [identity]');
END;

CREATE TABLE [identity].[users] (
    user_id uniqueidentifier PRIMARY KEY,
    full_name varchar(150) NOT NULL,
    email varchar(320) NOT NULL,
    normalized_email varchar(320) NOT NULL UNIQUE,
    phone varchar(30),
    preferred_language varchar(10) NOT NULL DEFAULT 'en-US',
    status varchar(20) NOT NULL DEFAULT 'ACTIVE',
    security_version bigint NOT NULL DEFAULT 0,
    created_at datetimeoffset NOT NULL,
    updated_at datetimeoffset NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    CONSTRAINT ck_user_status CHECK (status IN ('ACTIVE', 'DISABLED', 'LOCKED'))
);

CREATE TABLE [identity].[user_credentials] (
    user_id uniqueidentifier PRIMARY KEY REFERENCES [identity].[users](user_id),
    password_hash varchar(max) NOT NULL,
    failed_login_count int NOT NULL DEFAULT 0,
    locked_until datetimeoffset,
    password_changed_at datetimeoffset NOT NULL
);

CREATE TABLE [identity].[roles] (
    role_id uniqueidentifier PRIMARY KEY,
    role_code varchar(60) NOT NULL UNIQUE,
    role_name varchar(120) NOT NULL
);

CREATE TABLE [identity].[permissions] (
    permission_id uniqueidentifier PRIMARY KEY,
    permission_code varchar(120) NOT NULL UNIQUE
);

CREATE TABLE [identity].[role_permissions] (
    role_id uniqueidentifier NOT NULL REFERENCES [identity].[roles](role_id),
    permission_id uniqueidentifier NOT NULL REFERENCES [identity].[permissions](permission_id),
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE [identity].[user_role_assignments] (
    assignment_id uniqueidentifier PRIMARY KEY,
    user_id uniqueidentifier NOT NULL REFERENCES [identity].[users](user_id),
    role_id uniqueidentifier NOT NULL REFERENCES [identity].[roles](role_id),
    store_id uniqueidentifier,
    assigned_at datetimeoffset NOT NULL,
    expires_at datetimeoffset,
    revoked_at datetimeoffset,
    CONSTRAINT ck_assignment_expiry CHECK (expires_at IS NULL OR expires_at > assigned_at)
);

CREATE INDEX ix_assignment_user_store ON [identity].[user_role_assignments](user_id, store_id) WHERE revoked_at IS NULL;

CREATE TABLE [identity].[auth_sessions] (
    session_id uniqueidentifier PRIMARY KEY,
    user_id uniqueidentifier NOT NULL REFERENCES [identity].[users](user_id),
    token_family_id uniqueidentifier NOT NULL,
    refresh_token_hash char(64) NOT NULL UNIQUE,
    expires_at datetimeoffset NOT NULL,
    revoked_at datetimeoffset,
    created_at datetimeoffset NOT NULL,
    CONSTRAINT ck_session_expiry CHECK (expires_at > created_at)
);

CREATE INDEX ix_session_user_active ON [identity].[auth_sessions](user_id, expires_at) WHERE revoked_at IS NULL;



-- CREATE SCHEMA IF NOT EXISTS identity;
-- CREATE TABLE identity.users (
--     user_id uuid PRIMARY KEY,
--     full_name varchar(150) NOT NULL,
--     email varchar(320) NOT NULL,
--     normalized_email varchar(320) NOT NULL UNIQUE,
--     phone varchar(30),
--     preferred_language varchar(10) NOT NULL DEFAULT 'en-US',
--     status varchar(20) NOT NULL DEFAULT 'ACTIVE',
--     security_version bigint NOT NULL DEFAULT 0,
--     created_at timestamptz NOT NULL,
--     updated_at timestamptz NOT NULL,
--     version bigint NOT NULL DEFAULT 0,
--     CONSTRAINT ck_user_status 
--     CHECK(status IN ('ACTIVE','DISABLED','LOCKED'))
--     );
-- CREATE TABLE identity.user_credentials (user_id uuid PRIMARY KEY REFERENCES identity.users(user_id),password_hash text NOT NULL,failed_login_count integer NOT NULL DEFAULT 0,locked_until timestamptz,password_changed_at timestamptz NOT NULL);
-- CREATE TABLE identity.roles (role_id uuid PRIMARY KEY,role_code varchar(60) NOT NULL UNIQUE,role_name varchar(120) NOT NULL);
-- CREATE TABLE identity.permissions (permission_id uuid PRIMARY KEY,permission_code varchar(120) NOT NULL UNIQUE);
-- CREATE TABLE identity.role_permissions (role_id uuid NOT NULL REFERENCES identity.roles(role_id),permission_id uuid NOT NULL REFERENCES identity.permissions(permission_id),PRIMARY KEY(role_id,permission_id));
-- CREATE TABLE identity.user_role_assignments (assignment_id uuid PRIMARY KEY,user_id uuid NOT NULL REFERENCES identity.users(user_id),role_id uuid NOT NULL REFERENCES identity.roles(role_id),store_id uuid,assigned_at timestamptz NOT NULL,expires_at timestamptz,revoked_at timestamptz,CONSTRAINT ck_assignment_expiry CHECK(expires_at IS NULL OR expires_at>assigned_at));
-- CREATE INDEX ix_assignment_user_store ON identity.user_role_assignments(user_id,store_id) WHERE revoked_at IS NULL;
-- CREATE TABLE identity.auth_sessions (session_id uuid PRIMARY KEY,user_id uuid NOT NULL REFERENCES identity.users(user_id),token_family_id uuid NOT NULL,refresh_token_hash char(64) NOT NULL UNIQUE,expires_at timestamptz NOT NULL,revoked_at timestamptz,created_at timestamptz NOT NULL,CONSTRAINT ck_session_expiry CHECK(expires_at>created_at));
-- CREATE INDEX ix_session_user_active ON identity.auth_sessions(user_id,expires_at) WHERE revoked_at IS NULL;
