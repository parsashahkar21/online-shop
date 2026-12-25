# Design decisions

The starting snapshot already contained repository adapters, a password hasher,
a payment gateway and a sort registry. The changes here address order handling
and make the gateway contract explicit.

| Principle | Decision | How to check |
| --- | --- | --- |
| SRP | OrderInventory quotes lines and prepares changes to stock. Order validates transitions. OrderService coordinates the two. | OrderInventoryTest exercises stale stock, a rejected return, retry and double cancellation. |
| OCP | Supply a different PaymentGateway through ShopContext.create. ProductSortPolicy accepts comparator mappings for existing SortBy keys. | PaymentContractTest injects a gateway without changing PaymentService. A new menu sort key still requires extending SortBy. |
| LSP | Synchronous gateways must return a nonblank reference and SUCCESS or FAILED. Invalid results are rejected before storage. | Compare PaymentContractTest with the simulator flow in ShopSmokeTest. |
| ISP | PaymentOrders exposes two queries. PurchaseVerifier exposes one eligibility check. | PaymentService and ReviewService cannot invoke shipping through these interfaces. |
| DIP | ShopContext binds payment, security and repository interfaces to concrete implementations. | Inspect the constructor arguments selected in ShopContext.create. |

## Storage assumptions

The CLI processes one operation at a time. In-memory repositories share live
objects. Stock validation followed by a prepared update is safe under those
conditions. A concurrent or durable implementation needs a transaction covering
stock, order and payment state. A payment record preserves the result of the
original attempt. A later simulated refund changes the order's payment status.
