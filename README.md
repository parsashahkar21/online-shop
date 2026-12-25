# Online Shop

A single-session Java 17 terminal shop for Software Design, phase 2. Customers
can register, manage addresses, search products, order, retry a simulated
payment and review purchases. Administrators manage the catalog and fulfillment.

[Design report](docs/design-document.pdf) · [Domain rules](docs/DOMAIN_MODEL.md) · [SOLID decisions](docs/SOLID_REFACTOR.md)

| Team member | Student ID | Branch | Focus |
| --- | --- | --- | --- |
| Parsa Shahkar (@parsashahkar21) | 40213422 | member-1 | Inventory, payment contracts, build and regression checks |
| Paniz Roozegar (@paniizz) | 40213417 | member-2 | CLI validation, checkout scenario, UML and documentation |

## Run and verify

Use Bash and JDK 17 or newer. Set JAVA_HOME to the JDK root if necessary.
No database, payment account or external Java dependencies are required.

```bash
./run.sh
./run.sh --test
```

The test command compiles for Java 17 and runs each standalone test under
`src/test/java`. A failing check returns a nonzero exit status. With Maven,
`mvn compile exec:java` starts the app. Use the script for the full test suite.

## Reproduce the checkout example

1. Register (1), log in (2), then add a shipping address (8).
2. List products (9). Copy the Java Handbook UUID and add two copies (14).
3. Check out (19), select saved address (2), index 0. Copy the order UUID.
4. Pay (22) with `fail`, then repeat with `ok` for the same order. Inspect
   details (21). The total is 500000.00 and stock is now 13.
5. Submit a five-star review (24). For shipping, log out (3) and sign in as
   `admin@shop.local` with `admin12345`. Use 31 to list orders, 32 to ship
   and 33 to deliver. Exit with 0.

All data resets on exit. Use demo credentials only. The password hash, printed
reset code and local gateway are classroom simulations.

## Source layout

Under `src/main/java/ir/ac/shop`, Main seeds the catalog and starts the CLI.

| Package | Responsibility |
| --- | --- |
| cli, config | Terminal interaction and dependency wiring |
| model | Entities, snapshots, amounts and state transitions |
| service | User, catalog, cart, order, payment and review use cases |
| repository, persistence | Storage contracts and in-memory adapters |
| security, payment, catalog | Password hashing, gateway and sort strategies |

## Rebuild the design document

The [six TikZ sources](docs/diagrams/) are included directly in
[design-document.tex](docs/design-document.tex). With TeX Live including
TikZ and Source Sans Pro, run from the project root:

```bash
(cd docs && pdflatex -halt-on-error design-document.tex)
```

## Collaboration

Start a feature from the responsible member branch. Open a PR into that
personal branch, then a PR from the personal branch to develop. The other
member reviews and approves the latter before merge. Run the full suite on
the integrated tree and open a release PR from develop to main. Preserve
individual commits with merge commits. Do not send features directly to
develop or main.

Use English imperative subjects of at most 72 characters with an allowed
prefix (init, feat, fix, style, refactor, docs or chore). Keep each commit
focused on one change and its tests.
