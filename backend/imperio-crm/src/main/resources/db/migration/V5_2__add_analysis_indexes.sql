CREATE INDEX IF NOT EXISTS idx_site_analyses_url ON site_analyses(url);
CREATE INDEX IF NOT EXISTS idx_site_analyses_created ON site_analyses(created_at DESC);
