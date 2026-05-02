CREATE DATABASE smartcourier_auth;
CREATE DATABASE smartcourier_delivery;
CREATE DATABASE smartcourier_tracking;
CREATE DATABASE smartcourier_admin;

CREATE USER sonarqube WITH PASSWORD 'sonarqube';
CREATE DATABASE sonarqube OWNER sonarqube;

ALTER DATABASE smartcourier_auth SET timezone TO 'Asia/Kolkata';
ALTER DATABASE smartcourier_delivery SET timezone TO 'Asia/Kolkata';
ALTER DATABASE smartcourier_tracking SET timezone TO 'Asia/Kolkata';
ALTER DATABASE smartcourier_admin SET timezone TO 'Asia/Kolkata';
ALTER DATABASE sonarqube SET timezone TO 'Asia/Kolkata';
