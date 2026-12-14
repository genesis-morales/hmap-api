# HMAP API

The REST API for Hotel Manuel Antonio Park. It provides room availability and reservations, authenticates hotel guests and staff, and enforces booking and access rules.

[Project overview and full-stack setup](https://github.com/genesis-morales/hmap-management#readme) · [Frontend repository](https://github.com/genesis-morales/hmap-front#readme)

## Modules

| Module | Responsibility |
| --- | --- |
| Authentication and profiles | Registration, sign-in, password recovery, password changes, and profile updates through `/auth` and `/users/me`. |
| Rooms | Public catalog and availability through `/rooms`. Staff manage inventory and room status. |
| Reservations | Guest bookings and changes, staff-created reservations, the reception calendar, confirmation, check-in, check-out, and cancellation through `/reservations`. |
| Reception and administration | Occupancy at `/panel-reception/occupancy`. Administrators manage accounts through `/users`. |

The API checks staff roles and reservation ownership in addition to authentication. It validates the signing key at startup and checks account status when handling a bearer JWT. Booking transactions lock the room before checking for overlapping dates. [System architecture and booking rules](https://github.com/genesis-morales/hmap-management#architecture)

## Stack

- Java 17 and Spring Boot 3.2.5, with Spring Security, Spring Data JPA, and Spring Mail.
- PostgreSQL with pgJDBC 42.6.2 and Flyway 9.22.3. Spring Boot manages the driver and Flyway versions.
- Auth0 Java JWT 4.5.0 and springdoc OpenAPI 2.6.0, as declared in [pom.xml](pom.xml).

## Run locally

Install JDK 17, Maven 3.9, and PostgreSQL. Create a dedicated local database and an account with permission to apply migrations in that database.

```bash
git clone https://github.com/genesis-morales/hmap-api.git
cd hmap-api
cp .env.example .env
```

In PowerShell, use `Copy-Item .env.example .env` for the copy step. Set these values in the development `.env` file. The default `dev` profile imports it from the working directory.

| Variable | Local development value |
| --- | --- |
| `DATABASE_URL` | A JDBC URL such as `jdbc:postgresql://localhost:5432/hmap`. Use your local database name. |
| `DATABASE_USERNAME` and `DATABASE_PASSWORD` | The local database account and its password. |
| `JWT_SECRET` | A unique random key of at least 32 bytes with no leading or trailing whitespace. Generate one with `openssl rand -base64 32`. |
| `FRONTEND_RESET_URL` | Set `http://localhost:5173/reset-password` for local password recovery. |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and `MAIL_FROM` | Configure a local SMTP sink if you need to exercise email. |
| `IMAGES_BASE_URL` | Optional public base URL for room images. The frontend uses local image fallbacks when a CDN URL is unavailable. |

Keep local secrets in the ignored `.env` file or inject them through environment variables. Start the API from the repository root.

```bash
mvn spring-boot:run
```

Flyway applies the [database migrations](src/main/resources/db/migration/) at startup. The API listens on `http://localhost:8080` by default. Use `/swagger-ui/index.html` for the interactive API reference, `/v3/api-docs` for the OpenAPI document, and `/actuator/health` for service health.

## Testing

```bash
mvn test
```

The Maven suite uses JUnit and Mockito. Its Spring context test uses a separate in-memory H2 database and an ephemeral signing key. Use a disposable local PostgreSQL database to test Flyway and run the frontend integration or browser suites. [Prepare local test fixtures](LOCAL_TEST_FIXTURES.md)

## Deployment

The [Dockerfile](Dockerfile) packages the API and selects the `prod` profile. The [Render service definition](render.yaml) lists the environment variables used at runtime. The development `.env` import belongs to the `dev` profile. [Production verification guide](https://github.com/genesis-morales/hmap-management/blob/main/docs/render-security-check.md)

## Author and license

Génesis Morales · Universidad Estatal a Distancia (UNED), Costa Rica. [MIT license](LICENSE)
