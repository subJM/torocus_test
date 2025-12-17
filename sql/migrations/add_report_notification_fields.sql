-- Migration: Add notification fields to chat_message_report table
-- Date: 2025-11-03
-- Description: Add notified_at, notification_channel, and notification_message columns
--              to support report resolution notifications

ALTER TABLE chat_message_report
  ADD COLUMN IF NOT EXISTS notified_at DATETIME DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS notification_channel VARCHAR(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS notification_message TEXT DEFAULT NULL;

-- Add index for notification queries
CREATE INDEX IF NOT EXISTS idx_report_notified ON chat_message_report(notified_at);
CREATE INDEX IF NOT EXISTS idx_report_channel ON chat_message_report(notification_channel);

