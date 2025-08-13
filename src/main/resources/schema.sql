-- vector_store_public_schema.sql

-- Enable necessary PostgreSQL extensions
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create the vector_store table in the public schema
CREATE TABLE IF NOT EXISTS public.vector_store (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    content text,
    metadata json,
    embedding vector(1536)
);

-- Create an index for efficient similarity search
CREATE INDEX IF NOT EXISTS idx_vector_store_embedding
ON public.vector_store USING HNSW (embedding vector_cosine_ops);
