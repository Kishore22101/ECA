# E-Commerce Application (Spring Boot)

Basic e-commerce backend that supports:
- Product catalog
- Shopping cart management
- Payment simulation and order creation

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Data JPA (Hibernate)
- REST APIs
- H2 in-memory database

## Run
1. Ensure Java 17+ and Maven are installed.
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

Application runs at `http://localhost:8080`.

## API Endpoints
### Products
- `GET /api/products`
- `GET /api/products/{id}`

### Cart
- `POST /api/carts` - Create new cart
- `GET /api/carts/{cartId}` - Get cart details
- `POST /api/carts/{cartId}/items` - Add item
- `PUT /api/carts/{cartId}/items/{itemId}` - Update item quantity
- `DELETE /api/carts/{cartId}/items/{itemId}` - Remove item

Example add-item request body:
```json
{
  "productId": 1,
  "quantity": 2
}
```

### Payment Simulation
- `POST /api/payments/process`

Example payment request body:
```json
{
  "cartId": 1,
  "paymentMethod": "card"
}
```

## Notes
- Product inventory is reduced when payment simulation succeeds.
- Once paid, a cart is marked as `CHECKED_OUT` and cannot be modified.
