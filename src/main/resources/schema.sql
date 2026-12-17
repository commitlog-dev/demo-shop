CREATE TABLE member (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    login_id      VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64)    NOT NULL,
    name          VARCHAR(50) NOT NULL,
    phone         VARCHAR(20),
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    price      INT          NOT NULL,
    stock      INT          NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
