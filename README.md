# Saluro

Saluro is a prototype of a payment system. You register with a username and a password only, send credits to other users, and move money in and out with one-time codes.

It was the diploma project of a team of three at HTL Wien West. I (Miodrag Obradovic) worked on the backend, set up the server and connected the frontend to the backend. This repository is a cleaned-up copy with the latest version of the code.

It is a school project and was never meant to handle real money.

## Built with

| Part | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5 (Web, Security, Data JPA, Validation) |
| Database | MariaDB 11, migrations with Flyway |
| Login | JWT, passwords hashed with BCrypt |
| Frontend | HTML, CSS and JavaScript without a framework, served by nginx |
| Tests | JUnit 5, Mockito, MockMvc, H2 |
| Running it | Docker Compose |

## How it works

- **Transfers:** both balances and the history entry are written in one serializable database transaction, so a transfer happens completely or not at all.
- **Deposits:** an admin creates a code for an amount. The first user to redeem it gets the credits.
- **Withdrawals:** a user turns credits into a code. An admin can pay it out, or another user can redeem it. The full code is shown once, and after that only its last four characters.
- **Admin rights:** they are checked on the server for every admin request, not only hidden in the interface.

[docs/architecture.md](docs/architecture.md) has the database tables, the API and the security decisions.

## Run it

You need Docker with Compose.

```bash
cp .env.example .env     # then fill in the empty values
docker compose up --build
```

Open http://localhost:5500 and log in with the admin account from your `.env`, or register a new user. There are no default passwords.

`docker compose down` stops it, and `docker compose down -v` also deletes the database.

## Tests

```bash
cd backend
mvn test
```

The tests use an in-memory database, so they need neither Docker nor MariaDB.
