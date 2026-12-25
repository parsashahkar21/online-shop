# Online Shop — Domain Model and Design

## Scope
Phase 1 part 2 implementation aligned with the 36 user stories / 24 domain stories from phase 1 part 1
(`Domain_Story_Final.pdf`): registration, login/logout, password reset, profile and addresses,
catalog browse/search/filter/sort, cart, checkout, payment success/failure with retry,
order history, reviews/ratings, and admin product/inventory/order management.

## Architecture
- `model`: entities, value objects, enums and domain rules. No dependency on other layers.
- `service`: use-case coordination depending on repository/security/payment abstractions.
- `repository` + `persistence`: ports and in-memory adapters.
- `security` / `payment` / `catalog`: hasher, gateway, sort policy.
- `config.ShopContext`: composition root.
- `cli`: terminal presentation.
- Main constructs ShopCli with services from ShopContext. Services depend on ports and the domain. In-memory adapters implement the ports.

## Domain classification
**Entities:** User, Product, Cart, CartItem, Order, Category, Payment, Review, PasswordResetToken.

**Value objects:** Money, Address, ProductQuery, OrderItem (immutable line snapshot).

**Enumerations:** Role, OrderStatus, PaymentStatus, SortBy.

## Relationships
| Source | Target | Cardinality | Meaning |
|---|---|---|---|
| User | Address | 1 -> 0..* | Address book |
| User | Cart | 1 -> 0..1 | Lazy cart |
| Cart | CartItem | 1 -> 0..* | Composition |
| CartItem | Product | * -> 1 | By product id |
| Category | Product | 1 -> 0..* | Category id |
| User | Order | 1 -> 0..* | Owner id |
| Order | OrderItem | 1 -> 1..* | Snapshots |
| Order | Address | 0..* -> 1 | Shipping snapshot |
| Order | Payment | 1 -> 0..* | Gateway attempts |
| User | Review | 1 -> 0..* | Author id |
| Product | Review | 1 -> 0..* | Target product |
| User | PasswordResetToken | 1 -> 0..1 | Active reset |

## User stories to operations
| Stories | Service operation |
|---|---|
| 1 | `UserService.register` |
| 2 | `UserService.login` |
| 3 | CLI logout (clears session) |
| 4 | `UserService.requestPasswordReset` / `resetPassword` |
| 5, 6 | `viewProfile` / `updateProfile` / `changePassword` |
| 7 | `addAddress` / `updateAddress` / `removeAddress` / `listAddresses` |
| 8, 9, 13, 14 | `listActive` / `listCategories` / `byCategory` / `require` |
| 10, 11, 12 | `ProductService.filter(ProductQuery)` |
| 15 | `CartService.addOrUpdate` |
| 16, 17 | `get` / `setQuantity` / `total` |
| 18 | `removeItem` |
| 19 | `clear` |
| 20, 21, 22 | `checkout` / `checkoutWithSavedAddress` |
| 23, 25 | `PaymentService.pay(..., true)` |
| 24, 25 | `PaymentService.pay(..., false)` then retry |
| 26, 27 | `byUser` / `requireOwned` |
| 28, 29 | `listAll` / `setStock` / `restock` |
| 30, 31 | `ReviewService.submit` |
| 32 | `ReviewService.byProduct` |
| 33 | `ProductService.add` / `createCategory` |
| 34 | `updateProduct` |
| 35 | `deactivate` / `activate` |
| 36 | `listAll` / `ship` / `deliver` |

## State machines
**Order:** `PLACED --pay--> PAID --ship--> SHIPPED --deliver--> DELIVERED`;
`PLACED|PAID --cancel--> CANCELLED`.

**Order payment status:** starts `PENDING`; failed attempt -> `FAILED` (retry allowed while order is `PLACED`);
success -> `SUCCESS`; cancel after pay -> `REFUNDED`. Each immutable Payment records one SUCCESS or FAILED attempt.

## Rules
- Unique email and phone; password length >= 8; password hash never shown in CLI.
- Inactive products cannot be purchased; order history keeps snapshots.
- Cart merge on duplicate product; quantity cannot exceed stock.
- Order total is system-computed; payment amount must match order total.
- Review requires prior paid/shipped/delivered purchase; rating 1..5; comment <= 500 chars.
- Search keyword <= 100 chars; filter prices non-negative; min rating 1..5.
- In-memory only; data lost on exit.
