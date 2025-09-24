DROP INDEX IF EXISTS vector_store_embedding_idx;
DROP INDEX IF EXISTS vector_store_embedding_idx1;

ALTER TABLE vector_store 
	ALTER COLUMN embedding TYPE halfvec(3072);
	
CREATE INDEX vector_store_embedding_idx
    ON vector_store
    USING hnsw ((embedding::halfvec(3072)) halfvec_cosine_ops)