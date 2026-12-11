# Real-Time Invoice & Billing Software

Java 8 + Spring Boot 2.7 + Spring Data JPA + PostgreSQL project based on the uploaded ER diagram.

## Tables/entities (16 tables shown in the supplied diagram)
Company, Customer, Subscription, SubscriptionAddon, Addon, UsageRecord, Invoice,
InvoiceSubscription, InvoiceItem, Payment, PaymentAllocation, CreditNote,
TaxComponent, NotificationLog, BillingJob, BillingJobItem.

## Run locally
1. Install JDK 8, Maven and PostgreSQL.
2. Create database:
   `CREATE DATABASE invoice_billing;`
3. Edit `src/main/resources/application.properties` and set your PostgreSQL username/password.
4. Run:
   `mvn spring-boot:run`
5. Hibernate creates/updates tables using `spring.jpa.hibernate.ddl-auto=update`.

## Sample API endpoints
- POST `/api/companies`
- GET `/api/companies`
- POST `/api/customers`
- GET `/api/customers`
- GET `/api/customers/{id}`
- DELETE `/api/customers/{id}`
- POST `/api/invoices`
- GET `/api/invoices`
- GET `/api/invoices/{id}`

## Important notes
- The entities use JPA relationships and PostgreSQL identity-generated primary keys.
- Create the referenced Company before creating a Customer, and create the referenced Customer before creating an Invoice.
- For production, use DTOs rather than returning JPA entities directly, add validation, authentication, service-layer transactions, database migrations (Flyway/Liquibase), and avoid exposing lazy-loaded entity graphs.
- The schema follows the entities and columns visible in the supplied ER diagram. Confirm exact column lengths, precision, indexes, uniqueness and optionality with the original database specification before production deployment.
