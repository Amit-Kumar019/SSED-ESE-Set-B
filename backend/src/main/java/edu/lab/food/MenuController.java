package edu.lab.food;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MenuController {
  private static final Logger log = LoggerFactory.getLogger(MenuController.class);

  private final JdbcTemplate jdbcTemplate;
  private volatile boolean schemaInitialized = false;

  private final List<Map<String, Object>> menu = new CopyOnWriteArrayList<>(List.of(
    Map.of("id", 1, "name", "Margherita Pizza", "price", 249),
    Map.of("id", 2, "name", "Veg Burger", "price", 129),
    Map.of("id", 3, "name", "Pasta Alfredo", "price", 199)
  ));

  public MenuController(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  private void ensureOrdersTable() {
    if (schemaInitialized) {
      return;
    }
    synchronized (this) {
      if (!schemaInitialized) {
        jdbcTemplate.execute(
          "CREATE TABLE IF NOT EXISTS demo_orders ("
            + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
            + "order_id VARCHAR(64) NOT NULL, "
            + "items_summary VARCHAR(512) NOT NULL, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")"
        );
        schemaInitialized = true;
      }
    }
  }

  @GetMapping("/menu")
  public List<Map<String, Object>> menu(
      @RequestParam(name = "delayMs", required = false, defaultValue = "0") long delayMs,
      @RequestParam(name = "fail", required = false, defaultValue = "false") boolean fail) {
    if (delayMs > 0) {
      try {
        Thread.sleep(Math.min(delayMs, 10000L));
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
    if (fail) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Simulated backend failure");
    }
    return menu;
  }

  @PostMapping("/orders")
  public Map<String, Object> order(@RequestBody Map<String, Object> body) {
    String orderId = "FOOD-" + System.currentTimeMillis();
    Object items = body.getOrDefault("items", List.of());
    boolean persisted = false;
    try {
      ensureOrdersTable();
      jdbcTemplate.update(
        "INSERT INTO demo_orders (order_id, items_summary) VALUES (?, ?)",
        orderId,
        String.valueOf(items)
      );
      persisted = true;
    } catch (Exception ex) {
      log.warn("Could not persist demo order {} to MySQL: {}", orderId, ex.getMessage());
    }
    return Map.of(
      "message", "Demo order received",
      "orderId", orderId,
      "items", items,
      "persisted", persisted
    );
  }

  @GetMapping("/orders")
  public List<Map<String, Object>> listOrders() {
    ensureOrdersTable();
    return jdbcTemplate.queryForList(
      "SELECT id, order_id, items_summary, created_at FROM demo_orders ORDER BY id DESC LIMIT 20"
    );
  }

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }
}

@RestController
class HealthController {
  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }
}
