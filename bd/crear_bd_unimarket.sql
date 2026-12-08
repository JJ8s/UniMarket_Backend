-- UniMarket - creacion de la base en MySQL 8
-- Opcional: el backend ya crea la base sola (createDatabaseIfNotExist=true).
-- Las tablas las crea Hibernate al arrancar (spring.jpa.hibernate.ddl-auto=update).

CREATE DATABASE IF NOT EXISTS unimarket
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

-- (Opcional) usuario propio para la aplicacion en vez de root.
-- Si lo usas: set DB_USER=unimarket  y  set DB_PASSWORD=unimarket123
CREATE USER IF NOT EXISTS 'unimarket'@'localhost' IDENTIFIED BY 'unimarket123';
GRANT ALL PRIVILEGES ON unimarket.* TO 'unimarket'@'localhost';
FLUSH PRIVILEGES;
