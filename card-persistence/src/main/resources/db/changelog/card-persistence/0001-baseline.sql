--liquibase formatted sql

--changeset dml-leto:0001-baseline
--comment: Baseline: the schema is managed by Liquibase from here on.
COMMENT ON SCHEMA public IS 'Flashcards: managed by Liquibase';
--rollback COMMENT ON SCHEMA public IS 'standard public schema';
