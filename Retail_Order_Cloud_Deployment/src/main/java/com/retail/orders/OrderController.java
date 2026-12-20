package com.retail.orders;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final JdbcTemplate jdbc;
    public OrderController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/health")
    public Map<String, Object> health() {
        String version = jdbc.queryForObject("SELECT VERSION()", String.class);
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        return Map.of("status", "UP", "database", "connected", "mysqlVersion", version, "orders", count);
    }

    @GetMapping("/orders")
    public List<Map<String, Object>> orders() {
        return jdbc.queryForList("SELECT id, customer_name, amount, status FROM orders ORDER BY id");
    }

    @PostMapping("/orders")
    public Map<String, Object> create(@RequestBody NewOrder request) {
        jdbc.update("INSERT INTO orders(customer_name, amount, status) VALUES (?, ?, 'PLACED')",
                request.customerName(), request.amount());
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return Map.of("id", id, "customerName", request.customerName(),
                "amount", request.amount(), "status", "PLACED");
    }

    public record NewOrder(String customerName, double amount) {}
}
