-- Skema Basis Data Relasional 3NF Teknotama B2B CRM (TCRM) Versi 2.1 (4 Tabel 3NF + Two-Tier Storage Metadata)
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

CREATE TABLE IF NOT EXISTS lead_attachments (
    id SERIAL PRIMARY KEY,
    lead_id INTEGER NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    uploaded_by INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    file_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880),
    storage_bucket VARCHAR(80) NOT NULL DEFAULT 'lead-docs',
    storage_path VARCHAR(500) UNIQUE NOT NULL,
    caption VARCHAR(255),
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_attachments_lead_id ON lead_attachments(lead_id, uploaded_at DESC);

-- =============================================================================
-- PANDUAN SUPABASE OBJECT STORAGE & RLS POLICY (JALANKAN MANUAL DI SQL EDITOR)
-- =============================================================================
-- Catatan: Baris komentar '--' ini diabaikan oleh DatabaseManager agar aman saat
-- auto-init DDL di H2 test maupun runtime JDBC.
--
-- 1. Pastikan private bucket 'lead-docs' berbatas 5 MB dan MIME gambar BR-07:
--    INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
--    VALUES ('lead-docs', 'lead-docs', false, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp'])
--    ON CONFLICT (id) DO UPDATE SET
--        public = EXCLUDED.public,
--        file_size_limit = EXCLUDED.file_size_limit,
--        allowed_mime_types = EXCLUDED.allowed_mime_types;
--
-- 2. Kebijakan akses Storage (cegah HTTP 403 RLS Violation saat demo):
--    - Opsi yang direkomendasikan untuk aplikasi desktop internal (Tanpa GoTrue JWT):
--      Gunakan Supabase Secret Key ('service_role') pada supabase.key di config.properties
--      lokal (melewati RLS bucket private secara aman tanpa membuka akses publik).
--    - Opsi alternatif bila terpaksa memakai 'anon' / Publishable Key:
--      Tambahkan policy eksplisit di Supabase SQL Editor untuk bucket 'lead-docs':
--      CREATE POLICY "tcrm_lead_docs_rw" ON storage.objects
--      FOR ALL TO anon, authenticated
--      USING (bucket_id = 'lead-docs')
--      WITH CHECK (bucket_id = 'lead-docs');
--    - Catatan hardening produksi: buat role DB non-superuser berhak DML pada
--      4 tabel public.* saja untuk DB_USER, dan pindahkan kredensial ke Backend API Fase 2.
--
-- 3. Hardening Distribusi Native Installer Mitra (Least-Privilege Database Role):
--    Gunakan role khusus aplikasi di bawah ini pada paket installer end-user (.exe/.dmg/.deb)
--    agar klien desktop TIDAK pernah memegang akun superuser 'postgres' (NFR.TCRM.01-001):
--    DO $$
--    BEGIN
--        IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'tcrm_app_client') THEN
--            CREATE ROLE tcrm_app_client WITH LOGIN PASSWORD 'GANTI_DENGAN_SANDI_KUAT_PRODUKSI'
--                NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;
--        END IF;
--    END $$;
--    GRANT USAGE ON SCHEMA public TO tcrm_app_client;
--    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.users, public.leads,
--        public.followup_logs, public.lead_attachments TO tcrm_app_client;
--    GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO tcrm_app_client;
--    -- Kebijakan RLS eksplisit (tanpa BYPASSRLS) pada 4 tabel untuk role aplikasi:
--    CREATE POLICY "tcrm_client_users_rw" ON public.users FOR ALL TO tcrm_app_client USING (true) WITH CHECK (true);
--    CREATE POLICY "tcrm_client_leads_rw" ON public.leads FOR ALL TO tcrm_app_client USING (true) WITH CHECK (true);
--    CREATE POLICY "tcrm_client_logs_rw" ON public.followup_logs FOR ALL TO tcrm_app_client USING (true) WITH CHECK (true);
--    CREATE POLICY "tcrm_client_att_rw" ON public.lead_attachments FOR ALL TO tcrm_app_client USING (true) WITH CHECK (true);
