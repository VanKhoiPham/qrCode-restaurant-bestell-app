-- src/main/resources/db/migration/V2__menu_item_picture_description.sql

ALTER TABLE menu_items
    ADD COLUMN picture VARCHAR(255);

ALTER TABLE menu_items
    ADD COLUMN description TEXT;
