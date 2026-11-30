# CampusMart

**A console-based student marketplace for secondhand school items, built with Java and MySQL.**

*OOP 101 · IT-2101 · 1st Semester, AY 2026-2027 · Instructor: Mr. Jayson Abratique*

---

## Table of Contents

1. [Project Title](#1-project-title)
2. [Project Description](#2-project-description)
3. [Problem Being Addressed](#3-problem-being-addressed)
4. [Project Objectives](#4-project-objectives)
5. [Target Users](#5-target-users)
6. [Main Features](#6-main-features)
7. [Technologies Used](#7-technologies-used)
8. [Team Members and Roles](#8-team-members-and-roles)
9. [OOP Concepts Demonstrated](#9-oop-concepts-demonstrated)
10. [Instructions for Running the Program](#10-instructions-for-running-the-program)
11. [Sample Screenshots](#11-sample-screenshots)
12. [Known Limitations](#12-known-limitations)
13. [Future Improvements](#13-future-improvements)
14. [Project Contributors](#14-project-contributors)

---

## 1. Project Title

**CampusMart: Console-Based Student Marketplace in Java and MySQL**

## 2. Project Description

CampusMart is a text-based (console) marketplace where students buy and sell secondhand school items such as uniforms, books, and supplies. A student registers as either a **Buyer** or a **Seller** and logs in with an email and password. The program then shows the menu for that role.

- **Sellers** post items, edit or remove them, mark them as sold, and see their rating.
- **Buyers** search for items, add them to a cart, place orders, and rate the sellers they bought from.

All data is saved in a MySQL database that runs in XAMPP, so accounts, listings, orders, and reviews are still there after the program is closed.

The program is made of 10 Java classes. It shows the main object-oriented programming ideas: inheritance, abstraction, encapsulation, polymorphism, and exception handling.

## 3. Problem Being Addressed

Students sell old uniforms, books, and supplies in Facebook groups. In those groups, listings get buried under new posts, are hard to search, and have no organized way to track what is still available or whether a seller can be trusted.

CampusMart puts every school-item listing in one organized place. Items can be searched by name and category, they are marked SOLD once bought, and buyers can rate sellers after a real purchase.

## 4. Project Objectives

**General objective:** to develop a Java application that applies object-oriented programming principles to build a marketplace for secondhand school items, with data stored in a MySQL database.

**Specific objectives:**

1. To let students register and log in as a Buyer or a Seller.
2. To let sellers post and manage listings with a price, category, photo path, and sold status.
3. To let buyers search and filter items, use a cart, and place orders.
4. To let buyers rate and review sellers, but only after buying from them.
5. To store all records permanently in a MySQL database using JDBC.
6. To demonstrate inheritance, abstraction, encapsulation, polymorphism, exception handling, and `ArrayList` data handling in the code.

## 5. Target Users

| User | What they do in CampusMart |
|---|---|
| **Buyers** (students) | Search for items, view details, add items to a cart, place orders, view order history, rate sellers |
| **Sellers** (students) | Post items, edit or remove them, mark them as sold or back on sale, view their listings and their rating |

## 6. Main Features

**Accounts**
- Register with a name, email, and password, and choose a Buyer or Seller account.
- Log in with email and password. Passwords are stored as SHA-256 hashes, never as plain text.

**Seller features**
- Post a new item with a name, description, price, category, and an optional photo path or link.
- Edit an item or remove it (only items that are not yet sold can be removed).
- Mark an item as SOLD, or put it back on sale.
- View all of their own listings, and view their average rating and reviews.

**Buyer features**
- Search items by name, or by name and category.
- View item details together with the seller's rating.
- Add items to a cart (sold items and duplicates are rejected), view the cart, and remove items from it.
- Place an order. The program re-checks that every item is still available before saving.
- View order history, with the price paid for each item.
- Rate a seller from 1 to 5 with a comment (only sellers the buyer has bought from, once per seller), and read a seller's reviews.

**Ease of use**
- Users never type product IDs. They search by name and choose from a numbered list (type `0` to cancel).
- Invalid input does not crash the program. It shows a clear message and asks again.

## 7. Technologies Used

| Technology | Purpose |
|---|---|
| **Java** (JDK 8 or newer) | Programming language |
| **MySQL** (MariaDB in XAMPP) | Database |
| **XAMPP** | Runs the MySQL server; phpMyAdmin is used to import the database |
| **JDBC** and **MySQL Connector/J** | Connects the Java program to MySQL |
| **VS Code** (Extension Pack for Java) | Development environment |

## 8. Team Members and Roles

| Member | Role |
|---|---|
| Francheska Gamelo | Documentation |
| Jhay Vee Lualhati | Documentation |
| John Laurence Manalo | Design Lead |
| Kevin Patal | Lead Programmer/Project Leader |

## 9. OOP Concepts Demonstrated

| Concept | Where it appears |
|---|---|
| **Inheritance** | `Buyer` and `Seller` extend the abstract class `User` |
| **Abstraction** | `User` is abstract and declares the abstract method `displayMenu()`. Subclasses must provide their own version |
| **Encapsulation** | Fields are `private` with getters. Data is checked by `Product.validate()` and `User.register()` before it is saved. `Cart.getItems()` returns a copy of the list |
| **Polymorphism (overriding)** | `Buyer` and `Seller` each override `displayMenu()`. In `Main`, `user.displayMenu()` opens the right menu depending on the account |
| **Polymorphism (overloading)** | `Buyer.searchProduct(keyword)` and `Buyer.searchProduct(keyword, category)` |
| **Exception handling** | `IllegalArgumentException` for broken rules (empty cart, sold item, duplicate email, invalid rating), `SQLException` for database errors, and `NumberFormatException` handled in `ConsoleInput`. Menus catch these and print a message |
| **ArrayList data handling** | `Cart` keeps its items in an `ArrayList<Product>`. Search results, listings, and order items are also `ArrayList` objects |

### Class overview

| Class | Role |
|---|---|
| `Main` | Entry point: register, log in, open the Buyer or Seller menu |
| `User` (abstract) | Shared account data, `register()`, `login()`, `logout()` |
| `Buyer` | Search, cart, orders, and rating sellers |
| `Seller` | Manage listings, and find sellers by name |
| `Product` | An item for sale; search, status changes, and validation |
| `Cart` | In-memory shopping cart |
| `Order` | A finished purchase; `place()` saves it and marks items SOLD |
| `Review` | A 1 to 5 rating and comment about a seller |
| `DBConnection` | Opens the MySQL connection |
| `ConsoleInput` | Reads the keyboard safely and shows numbered pick-lists |

### Database tables

| Table | Holds |
|---|---|
| `users` | Accounts: name, email, password hash, role (BUYER or SELLER) |
| `products` | Listings: seller, name, description, price, category, photo path, status |
| `orders` | One row per checkout: buyer, total, date |
| `order_items` | The items in each order, with the price paid |
| `reviews` | Ratings: reviewer, seller, rating (1 to 5), comment |

## 10. Instructions for Running the Program

### What you need

- JDK 8 or newer
- XAMPP (with the **MySQL** module)
- MySQL Connector/J (the `.jar` file)

### Step 1: Start MySQL

Open the **XAMPP Control Panel** and click **Start** next to **MySQL**. Also start **Apache**, because phpMyAdmin needs it.

### Step 2: Create the database

1. Open `http://localhost/phpmyadmin` in your browser.
2. Click the **SQL** tab.
3. Open `schema.sql`, copy everything, paste it into the box, and click **Go**.

This creates the `campusmart` database with its five tables.

### Step 3: Download the MySQL driver

1. Go to the MySQL Connector/J download page and choose **Platform Independent**.
2. Download the ZIP and extract it.
3. Copy the `mysql-connector-j-X.X.X.jar` file into a `lib` folder inside the project folder.

### Step 4: Check the database settings

Open `DBConnection.java`. It uses the XAMPP defaults:

```java
private static final String URL = "jdbc:mysql://localhost:3306/campusmart?useSSL=false&serverTimezone=UTC";
private static final String USER = "root";
private static final String PASSWORD = "";
```

Change `PASSWORD` or the port in `URL` only if your XAMPP is set up differently.

### Step 5: Run the program

**In VS Code**

1. Open the project folder.
2. In the **JAVA PROJECTS** panel, next to **Referenced Libraries**, click **+** and select the `.jar` file in `lib`.
3. Open `Main.java` and click **Run**.

**From the command line** (run these inside the project folder, and replace `X.X.X` with your jar's version)

Windows:

```
javac -cp ".;lib/mysql-connector-j-X.X.X.jar" *.java
java  -cp ".;lib/mysql-connector-j-X.X.X.jar" Main
```

macOS or Linux (use `:` instead of `;`):

```
javac -cp ".:lib/mysql-connector-j-X.X.X.jar" *.java
java  -cp ".:lib/mysql-connector-j-X.X.X.jar" Main
```

### Step 6: Try it out

There are no ready-made accounts, so register your own:

1. Choose **1. Register** and create a **Seller** account.
2. Register a second account as a **Buyer**.
3. Log in as the Seller and post an item.
4. Log in as the Buyer, search for the item, add it to the cart, and place the order.
5. As the Buyer, choose **Rate a seller** to leave a review.

### Troubleshooting

| Message | Fix |
|---|---|
| `No suitable driver found` | Add the Connector/J `.jar` to the classpath (see Step 5) |
| `Unknown database 'campusmart'` | Import `schema.sql` in phpMyAdmin (see Step 2) |
| `Communications link failure` | Start MySQL in the XAMPP Control Panel |
| `Access denied for user 'root'` | Put your MySQL password in `DBConnection.java` |
| `That email is already registered` | Use a different email |

## 11. Sample Screenshots

> Add your own screenshots to a `screenshots` folder and keep these file names, or change the paths below.

| Screen | Screenshot |
|---|---|
| Start menu and registration | `![Start menu](screenshots/01-start-menu.png)` |
| Seller menu and posting an item | `![Seller menu](screenshots/02-seller-menu.png)` |
| Buyer search and numbered pick-list | `![Buyer search](screenshots/03-buyer-search.png)` |
| Cart and placing an order | `![Cart and order](screenshots/04-cart-order.png)` |
| Order history | `![Order history](screenshots/05-order-history.png)` |
| Rating a seller | `![Rate seller](screenshots/06-rate-seller.png)` |
| Data in phpMyAdmin | `![Database](screenshots/07-database.png)` |

### Sample console output

Start menu:

```
=== Welcome to CampusMart ===
Connected to the database.

1. Register
2. Log in
0. Exit
Choose:
```

Buyer menu:

```
=== BUYER MENU (Ben Reyes) ===
1. Search items
2. View item details
3. Add item to cart
4. View cart
5. Remove item from cart
6. Place order
7. View order history
8. Rate a seller
9. View a seller's reviews
0. Log out
Choose:
```

Seller menu:

```
=== SELLER MENU (Ana Cruz) ===
1. Post a new item
2. Edit an item
3. Remove an item
4. Mark an item as SOLD
5. Put an item back on sale
6. View my listings
7. View my rating and reviews
0. Log out
Choose:
```

## 12. Known Limitations

- **Console only.** There is no graphical interface.
- **The cart is kept in memory.** Items that were not purchased disappear when the user logs out.
- **Checkout is not a database transaction.** The program re-checks every item before saving, which catches items sold earlier. If two buyers pressed Place order for the same item at the exact same moment, both could get through.
- **Photos are stored as a file path or link**, not as the image itself.
- **Passwords use plain SHA-256 without a salt.** A real application should use a slower method such as bcrypt.
- **One account has one role**, either Buyer or Seller.
- **No edit or delete for reviews**, and no delete-account feature.
- **Search is by name** (plus category for buyers), with no price filter or paging.
- **The `Message` class from the original proposal was left out** to keep the scope manageable.

## 13. Future Improvements

- A graphical interface (JavaFX or Swing) or a web version.
- Wrap checkout in a database transaction so two buyers can never buy the same item.
- Use bcrypt with a salt for passwords.
- Upload and show real item photos.
- Add the buyer-and-seller messaging feature from the proposal.
- Save the cart in the database so it survives logout.
- Let one account act as both Buyer and Seller.
- Let users edit or delete their reviews, and add a deactivate-account option instead of deleting data.
- Add filters for price range and sorting, and page through long search results.

## 14. Project Contributors

**Group members**

- Francheska Gamelo
- Jhay Vee Lualhati
- John Laurence Manalo
- Kevin Patal

**Course:** OOP 101 · IT-2101 · 1st Semester, AY 2026-2027
**Instructor:** Mr. Jayson Abratique
