# Restaurant Menu Manager

- **Student:** Vanesa Boykova Yordanova
- **Student ID:** 24180116
- **Group:** 1364
- **Topic:** Restaurant Menu Manager

## Description
A Java AWT GUI application that manages a restaurant menu stored in
MS SQL Server. It supports INSERT, SELECT, DELETE, and UPDATE on a
single table (`MenuItems`).

## Database Setup
1. Open SQL Server Management Studio (SSMS).
2. Run `Restaurant_Database_Creation.sql` — creates `RestaurantMenuDB` and the `MenuItems` table.
3. Run `Sample_MenuItems.sql` — inserts the sample menu items.

## How to Run
1. Ensure the JDBC driver in `lib/` is on the classpath.
2. Update personal details and connection settings in `RestaurantMenuApp.java` if needed.
3. Run `RestaurantMenuApp.main()`.