# Shop App (Spring Boot + MySQL + React)

## You need
Java 17 or newer, Maven, Node.js 18 or newer, MySQL 8 (optional, see below).

## Run

1. Backend: set your MySQL username and password in
   `backend/src/main/resources/application.properties`, then:

       cd backend
       mvn spring-boot:run

   Without MySQL:

       mvn spring-boot:run -Dspring-boot.run.profiles=h2

2. Frontend (second terminal):

       cd frontend
       npm install
       npm run dev

3. Open http://localhost:5173

## Logins
- Admin: `admin@shop.com` / `Admin@123` (Admin Login tab). Change it in application.properties before first run.
- User: register on the New User tab.

## Features
**Admin:** all order history, mark delivered or cancelled, block and unblock users,
festival/offer ads with dates, add and edit restaurants, see each restaurant's items,
add products and change prices.

**User:** offer banners, 8 categories with prices, cart, OTP confirmation,
Cash on Delivery or PhonePe (demo), own order history.

## Main APIs
| Path | Use |
|---|---|
| POST /api/auth/register, /api/auth/user/login, /api/auth/admin/login | Accounts |
| GET /api/catalog/products, /api/catalog/ads | Shop data |
| POST /api/orders, POST /api/orders/{id}/verify | Order and OTP |
| /api/admin/** | Admin only |

## Before real use
- **OTP:** printed in the backend console and, in demo mode, shown on screen. Connect an SMS
  provider in `OrderController`.
- **PhonePe:** demo only, no money moves. A real integration needs a PhonePe merchant account and
  their payment gateway, with payment confirmed server to server.
- Set `app.demo=false`, change the admin password, use HTTPS.
