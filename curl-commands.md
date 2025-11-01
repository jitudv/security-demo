# Auth Service with API Gateway - CURL Commands

## 1. Login (Get Token)
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'

## 2. Create User (Admin Only)
curl -X POST http://localhost:8080/admin/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" \
  -d '{
    "username": "newuser",
    "password": "password123",
    "email": "newuser@example.com",
    "mobileNumber": "1234567890",
    "roles": ["TRADER"]
  }'

## 3. Delete User (Admin Only)
curl -X DELETE http://localhost:8080/admin/users/USER_ID \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"

## 4. Access User Routes (USER/TRADER role required)
curl -X GET http://localhost:8080/user/profile \
  -H "Authorization: Bearer YOUR_USER_TOKEN"

## 5. Access Trading Routes (TRADER role required)
curl -X GET http://localhost:8080/trading/positions \
  -H "Authorization: Bearer YOUR_TRADER_TOKEN"

## 6. Access Product Routes (TRADER role required)
curl -X GET http://localhost:8080/products \
  -H "Authorization: Bearer YOUR_TRADER_TOKEN"

## 7. Validate Token
curl -X POST http://localhost:8080/auth/validate \
  -H "Authorization: Bearer YOUR_TOKEN"

## 8. Logout
curl -X POST http://localhost:8080/auth/logout \
  -H "Authorization: Bearer YOUR_TOKEN"

## 9. Public Routes (No authentication required)
curl -X GET http://localhost:8080/public/info

# Example Admin Token (replace with actual token from login):
# "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGUiOiJbQURNSU5dIiwiaWF0IjoxNzUyOTY2MDMxLCJleHAiOjE3NTI5Njk2MzF9.i2MFmWacAXXRkO499ZxFod8O88E5kiKjnKhbskfAAPU"
