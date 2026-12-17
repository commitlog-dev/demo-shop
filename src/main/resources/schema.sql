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

CREATE TABLE orders (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id     BIGINT      NOT NULL,
    status        VARCHAR(20) NOT NULL,
    total_price   INT         NOT NULL,
    coupon_amount INT         NOT NULL DEFAULT 0,
    phone         VARCHAR(20),
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES member (id)
);

CREATE TABLE order_item (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL,
    price      INT    NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders (id),
    FOREIGN KEY (product_id) REFERENCES product (id)
);
