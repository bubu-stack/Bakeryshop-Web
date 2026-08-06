# Bakeryshop E-Commerce Web Application

A responsive bakery ordering website built with Java Servlets, MySQL, JDBC, HTML, CSS and JavaScript.

Users can browse and filter bakery products, view product details, select items and quantities, place an order, and retrieve earlier orders using their email address.

## Project Overview

This educational project demonstrates a small full-stack web application. The browser interface collects customer and product selections, Jakarta Servlets process requests, and JDBC stores and retrieves data from a MySQL database.

No real payments are processed.

## Features

- Browse six bakery products
- Filter products by category
- Filter products by maximum price
- View product descriptions in a modal
- Add a product and selected quantity from the modal
- Select or deselect products before checkout
- Adjust quantities before placing an order
- Collect customer name, email and phone number
- Display an itemised order confirmation
- Store customers, orders and order items in MySQL
- Automatically deduct purchased quantities from database stock
- Retrieve previous orders by customer email
- Open the current session's order history through the saved email
- Display a responsive product catalogue and order form

## Technologies Used

- Java
- Jakarta Servlet API
- Apache Tomcat 10
- MySQL
- MySQL Connector/J 9.6.0
- JDBC
- HTML
- CSS
- JavaScript

## Application Flow

1. The product catalogue displays the available bakery items.
2. The user can filter products or open a product-details modal.
3. The user selects products, adjusts quantities and enters customer details.
4. `EshopOrderServlet` validates the selection, creates the database records and deducts stock.
5. The application displays the submitted order confirmation.
6. `OrderHistoryServlet` retrieves all stored order items associated with an entered email address.
7. `MyOrdersServlet` uses the email saved in the current HTTP session and redirects to that email's history.

## Project Structure

```text
Bakeryshop-Web/
├── .gitignore
├── README.md
├── eshopquery.html
├── orderhistory.html
├── css/
│   └── theme.css
├── database/
│   └── schema.sql
├── images/
│   ├── choco-chip-cookie.svg
│   ├── fudgy-brownie.svg
│   ├── matcha-cookie.svg
│   ├── red-velvet-cupcake.svg
│   ├── vanilla-cupcake.svg
│   └── walnut-brownie.svg
├── screenshots/
│   ├── cart-checkout.png
│   ├── homepage.png
│   ├── order-confirmation.png
│   ├── order-history.png
│   └── product-modal.png
└── WEB-INF/
    ├── Config.example.properties
    ├── Config.properties
    ├── classes/
    │   ├── DatabaseConfig.java
    │   ├── EshopOrderServlet.java
    │   ├── MyOrdersServlet.java
    │   └── OrderHistoryServlet.java
    └── lib/
        └── mysql-connector-j-9.6.0.jar
```

`WEB-INF/Config.properties` and compiled `.class` files are local-only and are excluded by `.gitignore`.

## Prerequisites

Install the following software before running the project:

- Java Development Kit (JDK)
- Apache Tomcat 10
- MySQL Server
- MySQL Workbench or another MySQL client

## Database Setup

1. Start MySQL Server.
2. Open MySQL Workbench or another MySQL client.
3. Open and run:

   ```text
   database/schema.sql
   ```

The script creates the `bakeryshop` database, the required tables and six sample product records.

The database contains:

| Table | Purpose |
|---|---|
| `products` | Stores product details, prices and available stock |
| `customers` | Stores customer contact details |
| `orders` | Stores each order and its customer |
| `order_items` | Stores the products, quantities and prices within each order |

> Running the entire script resets these four tables and deletes any existing customer and order records in them.

## Configuration

1. In the `WEB-INF` folder, make a copy of:

   ```text
   Config.example.properties
   ```

2. Rename the copy:

   ```text
   Config.properties
   ```

3. Enter your local MySQL username and password:

   ```properties
   db.url=jdbc:mysql://localhost:3306/bakeryshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Singapore
   db.user=YOUR_MYSQL_USERNAME
   db.password=YOUR_MYSQL_PASSWORD
   ```

`Config.properties` is intentionally excluded from Git. Do not commit it or place real credentials in Java source files.

