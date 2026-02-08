-- Videos table
CREATE TABLE videos (
    id BIGSERIAL PRIMARY KEY,
    original_filename VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL UNIQUE,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    duration_seconds DECIMAL(10, 3),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_file_size CHECK (file_size > 0)
);

CREATE INDEX idx_videos_uploaded_at ON videos(uploaded_at DESC);

-- Jobs table
CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,
    video_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    frame_count INTEGER NOT NULL,
    card_width_mm DECIMAL(10, 2) NOT NULL,
    card_height_mm DECIMAL(10, 2) NOT NULL,
    binding_margin_mm DECIMAL(10, 2) NOT NULL DEFAULT 5.0,
    paper_size VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT,
    CONSTRAINT fk_jobs_video FOREIGN KEY (video_id) REFERENCES videos(id) ON DELETE CASCADE,
    CONSTRAINT chk_status CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED')),
    CONSTRAINT chk_frame_count CHECK (frame_count >= 10 AND frame_count <= 200),
    CONSTRAINT chk_card_dimensions CHECK (card_width_mm > 0 AND card_height_mm > 0),
    CONSTRAINT chk_binding_margin CHECK (binding_margin_mm >= 0),
    CONSTRAINT chk_paper_size CHECK (paper_size IN ('A4', 'LETTER'))
);

CREATE INDEX idx_jobs_video_id ON jobs(video_id);
CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_created_at ON jobs(created_at DESC);

-- Assets table
CREATE TABLE assets (
    id BIGSERIAL PRIMARY KEY,
    job_id BIGINT NOT NULL,
    asset_type VARCHAR(20) NOT NULL,
    storage_path VARCHAR(500) NOT NULL UNIQUE,
    sequence_number INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assets_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT chk_asset_type CHECK (asset_type IN ('FRAME', 'THUMBNAIL', 'PDF')),
    CONSTRAINT chk_sequence_number CHECK (sequence_number IS NULL OR sequence_number >= 0)
);

CREATE INDEX idx_assets_job_id ON assets(job_id);
CREATE INDEX idx_assets_type ON assets(asset_type);
CREATE INDEX idx_assets_sequence ON assets(job_id, sequence_number) WHERE sequence_number IS NOT NULL;
