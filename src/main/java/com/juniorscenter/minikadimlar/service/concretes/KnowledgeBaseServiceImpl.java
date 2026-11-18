package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeBaseService;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeSearchResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final int MAX_LIMIT = 10;
    private static final int MAX_WORDS = 12;
    // Neredeyse her içerikte geçtiği için aramayı bozan kelimeler (bebek, bebeğim, çocuk...)
    private static final List<String> COMMON_PREFIXES = List.of("bebe", "çocu");

    private final NamedParameterJdbcTemplate jdbc;

    public KnowledgeBaseServiceImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<KnowledgeSearchResponse> search(String query, int limit) {
        String tsQuery = toOrQuery(query);
        if (tsQuery.isEmpty()) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));

        String sql = """
                SELECT id, question, answer, age_range, source, urgent,
                       ts_rank_cd(search_vector, to_tsquery('turkish', :q)) AS score
                FROM knowledge_base
                WHERE approved = TRUE
                  AND search_vector @@ to_tsquery('turkish', :q)
                ORDER BY score DESC, id
                LIMIT :limit
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("q", tsQuery)
                .addValue("limit", safeLimit);

        return jdbc.query(sql, params, (rs, i) -> new KnowledgeSearchResponse(
                rs.getLong("id"),
                rs.getString("question"),
                rs.getString("answer"),
                rs.getString("age_range"),
                rs.getString("source"),
                rs.getBoolean("urgent"),
                rs.getDouble("score")
        ));
    }

    @Override
    public Long create(CreateKnowledgeRequest request) {
        String sql = """
                INSERT INTO knowledge_base (question, answer, keywords, age_range, source, urgent, approved)
                VALUES (:question, :answer, :keywords, :ageRange, :source, :urgent, :approved)
                RETURNING id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("question", request.question())
                .addValue("answer", request.answer())
                .addValue("keywords", request.keywords())
                .addValue("ageRange", request.ageRange())
                .addValue("source", request.source())
                .addValue("urgent", request.urgent())
                .addValue("approved", request.approved());

        return jdbc.queryForObject(sql, params, Long.class);
    }

    // "Bebeğim neden ağlıyor?" -> "neden | ağlıyor"
    private String toOrQuery(String query) {
        if (query == null || query.isBlank()) {
            return "";
        }
        return Arrays.stream(query.toLowerCase(TR).split("[^\\p{L}\\p{N}]+"))
                .filter(w -> w.length() >= 2)
                .filter(w -> COMMON_PREFIXES.stream().noneMatch(w::startsWith))
                .distinct()
                .limit(MAX_WORDS)
                .collect(Collectors.joining(" | "));
    }
}