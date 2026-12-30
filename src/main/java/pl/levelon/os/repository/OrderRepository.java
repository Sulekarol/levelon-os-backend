package pl.levelon.os.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pl.levelon.os.model.OrderDto;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<OrderDto> findAll() {
        String sql = """
                select id, order_number, current_stage, stage_status, quote_status,
                       client_name, city, address, structure_type, quote_amount_net, scope_summary
                from public.zamowienia
                order by updated_at desc
                """;
        return jdbc.query(sql, ORDER_MAPPER);
    }

    public Optional<OrderDto> findById(UUID id) {
        String sql = """
                select id, order_number, current_stage, stage_status, quote_status,
                       client_name, city, address, structure_type, quote_amount_net, scope_summary
                from public.zamowienia
                where id = ?
                """;
        List<OrderDto> rows = jdbc.query(sql, ORDER_MAPPER, id);
        return rows.stream().findFirst();
    }

    public OrderDto insertDraftOrder(
            String orderNumber,
            UUID userId,
            String clientName,
            String city,
            String address,
            String structureType,
            BigDecimal quoteAmountNet,
            String scopeSummary
    ) {
        String sql = """
                insert into public.zamowienia (
                    order_number, current_stage, stage_status, quote_status,
                    client_name, city, address, structure_type, quote_amount_net, scope_summary,
                    created_by, responsible_user_id
                )
                values (?, 'wycena', 'w_toku', 'robocza', ?, ?, ?, ?, ?, ?, ?, ?)
                returning id, order_number, current_stage, stage_status, quote_status,
                          client_name, city, address, structure_type, quote_amount_net, scope_summary
                """;
        return jdbc.queryForObject(
                sql,
                ORDER_MAPPER,
                orderNumber,
                clientName,
                city,
                address,
                structureType,
                quoteAmountNet,
                scopeSummary,
                userId,
                userId
        );
    }

    public int deleteIfDraftStage(UUID id) {
        String sql = """
                delete from public.zamowienia
                where id = ?
                  and current_stage in ('wycena', 'oczekuje_na_akceptacje')
                """;
        return jdbc.update(sql, id);
    }

    private static final RowMapper<OrderDto> ORDER_MAPPER = (ResultSet rs, int rowNum) -> mapRow(rs);

    private static OrderDto mapRow(ResultSet rs) throws SQLException {
        String clientName = rs.getString("client_name");
        String city = rs.getString("city");
        String address = rs.getString("address");
        String structureType = rs.getString("structure_type");
        BigDecimal quoteNet = rs.getBigDecimal("quote_amount_net");

        List<String> missing = new ArrayList<>();
        if (clientName == null || clientName.isBlank() || clientName.startsWith("Klient (do uzupełnienia")) {
            missing.add("klient");
        }
        if (city == null || city.isBlank()) missing.add("miejscowość");
        if (address == null || address.isBlank()) missing.add("adres");
        if (structureType == null || structureType.isBlank()) missing.add("konstrukcja");
        if (quoteNet == null || quoteNet.compareTo(BigDecimal.ZERO) <= 0) missing.add("kwota netto");

        return new OrderDto(
                (UUID) rs.getObject("id"),
                rs.getString("order_number"),
                rs.getString("current_stage"),
                rs.getString("stage_status"),
                rs.getString("quote_status"),
                clientName,
                city,
                address,
                structureType,
                quoteNet,
                rs.getString("scope_summary"),
                missing
        );
    }
}
