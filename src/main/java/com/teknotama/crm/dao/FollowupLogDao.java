package com.teknotama.crm.dao;

import com.teknotama.crm.model.FollowupLog;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak Data Access Object (DAO) untuk riwayat komunikasi kronologis multi-user
 * pada tabel relasional {@code followup_logs} (SRS.TCRM.01-013).
 */
public interface FollowupLogDao {

    List<FollowupLog> findByLeadId(long leadId) throws SQLException;

    FollowupLog insertLog(FollowupLog log) throws SQLException;
}
