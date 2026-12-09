CREATE TABLE documents (

                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                           company_id UUID NOT NULL,

                           uploaded_by UUID NOT NULL,

                           original_filename VARCHAR(255) NOT NULL,

                           storage_key VARCHAR(255) NOT NULL UNIQUE,

                           content_type VARCHAR(100) NOT NULL,

                           file_size_bytes BIGINT NOT NULL,

                           status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                           failure_reason TEXT,

                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_documents_company
                               FOREIGN KEY (company_id)
                                   REFERENCES companies(id)
                                   ON DELETE RESTRICT,

                           CONSTRAINT fk_documents_uploaded_by
                               FOREIGN KEY (uploaded_by)
                                   REFERENCES users(id)
                                   ON DELETE RESTRICT,

                           CONSTRAINT chk_documents_status
                               CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED')),

                           CONSTRAINT chk_documents_file_size
                               CHECK (file_size_bytes > 0)
);

CREATE INDEX idx_documents_company_id
    ON documents(company_id);

CREATE INDEX idx_documents_uploaded_by
    ON documents(uploaded_by);

CREATE INDEX idx_documents_company_created
    ON documents(company_id, created_at DESC);