package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.service.abstracts.ChatbotFeedbackService;
import com.juniorscenter.minikadimlar.service.dtos.ChatbotFeedbackRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.FeedbackSummaryResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatbotFeedbackServiceImpl implements ChatbotFeedbackService {

    private final NamedParameterJdbcTemplate jdbc;

    public ChatbotFeedbackServiceImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean save(ChatbotFeedbackRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", request.knowledgeId())
                .addValue("helpful", request.helpful());

        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM knowledge_base WHERE id = :id", params, Integer.class);
        if (exists == null || exists == 0) {
            return false;
        }

        jdbc.update("INSERT INTO chatbot_feedback (knowledge_id, helpful) VALUES (:id, :helpful)", params);
        return true;
    }

    // En çok "faydalı değil" alan makaleler en üstte
    @Override
    public List<FeedbackSummaryResponse> summary() {
        String sql = """
                SELECT k.id, k.question,
                       COUNT(*) FILTER (WHERE f.helpful) AS helpful_count,
                       COUNT(*) FILTER (WHERE NOT f.helpful) AS not_helpful_count
                FROM chatbot_feedback f
                JOIN knowledge_base k ON k.id = f.knowledge_id
                GROUP BY k.id, k.question
                ORDER BY not_helpful_count DESC, helpful_count ASC
                """;
        return jdbc.query(sql, (rs, i) -> new FeedbackSummaryResponse(
                rs.getLong("id"),
                rs.getString("question"),
                rs.getLong("helpful_count"),
                rs.getLong("not_helpful_count")
        ));
    }
}