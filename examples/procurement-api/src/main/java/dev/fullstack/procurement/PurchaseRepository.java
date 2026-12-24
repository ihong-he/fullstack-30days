package dev.fullstack.procurement;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TimeZone;

import static dev.fullstack.procurement.PurchaseModels.*;

@Repository
class PurchaseRepository {
    private static final String SELECT_PURCHASE = """
            SELECT id, title, amount, status, created_at FROM purchase_request
            """;

    private final JdbcClient jdbc;

    PurchaseRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    long insert(CreatePurchase request) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO purchase_request (title, amount, status)
                VALUES (:title, :amount, 'DRAFT')
                """)
                .param("title", request.title().strip())
                .param("amount", request.amount())
                .update(keys, "id");
        return Objects.requireNonNull(keys.getKey(), "Missing generated purchase ID").longValue();
    }

    Optional<PurchaseView> find(long id) {
        return jdbc.sql(SELECT_PURCHASE + " WHERE id = :id")
                .param("id", id)
                .query(PurchaseRepository::mapPurchase)
                .optional();
    }

    PurchasePage list(int page, int size, PurchaseStatus status) {
        String filter = status == null ? "" : " WHERE status = :status";
        long offset = (long) (page - 1) * size;
        var query = jdbc.sql(SELECT_PURCHASE + filter + " ORDER BY created_at DESC, id DESC LIMIT :size OFFSET :offset")
                .param("size", size)
                .param("offset", offset);
        var count = jdbc.sql("SELECT COUNT(*) FROM purchase_request" + filter);
        if (status != null) {
            query.param("status", status.name());
            count.param("status", status.name());
        }
        List<PurchaseView> items = query.query(PurchaseRepository::mapPurchase).list();
        return new PurchasePage(items, page, size, count.query(Long.class).single());
    }

    int changeStatus(long id, PurchaseStatus from, PurchaseStatus to) {
        return jdbc.sql("""
                UPDATE purchase_request SET status = :target
                WHERE id = :id AND status = :expected
                """)
                .param("target", to.name())
                .param("id", id)
                .param("expected", from.name())
                .update();
    }

    void addTransition(long id, PurchaseStatus from, PurchaseStatus to, String actor, String reason) {
        jdbc.sql("""
                INSERT INTO purchase_transition (purchase_id, from_status, to_status, actor, reason)
                VALUES (:id, :fromStatus, :toStatus, :actor, :reason)
                """)
                .param("id", id)
                .param("fromStatus", from.name())
                .param("toStatus", to.name())
                .param("actor", actor)
                .param("reason", reason)
                .update();
    }

    List<TransitionView> history(long id) {
        return jdbc.sql("""
                SELECT id, from_status, to_status, actor, reason, occurred_at
                FROM purchase_transition WHERE purchase_id = :id ORDER BY id
                """)
                .param("id", id)
                .query((row, index) -> new TransitionView(
                        row.getLong("id"),
                        PurchaseStatus.valueOf(row.getString("from_status")),
                        PurchaseStatus.valueOf(row.getString("to_status")),
                        row.getString("actor"),
                        row.getString("reason"),
                        readUtc(row, "occurred_at")
                ))
                .list();
    }

    private static PurchaseView mapPurchase(ResultSet row, int index) throws SQLException {
        return new PurchaseView(
                row.getLong("id"),
                row.getString("title"),
                row.getBigDecimal("amount").toPlainString(),
                PurchaseStatus.valueOf(row.getString("status")),
                readUtc(row, "created_at")
        );
    }

    private static Instant readUtc(ResultSet row, String column) throws SQLException {
        var utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        return row.getTimestamp(column, utc).toInstant();
    }
}
