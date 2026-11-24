package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.service.abstracts.KnowledgeBaseService;
import com.juniorscenter.minikadimlar.service.dtos.CreateKnowledgeRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.ChatbotSearchResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.KnowledgeSearchResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.chatbot.UnansweredQueryResponse;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final int MAX_LIMIT = 10;
    private static final int MAX_WORDS = 12;
    private static final int MAX_LOG_LENGTH = 500;

    // Neredeyse her içerikte geçtiği için aramayı bozan kelimeler (bebek, bebeğim, çocuk...)
    private static final List<String> COMMON_PREFIXES = List.of("bebe", "çocu");

    // PostgreSQL'in Türkçe sözlüğünün filtrelemediği soru ekleri ve dolgu kelimeleri
    private static final Set<String> STOP_WORDS = Set.of(
            "mi", "mı", "mu", "mü", "miyim", "mıyım", "muyum", "müyüm", "misin", "mısın", "musun", "müsün",
            "midir", "mıdır", "mudur", "müdür", "miydi", "mıydı",
            "var", "yok", "bir", "ne", "nasıl", "neden", "niye", "niçin", "hangi", "kaç", "zaman", "sonra", "önce",
            "kendi", "gerekir", "gerek", "hemen", "sürekli", "şey", "şeyi", "gibi", "için", "ile", "ve", "veya",
            "ya", "da", "de", "ama", "çok", "daha", "en", "az", "ben", "sen", "o", "bu", "şu", "benim", "senin",
            "onun", "bunu", "şunu", "olur", "olmalı", "yapmalıyım", "yapayım", "yapmalı", "lazım", "acaba",
            "normal", "doğru", "iyi", "kadar", "her", "nedir", "etmek"
    );

    // Acil durum belirtileri: kelimenin başı eşleşirse (ateşi, ateşlendi, nefesi...)
    private static final List<String> EMERGENCY_PREFIXES = List.of(
            "ateş", "nefes", "solunum", "havale", "nöbet", "kasıl", "bayıl", "bilinc", "bilinç",
            "morar", "zehir", "yuttu", "çarptı", "kanıyor", "kanama", "yanık", "yandı", "kusuyor", "kustu"
    );
    // Acil durum belirtileri: tam kelime eşleşmesi ("boğulur" BLW sorusu olduğu için listede değil)
    private static final Set<String> EMERGENCY_WORDS = Set.of("düştü", "boğuluyor", "kan");

    private static final String EMERGENCY_MESSAGE =
            "Yazdığın belirtiler acil olabilir. Lütfen beklemeden bir çocuk doktoruna başvur ya da 112'yi ara.";

    private final NamedParameterJdbcTemplate jdbc;

    public KnowledgeBaseServiceImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ChatbotSearchResponse search(String query, int limit) {
        List<String> words = words(query);
        boolean emergency = isEmergency(words);
        List<String> terms = searchTerms(words);

        if (terms.isEmpty()) {
            return new ChatbotSearchResponse(emergency, emergency ? EMERGENCY_MESSAGE : null, List.of());
        }
        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));

        // Filtre: en az bir kelime başlıkta veya anahtar kelimelerde geçmeli (:A).
        // Sıralama: tüm metne göre. Böylece sadece metinde geçen tesadüfi kelimeler alakasız makale getirmez.
        String sql = """
                SELECT id, question, answer, age_range, source, urgent,
                       ts_rank_cd(search_vector, to_tsquery('turkish', :q)) AS score
                FROM knowledge_base
                WHERE approved = TRUE
                  AND (:emergency = FALSE OR urgent = TRUE)
                  AND search_vector @@ to_tsquery('turkish', :qTitle)
                ORDER BY score DESC, id
                LIMIT :limit
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("q", String.join(" | ", terms))
                .addValue("qTitle", terms.stream().map(t -> t + ":A").collect(Collectors.joining(" | ")))
                .addValue("emergency", emergency)
                .addValue("limit", safeLimit);

        List<KnowledgeSearchResponse> results = jdbc.query(sql, params, (rs, i) -> new KnowledgeSearchResponse(
                rs.getLong("id"),
                rs.getString("question"),
                rs.getString("answer"),
                rs.getString("age_range"),
                rs.getString("source"),
                rs.getBoolean("urgent"),
                rs.getDouble("score")
        ));

        // Zayıf eşleşmeleri ele: en iyi sonucun puanının %30'undan düşük olanlar gösterilmez
        if (!results.isEmpty()) {
            double topScore = results.get(0).score();
            results = results.stream().filter(r -> r.score() >= topScore * 0.3).toList();
        }
        if (results.isEmpty() && !emergency) {
            logUnanswered(query);
        }
        return new ChatbotSearchResponse(emergency, emergency ? EMERGENCY_MESSAGE : null, results);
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

    @Override
    public List<UnansweredQueryResponse> listUnanswered(int days) {
        int safeDays = Math.max(1, Math.min(days, 365));
        String sql = """
                SELECT query_text, COUNT(*) AS cnt, MAX(created_at) AS last_asked
                FROM chatbot_unanswered_queries
                WHERE created_at >= now() - make_interval(days => :days)
                GROUP BY query_text
                ORDER BY cnt DESC, last_asked DESC
                LIMIT 200
                """;
        return jdbc.query(sql, new MapSqlParameterSource("days", safeDays), (rs, i) -> new UnansweredQueryResponse(
                rs.getString("query_text"),
                rs.getLong("cnt"),
                rs.getTimestamp("last_asked").toLocalDateTime()
        ));
    }

    // Sadece soru metni kaydedilir, kullanıcı bilgisi tutulmaz
    private void logUnanswered(String query) {
        String text = query.trim().toLowerCase(TR);
        if (text.length() > MAX_LOG_LENGTH) {
            text = text.substring(0, MAX_LOG_LENGTH);
        }
        jdbc.update("INSERT INTO chatbot_unanswered_queries (query_text) VALUES (:text)",
                new MapSqlParameterSource("text", text));
    }

    // Soruyu küçük harfe çevirip kelimelere ayırır: "Bebeğim neden ağlıyor?" -> [bebeğim, neden, ağlıyor]
    private List<String> words(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return Arrays.stream(query.toLowerCase(TR).split("[^\\p{L}\\p{N}]+"))
                .filter(w -> !w.isBlank())
                .toList();
    }

    private boolean isEmergency(List<String> words) {
        return words.stream().anyMatch(w ->
                EMERGENCY_WORDS.contains(w) || EMERGENCY_PREFIXES.stream().anyMatch(w::startsWith));
    }

    // [bebeğim, neden, ağlıyor] -> [ağlıyor]
    private List<String> searchTerms(List<String> words) {
        return words.stream()
                .filter(w -> w.length() >= 2)
                .filter(w -> COMMON_PREFIXES.stream().noneMatch(w::startsWith))
                .filter(w -> !STOP_WORDS.contains(w))
                .distinct()
                .limit(MAX_WORDS)
                .toList();
    }
}