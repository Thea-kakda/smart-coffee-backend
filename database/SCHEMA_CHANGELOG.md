# SMART Coffee & Bakery Schema Changelog

## Purpose

This document records architecture-level schema changes from the supplied PostgreSQL model to the corrected logical model. It is not a Flyway history yet. Flyway migration names will be finalized only after the DBML is approved.

## Baseline: supplied schema

The baseline contains Store, Identity/RBAC, Customer/Staff, Catalog, Customization, Promotions, Cart, Orders, Payments, Receipts, Recipe, Inventory, Expenses, Settings, Favorites, Audit, and Notifications.

## Proposed release 0.1: correctness corrections

### Global changes

- Replace business `timestamp` columns with `timestamptz`.
- Retain local `time` for opening hours and interpret it with `stores.timezone`.
- Replace queryable `json` columns with `jsonb`.
- Add non-negative checks for monetary amounts and balances.
- Add positive checks for quantities.
- Add explicit version columns to mutable high-contention aggregates.
- Add consistent `created_at` and `updated_at` fields.
- Add currency checks for initially supported `USD` and `KHR`.

### Identity and RBAC

- Normalize email and phone before uniqueness checks.
- Extend `auth_sessions` with token family, rotation counter, last-used time, and revocation reason.
- Add active assignment uniqueness for `user_roles`.
- Treat `store_id` as a future logical reference when Identity is extracted.

### Store

- Add unique `(store_id, day_of_week)` to opening hours.
- Add day-of-week and open/close constraints.
- Add latitude and longitude range constraints.

### Catalog and customization

- Move authoritative effective store pricing to `store_product_prices`.
- Keep `store_products` for availability and sold-out state.
- Add composite option/group integrity.
- Add customization min/max checks.
- Keep historical order snapshots even when products are retired.

### Cart and ordering

- Add `AWAITING_PAYMENT` to order state.
- Add `api_idempotency_records` for durable order creation and other critical commands.
- Add positive quantity and non-negative monetary checks.
- Preserve order lines and customization snapshots.
- Keep order state separate from payment/refund state.

### Payment

- Redefine `payments` as the payment obligation/aggregate.
- Add `payment_attempts`.
- Add `payment_provider_callbacks` with unique provider event identity.
- Add `refunds` and `refund_items`.
- Add `payment_reconciliations` for unknown provider results.
- Remove the misleading default payment completion timestamp from pending payments.
- Require provider-side evidence or authorized cash handling before success.

### Promotion and loyalty

- Add `promotion_redemptions` for concurrency-safe limits and discount snapshots.
- Add `loyalty_accounts` and append-only `loyalty_ledger`.
- Treat profile `points_balance` as a cached projection or remove it after migration.

### Recipe and inventory

- Replace mutable product recipe rows with `recipe_versions` and `recipe_version_lines`.
- Add `inventory_reservations` and lines.
- Add `ingredient_lots` for expiry, FEFO allocation, and lot cost.
- Add optimistic version to inventory balances.
- Make stock transaction records append-only.

### Notification

- Keep notification content separate from recipient status.
- Add delivery attempts, retries, provider references, and errors.
- Device token ownership remains with Notification.

### Reliability

- Add `outbox_events` for durable publication.
- Add `consumer_inbox` for idempotent consumption.
- Messages carry event ID, type, version, aggregate ID, correlation ID, causation ID, and occurrence time.

## Proposed release 0.2: operational capability additions

These are implemented only if approved in first-release scope:

- Procurement: suppliers, purchase orders, goods receipts, stock transfers
- POS cash control: registers, cashier shifts, drawer movements
- Kitchen Display: kitchen tickets and ticket items
- Offline POS: durable local-operation receipt and conflict tracking
- Customer privacy: consent history and anonymization request workflow

## Compatibility notes

- Additive tables are backward compatible until application code starts requiring them.
- Changing `timestamp` to `timestamptz` requires a deliberate timezone conversion using the known legacy interpretation.
- Splitting `payments` requires dual-read or controlled cutover if production data already exists.
- Recipe versioning requires creation of an initial version from current `product_recipes`.
- Loyalty ledger migration requires an opening-balance entry for existing points.
- Cross-service foreign keys are retained only while modules share one database.

## Planned Flyway sequence after approval

```text
V1__create_extensions_and_schemas.sql
V2__create_identity_and_rbac.sql
V3__create_store_and_customer.sql
V4__create_catalog_and_customization.sql
V5__create_cart_and_ordering.sql
V6__create_recipe_and_inventory.sql
V7__create_payment.sql
V8__create_promotion_and_loyalty.sql
V9__create_notification.sql
V10__create_expense_setting_audit.sql
V11__create_integration_reliability.sql
V12__create_optional_pos_kitchen_procurement.sql
V13__create_indexes_and_constraints.sql
V14__seed_roles_permissions_and_reference_data.sql
```

Once a migration is released and applied, it must never be edited. Every subsequent change receives a new migration.
