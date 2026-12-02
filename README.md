# E-Commerce Full Stack Project

A Java 21 / Spring Boot 4 storefront with customer accounts, seller-admin accounts, and one configured head administrator.

## Run locally

```bash
mvn spring-boot:run
```

Open `http://localhost:8080`. The demo uses in-memory H2 by default and seeds sample products. Configure `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_DRIVER` for a persistent database.

## Account roles and head-admin login

- **Customer:** Register at `/register.html`, choose **Customer** at login, then browse, add products to cart, place orders, and view your own orders.
- **Seller / Admin:** The head admin approves an already registered customer from the dashboard. The approved seller chooses **Seller / Admin** at login and can add/manage their own products. Their products appear in the public shop.
- **Head Admin:** Uses the same **Seller / Admin** login choice. The app recognizes the configured owner email and matching password, then opens the head-admin dashboard. The default owner email is `subhannamaji@gmail.com`; `HEAD_ADMIN_EMAIL` can override it. The first run creates this account only if `HEAD_ADMIN_PASSWORD` is configured. On subsequent startup, a configured password updates the existing account password and enforces the head-admin role. Other head-admin roles are downgraded so only the configured email remains head admin.

Set `HEAD_ADMIN_PASSWORD` as a secret environment variable in your host (or local shell); do not put a real password in this file or commit it. Since the password was shared in chat, treat it as exposed and use a new strong password before deployment. For local PowerShell, set `$env:HEAD_ADMIN_PASSWORD` before starting `mvn spring-boot:run`; for macOS/Linux, export `HEAD_ADMIN_PASSWORD` first.

## Head-admin dashboard

The head-admin dashboard at `/admin.html` shows overall customers, approved sellers, product count, total orders, recorded revenue, and orders for a selected day. Daily order details include customer information and the seller associated with each product line. Seller list shows each approved seller and their number of products. Seller accounts only manage their own products; customer accounts cannot use admin APIs. Backend session checks protect seller and head-admin operations.

This sample app records orders but does not process payments. Revenue figures are totals of recorded orders, not payment-processor settlements. Products created before seller ownership tracking will be shown as the ShopSphere seed inventory.

## Password-reset email

Configure SMTP through `SMTP_HOST`, `SMTP_PORT` (default 587), `SMTP_USERNAME`, `SMTP_PASSWORD`, optional `MAIL_FROM`, and `APP_BASE_URL`. Reset tokens expire after 30 minutes and are single-use.
