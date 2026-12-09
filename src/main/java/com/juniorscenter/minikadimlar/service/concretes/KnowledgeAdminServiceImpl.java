package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeAdminService;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeAdminResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeAdminServiceImpl implements KnowledgeAdminService {

    private final NamedParameterJdbcTemplate jdbc;

    public KnowledgeAdminServiceImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<KnowledgeAdminResponse> list(Boolean approved) {
        String sql = """
                SELECT id, question, answer, keywords, source, urgent, approved,
                       approved_at, approved_by, updated_at, content_id
                FROM knowledge_base
                WHERE (CAST(:approved AS BOOLEAN) IS NULL OR approved = :approved)
                ORDER BY id
                """;
        return jdbc.query(sql, new MapSqlParameterSource("approved", approved), (rs, i) -> new KnowledgeAdminResponse(
                rs.getLong("id"),
                rs.getString("question"),
                rs.getString("answer"),
                rs.getString("keywords"),
                rs.getString("source"),
                rs.getBoolean("urgent"),
                rs.getBoolean("approved"),
                toLocal(rs.getTimestamp("approved_at")),
                rs.getString("approved_by"),
                toLocal(rs.getTimestamp("updated_at")),
                (Long) rs.getObject("content_id", Long.class)
        ));
    }

    @Override
    public boolean setApproval(Long id, boolean approved, String adminEmail) {
        String sql = """
                UPDATE knowledge_base
                SET approved = :approved,
                    approved_at = CASE WHEN :approved THEN now() ELSE NULL END,
                    approved_by = CASE WHEN :approved THEN :adminEmail ELSE NULL END,
                    updated_at = now()
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("approved", approved)
                .addValue("adminEmail", adminEmail);
        return jdbc.update(sql, params) > 0;
    }

    @Override
    public boolean update(Long id, CreateKnowledgeRequest request) {
        // İçerik değişince onay kalkar: değişen metin tekrar kontrol edilmeden kullanıcıya görünmez
        String sql = """
                UPDATE knowledge_base
                SET question = :question, answer = :answer, keywords = :keywords,
                    age_range = :ageRange, source = :source, urgent = :urgent,
                    approved = FALSE, approved_at = NULL, approved_by = NULL,
                    updated_at = now()
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("question", request.question())
                .addValue("answer", request.answer())
                .addValue("keywords", request.keywords())
                .addValue("ageRange", request.ageRange())
                .addValue("source", request.source())
                .addValue("urgent", request.urgent());
        return jdbc.update(sql, params) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.update("DELETE FROM knowledge_base WHERE id = :id",
                new MapSqlParameterSource("id", id)) > 0;
    }

    private LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }
}