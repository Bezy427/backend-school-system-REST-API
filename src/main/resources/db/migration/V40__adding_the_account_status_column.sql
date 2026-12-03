ALTER TABLE users
    ADD account_status VARCHAR(255) NULL;

ALTER TABLE users
    MODIFY account_status VARCHAR(255) NOT NULL;

ALTER TABLE users
    MODIFY password VARCHAR(255) NULL;

ALTER TABLE users
    MODIFY `role` VARCHAR(255) NULL;