SET SCHEMA PUBLIC;
CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE public.documents (
    id SERIAL PRIMARY KEY,
    content TEXT NOT NULL,
    embedding VECTOR(1536) -- Adjust dimension based on model
);