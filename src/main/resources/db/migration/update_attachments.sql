-- Create attachments table if it doesn't exist or add missing columns
ALTER TABLE attachments ADD COLUMN IF NOT EXISTS original_file_name VARCHAR(255);

-- Update any existing records to have original_file_name if it's null
UPDATE attachments SET original_file_name = file_name WHERE original_file_name IS NULL;
