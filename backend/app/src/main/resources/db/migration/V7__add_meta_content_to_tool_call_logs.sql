-- V7: Add meta_content column to tool_call_logs
-- @author czh
-- @since 2026-08-13

ALTER TABLE tool_call_logs ADD COLUMN meta_content TEXT;
