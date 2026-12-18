package com.teknotama.crm.dao;

import com.teknotama.crm.model.LeadAttachment;

import java.sql.SQLException;
import java.util.List;

/**
 * <h2>Kontrak Antarmuka DAO Metadata Lampiran Foto ({@code lead_attachments})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Interface ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code NFR.TCRM.01-004} (4 kontrak DAO terpisah untuk keterujian).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-016}, {@code SRS.TCRM.01-010}, {@code UC-04}, {@code UC-05}, {@code BR-07}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.4, Section 5.2.3 (4 DAO Interfaces), Section 6.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b> Antarmuka kontrak CRUD metadata lampiran (hanya pointer &amp; atribut, bebas biner).</li>
 * </ul>
 */
public interface AttachmentDao {

    List<LeadAttachment> findByLeadId(long leadId) throws SQLException;

    LeadAttachment insert(LeadAttachment attachment) throws SQLException;

    boolean delete(long id) throws SQLException;
}
