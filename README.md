# Online Shop

Terminal-based online shop in Java 17+ (in-memory). Course project: Software Design Phase 2.

## Team
| Name | Student ID | Focus |
|---|---|---|
| Parsa Shahkar | 40213422 | SOLID refactor, repositories, payment/security, tests, class/component/deployment diagrams |
| Paniz Roozegar | 40213417 | Object/activity/sequence diagrams, design document, README, Git workflow |

## Features
- Auth: register, login/logout, password reset
- Profile and address book
- Catalog: list, categories, search/filter/sort
- Cart, checkout, simulated payment (success/fail + retry)
- Orders, reviews, admin product/inventory/order ops

## Architecture (SOLID)
```
cli/          presentation
service/      use cases (depend on abstractions)
model/        domain
repository/   persistence ports
persistence/  in-memory adapters
security/     PasswordHasher
payment/      PaymentGateway
catalog/      ProductSortPolicy
config/       ShopContext composition root
```

## Run
```bash
chmod +x run.sh
./run.sh          # interactive CLI
./run.sh --test   # smoke tests
```

Optional Maven:
```bash
mvn compile
mvn exec:java
```

## Demo accounts
- Admin: `admin@shop.local` / `admin12345` / phone `09000000000`
- Register a customer from menu option 1

## Docs
- `docs/design-document.pdf` — design document (UML + SOLID notes)
- `docs/diagrams/*.mmd` — Mermaid UML sources
- `docs/DOMAIN_MODEL.md` — domain notes
- `docs/SOLID_REFACTOR.md` — refactor summary

## Git workflow
- `main` — release
- `develop` — integration
- `member-1` / `member-2` — personal branches
- `feature/*` — feature branches from personal branches, then merge into personal, then into `develop`
