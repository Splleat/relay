ALTER TABLE attachments
    RENAME COLUMN url TO file_key,
    ADD COLUMN content_type VARCHAR(100) NOT NULL AFTER file_key;

ALTER TABLE users
    RENAME COLUMN image_url TO image_key;
