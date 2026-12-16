CREATE DATABASE RestaurantMenuDB;
GO

USE RestaurantMenuDB;
GO

CREATE TABLE MenuItems (
    ItemID   INT IDENTITY(1,1) PRIMARY KEY,
    Name     NVARCHAR(100) NOT NULL,
    Category NVARCHAR(50)  NOT NULL,
    Price    DECIMAL(10,2) NOT NULL,
    Calories INT           NOT NULL
);
GO