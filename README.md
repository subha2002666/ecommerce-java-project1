# E-Commerce Full Stack Project

A Java 21 / Spring Boot 4 storefront with customer accounts, seller-admin accounts, and a single configured head administrator.

## Run locally

```bash
mvn spring-boot:run
```

Open `http://localhost:8080`. The demo uses an in-memory H2 database by default and seeds sample products at first startup. Configure `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_DRIVER` for a persistent database.

## Accounts and roles

- **Customer:** Create an account from `/register.html`, then use **Customer** on the login page. Customers can browse products, add to cart, place orders, and view their own orders.
- **Seller / Admin:** Seller accounts are customers approved by the head administrator. The head admin can grant access in `/admin.html` using the registered customer's email. Approved sellers use **Seller / Admin** at login and can add products; new products immediately appear in the public storefront.
- **Head Admin:** The only head-admin email defaults to `subhannamaji@gmail.com` and is configured by `HEAD_ADMIN_EMAIL`. Set a strong `HEAD_ADMIN_PASSWORD` secret before starting. If the matching user already exists, startup promotes that account to `HEAD_ADMIN`; if not, startup creates it when a non-empty password is configured. The head admin signs in through **Seller / Admin**, can add products, and can approve seller accounts. Do not commit the password to source control.

The Admin link is shown only to signed-in ADMIN/HEAD_ADMIN accounts. Backend controller checks also enforce roles; hiding the page link is not treated as the security boundary. Regular customers cannot create an admin role through registration or by choosing Admin at login.

## Password reset email

Configure SMTP in deployment secrets using `SMTP_HOST`, `SMTP_PORT` (default 587), `SMTP_USERNAME`, `SMTP_PASSWORD`, optional `MAIL_FROM`, and `APP_BASE_URL`. Reset tokens expire after 30 minutes and are single-use. Email reset requests intentionally return a generic message for known and unknown addresses.

## Request flow

Browser pages in `src/main/resources/static` use JavaScript `fetch()` calls to REST controllers. Controllers use services (`ProductService`, `CartService`, `OrderService`, `AuthService`) which use Spring Data repositories to access the database. Checkout validates stock, creates an order, reduces stock, and empties the cart. This demo records orders but does not process payments.