## Compile the Servlets

The repository keeps Java source files but does not commit compiled `.class` files because they are generated build output.

From the repository root on Windows, compile the servlet classes using the Servlet API supplied by your Tomcat installation:

```bat
javac -cp "C:\PATH\TO\apache-tomcat-10\lib\servlet-api.jar" -d WEB-INF\classes WEB-INF\classes\*.java
```

Replace `C:\PATH\TO\apache-tomcat-10` with your actual Tomcat folder.

The command creates local `.class` files inside `WEB-INF\classes`. Git ignores them.

## Run the Application

1. Complete the database and configuration steps above.
2. Compile the servlet classes.
3. Deploy the `Bakeryshop-Web` folder as a Tomcat web application.
4. Start Tomcat.
5. Open:

   ```text
   http://localhost:8080/Bakeryshop-Web/eshopquery.html
   ```

The port and application context may differ according to your Tomcat configuration. For example, a context named `bakeryshop` on port `9999` uses:

```text
http://localhost:9999/bakeryshop/eshopquery.html
```

## Screenshots

### Product Catalogue

![Product catalogue](screenshots/homepage.png)

### Product Details

![Product-details modal](screenshots/product-modal.png)

### Product Selection and Checkout

![Product selection and checkout form](screenshots/cart-checkout.png)

### Order Confirmation

![Submitted order confirmation](screenshots/order-confirmation.png)

### Order History

![Order history retrieved by email](screenshots/order-history.png)

## Input Validation

The current browser interface:

- Requires a customer name, email address and phone number
- Uses the HTML `email` input type for basic browser validation
- Requires the phone number to contain at least eight digits
- Prevents submission without at least one selected product
- Restricts quantity inputs to at least one and no more than the displayed stock

The servlet also caps an ordered quantity at the stock quantity read from MySQL.

This remains educational-level validation and is not sufficient for a production e-commerce system.

## Order History Behaviour

After an order is submitted, the application displays that order's ID, products, quantities, unit prices, line totals and overall total.

The separate order-history page retrieves all previous order items associated with an entered email address. The **My Order History** link uses the email stored in the current HTTP session.

Order history is email-based and is not protected by a login system.

## What I Learned

- Handling HTTP requests and responses with Java Servlets
- Connecting Java to MySQL through JDBC
- Designing related customer, order and product tables
- Using SQL transactions and prepared statements
- Passing information between a browser interface, servlet backend and database
- Tracking a customer's email in an HTTP session
- Applying client-side and server-side input checks
- Separating database credentials from source code
- Preparing and documenting a project for GitHub

## Known Limitations

- There is no user registration or login system
- Anyone who knows an email address may be able to retrieve its associated orders
- The product catalogue and displayed stock values are hard-coded in JavaScript rather than loaded from MySQL
- Displayed stock can become outdated after orders reduce database stock
- Existing customer names and phone numbers are not updated when the same email is used again
- Submitted orders cannot be edited or cancelled
- Online payment processing is not included
- There is no administrator dashboard
- Automated tests have not been added
- Validation and error handling are suitable for learning purposes, not production use

## Future Improvements

- Add user registration, login and secure password hashing
- Protect order history with authenticated user accounts
- Load product details and live stock values from MySQL
- Update customer details when returning customers place orders
- Add an administrator dashboard for products, stock and orders
- Add order cancellation and management rules
- Add product search and sorting
- Add simulated payment processing
- Improve accessibility and mobile responsiveness
- Add clearer validation and user-facing error messages
- Add unit and integration tests
- Use a build tool such as Maven or Gradle

## Security Notice

This repository must not contain private database credentials or compiled files that were built with credentials embedded in the source.

The following files are excluded through `.gitignore`:

```text
WEB-INF/Config.properties
*.class
.env
.env.*
```

If a real password is accidentally committed or uploaded, change that password immediately and remove it from the repository history.

## Project Status

The product catalogue, filtering, product modal, order submission, stock deduction, order confirmation and email-based order-history functions are implemented.

This project is intended for learning and portfolio demonstration rather than production deployment.

## Disclaimer

This application was created for educational purposes. No real payment transactions are processed.
