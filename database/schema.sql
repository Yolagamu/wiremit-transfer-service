
CREATE TABLE IF NOT EXISTS customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS recipients (
    id SERIAL PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_recipient_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT uq_recipient_customer_id UNIQUE (customer_id, id)
);

CREATE TABLE IF NOT EXISTS transfers (
    id SERIAL PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    recipient_id INTEGER NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    fee NUMERIC(12,2) NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transfer_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id),

    CONSTRAINT fk_transfer_recipient_owner
        FOREIGN KEY (customer_id, recipient_id)
        REFERENCES recipients(customer_id, id),

    CONSTRAINT chk_transfer_amount
        CHECK (amount BETWEEN 10 AND 1000),

    CONSTRAINT chk_transfer_fee
        CHECK (fee >= 0),

    CONSTRAINT chk_transfer_total
        CHECK (total = amount + fee),

    CONSTRAINT chk_transfer_status
        CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED'))
);

-- Sample customers
INSERT INTO customers (id, name, email) VALUES
(1, 'Yolanda Example', 'yolanda@example.com'),
(2, 'Tawanda Moyo', 'tawanda@example.com'),
(3, 'Tariro Ncube', 'tariro@example.com');

-- Sample recipients
INSERT INTO recipients (id, customer_id, name) VALUES
(1, 1, 'Tendai Dube'),
(2, 1, 'Nyasha Moyo'),
(3, 2, 'Farai Ndlovu'),
(4, 3, 'Rudo Chikore');

-- Sample transfers
INSERT INTO transfers
(customer_id, recipient_id, amount, fee, total, status, created_at)
VALUES
(1, 1, 50.00, 2.00, 52.00, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(1, 2, 100.00, 3.00, 103.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '3 days'),
(1, 1, 10.00, 2.00, 12.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '5 days'),
(2, 3, 1000.00, 30.00, 1030.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(2, 3, 66.67, 2.00, 68.67, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '90 minutes'),
(2, 3, 200.00, 6.00, 206.00, 'CANCELLED', CURRENT_TIMESTAMP - INTERVAL '2 months'),
(1, 2, 75.00, 2.25, 77.25, 'PAID', CURRENT_TIMESTAMP - INTERVAL '10 days'),
(2, 3, 300.00, 9.00, 309.00, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),
(1, 1, 25.00, 2.00, 27.00, 'CANCELLED', CURRENT_TIMESTAMP - INTERVAL '3 months'),
(2, 3, 500.00, 15.00, 515.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '6 days');

-- Update ID sequences after inserting sample records
SELECT setval(pg_get_serial_sequence('customers', 'id'), (SELECT MAX(id) FROM customers));
SELECT setval(pg_get_serial_sequence('recipients', 'id'), (SELECT MAX(id) FROM recipients));
SELECT setval(pg_get_serial_sequence('transfers', 'id'), (SELECT MAX(id) FROM transfers));
