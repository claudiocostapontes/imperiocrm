-- AI Conversations log
CREATE TABLE IF NOT EXISTS ai_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    user_id UUID REFERENCES users(id),
    agent_type VARCHAR(50) NOT NULL, -- COMMERCIAL, FINANCIAL, TECHNICAL, MARKETING, LEGAL, SUPPORT
    prompt TEXT NOT NULL,
    response TEXT NOT NULL,
    tokens_used INTEGER,
    model VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_ai_conversations_tenant ON ai_conversations(tenant_id);
CREATE INDEX IF NOT EXISTS idx_ai_conversations_user ON ai_conversations(user_id);

-- Site Analysis History (Inteligência Comercial)
CREATE TABLE IF NOT EXISTS site_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    company_id UUID REFERENCES companies(id),
    url VARCHAR(500) NOT NULL,
    visual_score DECIMAL(5,2),
    performance_score DECIMAL(5,2),
    seo_score DECIMAL(5,2),
    accessibility_score DECIMAL(5,2),
    responsiveness_score DECIMAL(5,2),
    ssl_valid BOOLEAN,
    technologies_found TEXT,
    cms_detected VARCHAR(100),
    hosting_detected VARCHAR(200),
    suggestions TEXT,
    estimated_cost DECIMAL(15,2),
    analysis_raw JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_site_analyses_tenant ON site_analyses(tenant_id);
