CREATE SCHEMA IF NOT EXISTS organization;
CREATE SCHEMA IF NOT EXISTS customer;

CREATE TABLE organization.stores (
    store_id uuid PRIMARY KEY,
    store_code varchar(30) NOT NULL UNIQUE,
    store_name varchar(150) NOT NULL,
    address text NOT NULL,
    phone varchar(30),
    timezone varchar(64) NOT NULL,
    default_currency char(3) NOT NULL,
    default_language varchar(10) NOT NULL DEFAULT 'en-US',
    active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    version bigint NOT NULL DEFAULT 0
);

ALTER TABLE identity.user_role_assignments
    ADD CONSTRAINT fk_user_role_assignment_store
    FOREIGN KEY (store_id) REFERENCES organization.stores(store_id);

CREATE UNIQUE INDEX ux_active_global_user_role
    ON identity.user_role_assignments(user_id, role_id)
    WHERE store_id IS NULL AND revoked_at IS NULL;

CREATE UNIQUE INDEX ux_active_store_user_role
    ON identity.user_role_assignments(user_id, role_id, store_id)
    WHERE store_id IS NOT NULL AND revoked_at IS NULL;

CREATE TABLE customer.customer_profiles (
    customer_id uuid PRIMARY KEY,
    user_id uuid NOT NULL UNIQUE REFERENCES identity.users(user_id),
    preferred_store_id uuid REFERENCES organization.stores(store_id),
    loyalty_number varchar(40) UNIQUE,
    birth_date date,
    marketing_opt_in boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    version bigint NOT NULL DEFAULT 0
);

INSERT INTO identity.roles(role_id, role_code, role_name)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'CUSTOMER', 'Customer'),
    ('00000000-0000-0000-0000-000000000002', 'SUPER_ADMIN', 'Super Administrator'),
    ('00000000-0000-0000-0000-000000000003', 'ADMIN', 'Administrator'),
    ('00000000-0000-0000-0000-000000000004', 'STORE_MANAGER', 'Store Manager'),
    ('00000000-0000-0000-0000-000000000005', 'CASHIER', 'Cashier'),
    ('00000000-0000-0000-0000-000000000006', 'BARISTA', 'Barista'),
    ('00000000-0000-0000-0000-000000000007', 'KITCHEN_STAFF', 'Kitchen Staff'),
    ('00000000-0000-0000-0000-000000000008', 'BAKERY_STAFF', 'Bakery Staff')
ON CONFLICT (role_code) DO NOTHING;

INSERT INTO organization.stores(store_id,store_code,store_name,address,timezone,default_currency,default_language,active,created_at,updated_at)
VALUES ('10000000-0000-0000-0000-000000000001','BKK1','SMART Coffee BKK1','Phnom Penh','Asia/Phnom_Penh','USD','km-KH',true,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)
ON CONFLICT (store_code) DO NOTHING;
