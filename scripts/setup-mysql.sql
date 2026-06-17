CREATE DATABASE IF NOT EXISTS ecommerce_db;

CREATE USER IF NOT EXISTS 'ecommerce'@'localhost' IDENTIFIED BY 'ecommerce123';

GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'ecommerce'@'localhost';

FLUSH PRIVILEGES;
