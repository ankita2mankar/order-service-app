# Order Service App

A small order-management service used as a training sandbox for **AI-assisted
debugging and repository investigation with MCP**.

It models a very small shop: products, customers, coupons, stock, and orders.
When an order is placed it is priced, discounted, and saved.

## What's in here

```
src/main/java/com/rsl/orderservice
├── App.java            # entry point – runs a few order scenarios
├── model/              # Product, Customer, Coupon, Order, OrderItem, ...
├── repository/         # in-memory stores
├── service/            # the business logic
└── util/               # logging setup
```

> Note: this README is intentionally light. Part of the exercise is to explore the
> codebase yourself and work out how the pieces fit together.
