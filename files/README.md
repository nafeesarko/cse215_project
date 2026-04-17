# ShopEasy - Java Shopping Cart System

## Files
- Main.java          → Entry point
- AppState.java      → Singleton data store (users, products, cart, orders)
- Product.java       → Product model
- User.java          → User model
- CartItem.java      → Cart item model
- Order.java         → Order model
- Theme.java         → Colors, fonts, styling helpers
- LoginFrame.java    → Login + Register window
- ShopFrame.java     → Main shop: catalog, cart sidebar, search, filters
- AdminFrame.java    → Admin panel: products CRUD, orders, users, dashboard

## How to Compile & Run

```bash
# 1. Put all .java files in one folder
# 2. Compile
javac *.java

# 3. Run
java Main
```

## Demo Accounts
| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | Admin |
| john     | pass123   | User  |
| jane     | pass123   | User  |

## Coupon Codes
| Code     | Discount |
|----------|----------|
| SAVE10   | 10% off  |
| SAVE20   | 20% off  |
| HALFOFF  | 50% off  |

## Features
- Login / Registration with validation
- 18 products across 5 categories (Electronics, Clothing, Books, Food & Drink, Home)
- Category sidebar filter + search bar + sort (price/name)
- Product detail popup
- Add to cart with quantity selector
- Cart: adjust qty, remove items, clear cart
- Coupon/discount code system
- Order summary + checkout confirmation
- Order history per user
- Admin: Add/Edit/Delete products, view all orders, view users, dashboard stats
- Toast notifications on add-to-cart
- Dark theme UI throughout
