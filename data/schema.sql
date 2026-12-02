-- Skema SQLite Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up
-- PT Teknotama Prakarsa Mulia
-- Lokasi file database runtime (relatif): data/teknotama_crm.db

CREATE TABLE IF NOT EXISTS leads (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    company_name TEXT NOT NULL,
    pic_name TEXT,
    email TEXT,
    whatsapp TEXT,
    location TEXT,
    service_category TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'New Lead',
    followup_date TEXT,
    boq_summary TEXT,
    blocker_reason TEXT,
    doc_status TEXT NOT NULL DEFAULT 'Belum Ada Pekerjaan Lapangan',
    sales_notes TEXT,
    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE INDEX IF NOT EXISTS idx_leads_status ON leads (status);
CREATE INDEX IF NOT EXISTS idx_leads_followup_date ON leads (followup_date);
