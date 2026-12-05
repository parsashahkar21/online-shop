# SOLID Refactoring Notes

## Before
- Services depended on a concrete `Store` (DIP violation).
- `UserService` owned hashing, validation, and persistence concerns (SRP).
- Payment gateway logic lived inside `PaymentService` (OCP / DIP).
- `ReviewService` depended on the full `OrderService` surface (ISP).
- Product sorting used a hard-coded switch only (limited OCP).

## After

### SRP
- Persistence moved to repository adapters under `persistence`.
- Password hashing extracted to `PasswordHasher` / `Sha256PasswordHasher`.
- Payment charging extracted to `PaymentGateway` / `SimulatedPaymentGateway`.
- Sort strategy registry extracted to `ProductSortPolicy`.
- Composition root is `ShopContext`.

### OCP
- New payment gateways can be plugged in via `PaymentGateway`.
- New hashers via `PasswordHasher`.
- New sort strategies can be registered in `ProductSortPolicy` without editing filter logic.

### LSP
- In-memory repository implementations are drop-in substitutes for their interfaces.
- `SimulatedPaymentGateway` honors the `PaymentGateway` contract used by `PaymentService`.

### ISP
- Narrow repository interfaces (`UserRepository`, `OrderRepository`, ...).
- `ReviewService` depends on `PurchaseVerifier`, not the whole order API.

### DIP
- Application services depend on repository / hasher / gateway abstractions.
- `ShopContext` wires concrete adapters at the edge of the system.

