-- Skema Basis Data Relasional 3NF Teknotama B2B CRM (TCRM) Versi 2.0
-- Target: Supabase PostgreSQL 15+ (idempoten)

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'Marketing',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS leads (
    id SERIAL PRIMARY KEY,
    company_name VARCHAR(150) NOT NULL,
    pic_name VARCHAR(100),
    email VARCHAR(120),
    whatsapp VARCHAR(30),
    location VARCHAR(150),
    service_category VARCHAR(80) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'New Lead',
    followup_date DATE,
    boq_summary TEXT,
    blocker_reason TEXT,
    doc_status VARCHAR(60) NOT NULL DEFAULT 'Belum Ada Pekerjaan Lapangan',
    sales_notes TEXT,
    assigned_to INTEGER REFERENCES users(id) ON DELETE SET NULL,
    updated_by INTEGER REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_leads_status ON leads(status);
CREATE INDEX IF NOT EXISTS idx_leads_followup_date ON leads(followup_date);
CREATE INDEX IF NOT EXISTS idx_leads_assigned_to ON leads(assigned_to);

CREATE TABLE IF NOT EXISTS followup_logs (
    id SERIAL PRIMARY KEY,
    lead_id INTEGER NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    author_id INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    log_date DATE NOT NULL DEFAULT CURRENT_DATE,
    note_content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_logs_lead_id ON followup_logs(lead_id, log_date DESC);
