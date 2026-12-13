CREATE TABLE document_contents (
                                   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                   document_id UUID NOT NULL UNIQUE
                                       REFERENCES documents(id) ON DELETE CASCADE,

                                   extracted_text TEXT NOT NULL,

                                   character_count BIGINT NOT NULL,

                                   extracted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);