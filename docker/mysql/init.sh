#!/bin/sh
# Une base et un compte par microservice.
mysql -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE DATABASE user_db;
CREATE DATABASE pest_db;
CREATE USER 'user_service'@'%' IDENTIFIED BY '$USER_DB_PASSWORD';
CREATE USER 'pest_service'@'%' IDENTIFIED BY '$PEST_DB_PASSWORD';
GRANT ALL PRIVILEGES ON user_db.* TO 'user_service'@'%';
GRANT ALL PRIVILEGES ON pest_db.* TO 'pest_service'@'%';
SQL
