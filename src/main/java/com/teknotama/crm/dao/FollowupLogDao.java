package com.teknotama.crm.dao;

import com.teknotama.crm.model.FollowupLog;

import java.sql.SQLException;
import java.util.List;

/**
 * <h2>Kontrak DAO Riwayat Follow-Up Multi-User ({@code followup_logs})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Interface ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-004} (riwayat terstruktur tidak terlupa antaranggota tim), {@code UR.TCRM.01-008} (konteks AI #1).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-013} (simpan append-only ke {@code followup_logs}), {@code SRS.TCRM.01-021}, {@code UC-03}, {@code UC-07}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.3 (Tabel {@code followup_logs}), Section 5.2.3.2.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Desain <i>append-only</i> (hanya {@code findByLeadId} dan {@code insertLog}, tanpa overwrite catatan lama)
 *         untuk menjamin integritas kronologi lintas Pengguna A dan Pengguna B.</li>
 * </ul>
 */
public interface FollowupLogDao {

    /** Mengambil seluruh log komunikasi suatu prospek terurut dari yang terbaru hingga terlama. */
    List<FollowupLog> findByLeadId(long leadId) throws SQLException;

    /** Menambahkan satu entri log baru beridentitas {@code author_id} tanpa mengubah catatan historis lain. */
    FollowupLog insertLog(FollowupLog log) throws SQLException;
}
