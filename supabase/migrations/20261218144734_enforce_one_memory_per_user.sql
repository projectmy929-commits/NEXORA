-- Ensure each authenticated user has one canonical memory row.
-- Existing data was checked before applying this migration.
CREATE UNIQUE INDEX IF NOT EXISTS nexora_memories_user_id_uidx
  ON public.nexora_memories (user_id);
