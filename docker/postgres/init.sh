#!/bin/sh
# Une base et un compte par microservice : aucun service ne peut lire la base d'un autre.
set -e
create() {
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" -v pw="$2" <<SQL
CREATE ROLE $1 LOGIN PASSWORD :'pw';
CREATE DATABASE ${1}_db OWNER $1;
REVOKE ALL ON DATABASE ${1}_db FROM PUBLIC;
SQL
}
create irrigation "$IRRIGATION_DB_PASSWORD"
create notification "$NOTIFICATION_DB_PASSWORD"
create sensor "$SENSOR_DB_PASSWORD"
