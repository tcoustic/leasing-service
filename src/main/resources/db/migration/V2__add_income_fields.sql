ALTER TABLE customer
    ADD COLUMN income NUMERIC(19, 2);

ALTER TABLE leasing_application
    ADD COLUMN customer_income NUMERIC(19, 2);