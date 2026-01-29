-- Add image_url column to menu_items table

ALTER TABLE menu_items
    ADD COLUMN image_url VARCHAR(500);

-- Create index for better query performance (H2 compatible - no partial index support)
CREATE INDEX idx_menu_items_image_url ON menu_items(image_url);
