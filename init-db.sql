-- Library Management System - DB Init Script

CREATE TABLE IF NOT EXISTS books (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title       VARCHAR(255) NOT NULL,
    author      VARCHAR(255) NOT NULL,
    isbn        VARCHAR(20)  NOT NULL UNIQUE,
    genre       VARCHAR(20)  NOT NULL CHECK (genre IN ('FICTION','NON_FICTION')),
    created_at  TIMESTAMP DEFAULT now()
);

CREATE TABLE IF NOT EXISTS book_copies (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    book_id   UUID NOT NULL REFERENCES books(id),
    status    VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
              CHECK (status IN ('AVAILABLE','BORROWED','ON_ORDER')),
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE IF NOT EXISTS borrow_records (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       VARCHAR(100) NOT NULL,
    book_copy_id  UUID NOT NULL REFERENCES book_copies(id),
    borrowed_at   TIMESTAMP NOT NULL DEFAULT now(),
    due_date      TIMESTAMP NOT NULL,
    returned_at   TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vendors (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    contact_email VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP DEFAULT now()
);

CREATE TABLE IF NOT EXISTS purchase_orders (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    book_id    UUID NOT NULL REFERENCES books(id),
    vendor_id  UUID NOT NULL REFERENCES vendors(id),
    quantity   INT NOT NULL DEFAULT 1,
    status     VARCHAR(20) NOT NULL DEFAULT 'PENDING'
               CHECK (status IN ('PENDING','CONFIRMED','DELIVERED')),
    created_at TIMESTAMP DEFAULT now()
);

-- Seed data
INSERT INTO books (id, title, author, isbn, genre) VALUES
  ('a1000000-0000-0000-0000-000000000001', 'The Great Gatsby',      'F. Scott Fitzgerald', '978-0743273565', 'FICTION'),
  ('a1000000-0000-0000-0000-000000000002', 'Sapiens',               'Yuval Noah Harari',   '978-0062316097', 'NON_FICTION'),
  ('a1000000-0000-0000-0000-000000000003', 'To Kill a Mockingbird', 'Harper Lee',           '978-0061935466', 'FICTION')
ON CONFLICT DO NOTHING;

INSERT INTO book_copies (book_id, status) VALUES
  ('a1000000-0000-0000-0000-000000000001', 'AVAILABLE'),
  ('a1000000-0000-0000-0000-000000000002', 'AVAILABLE'),
  ('a1000000-0000-0000-0000-000000000003', 'AVAILABLE')
ON CONFLICT DO NOTHING;

INSERT INTO vendors (id, name, contact_email) VALUES
  ('b1000000-0000-0000-0000-000000000001', 'BookWorld Distributors', 'orders@bookworld.com'),
  ('b1000000-0000-0000-0000-000000000002', 'PageTurner Supplies',    'supply@pageturner.com')
ON CONFLICT DO NOTHING;
