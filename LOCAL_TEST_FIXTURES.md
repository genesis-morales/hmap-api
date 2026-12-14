# Local test fixtures

The frontend API and browser suites exercise real writes. Run them against a fresh local PostgreSQL database with disposable accounts. The backend Maven suite sets up its own in-memory database and can run independently.

## Prepare a disposable API

1. Create a local database named `hmap_test`. Follow the [API setup](README.md#run-locally) with `DATABASE_URL=jdbc:postgresql://127.0.0.1:5432/hmap_test`, a separate database account, and a new development `JWT_SECRET`.
2. Set `MAIL_HOST=127.0.0.1` and use a local SMTP port. Use a local mail sink if you need to inspect notifications.
3. For the complete frontend suites, use a Cloudinary-shaped fixture base URL such as `https://res.cloudinary.com/hmap-test-fixture/image/upload` for `IMAGES_BASE_URL`. The suites assert the URL format, and the browser test substitutes a local image for the CDN request.
4. Start the API so Flyway creates the schema, roles, and room inventory. V9 retires staff accounts that still have their original installation password hashes. Create new fixture accounts for the tests.

## Provision local accounts

Use your local PostgreSQL role and a private terminal. The example assumes your PostgreSQL installation provides [pgcrypto](https://www.postgresql.org/docs/18/pgcrypto.html) and the local database role can enable it.

```bash
psql -h 127.0.0.1 -U local_role -d hmap_test -v ON_ERROR_STOP=1
```

Generate three distinct disposable passwords. Enter them at the prompts. The statements check the target database and loopback address, then store BCrypt hashes.

```sql
BEGIN;

DO $fixture$
BEGIN
    IF current_database() <> 'hmap_test'
       OR inet_server_addr() IS DISTINCT FROM '127.0.0.1'::inet THEN
        RAISE EXCEPTION 'Expected a disposable local hmap_test database';
    END IF;
END;
$fixture$;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

\prompt 'Local administrator password: ' admin_password
\prompt 'Local receptionist password: ' reception_password
\prompt 'Local guest password: ' guest_password

INSERT INTO users (name, last_name, email, password, role_id, active)
SELECT 'HMAP', 'Fixture', fixture.email, fixture.password_hash, roles.id, TRUE
FROM (
    VALUES
        ('admin@example.invalid', crypt(:'admin_password', gen_salt('bf', 10)), 'ADMINISTRADOR'),
        ('reception@example.invalid', crypt(:'reception_password', gen_salt('bf', 10)), 'RECEPCIONISTA'),
        ('guest@example.invalid', crypt(:'guest_password', gen_salt('bf', 10)), 'CLIENTE')
) AS fixture(email, password_hash, role_name)
JOIN roles ON roles.name = fixture.role_name;

COMMIT;
```

Use the generated credentials in the ignored frontend `.env.test.local` file. [Frontend test commands](https://github.com/genesis-morales/hmap-front#readme)
