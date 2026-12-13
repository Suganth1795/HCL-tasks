package com.hcl.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Day 23: AI Integration (Modern Java + SQL)
 * Validates 3 AI-generated Stream pipelines against a deterministic test dataset
 * with known expected answers, logging defects (side effects, wrong collectors,
 * unsafe Optional.get()) and verifying corrected implementations.
 */
public class StreamValidationLab {

    public record OrderRecord(
            String orderId,
            String customerId,
            String category,
            double amount,
            String status
    ) {}

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("DAY 23: AI STREAM PIPELINE VALIDATION LAB");
        System.out.println("================================================================================\n");

        List<OrderRecord> testDataset = List.of(
                new OrderRecord("ORD-01", "CUST-A", "Electronics", 500.00, "COMPLETED"),
                new OrderRecord("ORD-02", "CUST-A", "Books", 50.00, "COMPLETED"),
                new OrderRecord("ORD-03", "CUST-B", "Electronics", 300.00, "COMPLETED"),
                new OrderRecord("ORD-04", "CUST-B", "Books", 40.00, "CANCELLED"),
                new OrderRecord("ORD-05", "CUST-C", "Home", 200.00, "PENDING")
        );

        int passed = 0;
        if (validatePipeline1_CategoryRevenue(testDataset)) passed++;
        if (validatePipeline2_CustomerTotals(testDataset)) passed++;
        if (validatePipeline3_HighestPendingOrder(testDataset)) passed++;

        System.out.println("================================================================================");
        System.out.printf("VALIDATION SUMMARY: %d / 3 AI Stream Pipelines Verified & Corrected%n", passed);
        System.out.println("================================================================================");
        if (passed != 3) {
            throw new AssertionError("One or more stream validations failed!");
        }
    }

    /**
     * CASE 1: Side effects & external mutation vs pure Collectors.groupingBy.
     * Known Expected Answers (COMPLETED only):
     *   Electronics = 800.00 (500 + 300)
     *   Books       = 50.00  (ORD-04 is CANCELLED, excluded)
     */
    private static boolean validatePipeline1_CategoryRevenue(List<OrderRecord> orders) {
        System.out.println("[CASE 1] Completed Revenue by Category (Side-Effect / Parallel Safety)");
        Map<String, Double> expected = Map.of("Electronics", 800.00, "Books", 50.00);

        // AI-generated flawed pattern (external mutable list / map side effect):
        // orders.parallelStream().filter(...).forEach(o -> externalMap.merge(...)); // Race condition!
        List<String> aiSideEffectLog = new ArrayList<>();
        orders.stream()
                .filter(o -> "COMPLETED".equals(o.status()))
                .peek(o -> aiSideEffectLog.add(o.orderId())) // Anti-pattern: mutating external state in peek()
                .collect(Collectors.toList());

        // Corrected pure functional pipeline:
        Map<String, Double> actual = orders.stream()
                .filter(o -> "COMPLETED".equals(o.status()))
                .collect(Collectors.groupingBy(
                        OrderRecord::category,
                        Collectors.summingDouble(OrderRecord::amount)
                ));

        boolean ok = expected.equals(actual);
        System.out.println("  AI Defect    : Used peek()/forEach() with external mutable state (unsafe in parallel).");
        System.out.println("  Expected     : " + expected);
        System.out.println("  Actual (Fix) : " + actual);
        System.out.println("  Status       : " + (ok ? "PASS" : "FAIL") + "\n");
        return ok;
    }

    /**
     * CASE 2: Wrong collector (Collectors.toMap without merge function).
     * Known Expected Answers (all non-cancelled orders by customer):
     *   CUST-A = 550.00 (500 + 50)
     *   CUST-B = 300.00 (ORD-04 CANCELLED excluded)
     *   CUST-C = 200.00
     */
    private static boolean validatePipeline2_CustomerTotals(List<OrderRecord> orders) {
        System.out.println("[CASE 2] Total Non-Cancelled Spend per Customer (Collector Merge Function)");
        Map<String, Double> expected = new TreeMap<>(Map.of(
                "CUST-A", 550.00,
                "CUST-B", 300.00,
                "CUST-C", 200.00
        ));

        // Verify AI mistake throws IllegalStateException on duplicate key CUST-A:
        boolean aiBugReproduced = false;
        try {
            orders.stream()
                    .filter(o -> !"CANCELLED".equals(o.status()))
                    .collect(Collectors.toMap(OrderRecord::customerId, OrderRecord::amount));
        } catch (IllegalStateException ex) {
            aiBugReproduced = true;
        }

        // Corrected pipeline with merge function Double::sum and deterministic TreeMap:
        Map<String, Double> actual = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.status()))
                .collect(Collectors.toMap(
                        OrderRecord::customerId,
                        OrderRecord::amount,
                        Double::sum,
                        TreeMap::new
                ));

        boolean ok = aiBugReproduced && expected.equals(actual);
        System.out.println("  AI Defect    : Collectors.toMap(k, v) without merge fn threw IllegalStateException: " + aiBugReproduced);
        System.out.println("  Expected     : " + expected);
        System.out.println("  Actual (Fix) : " + actual);
        System.out.println("  Status       : " + (ok ? "PASS" : "FAIL") + "\n");
        return ok;
    }

    /**
     * CASE 3: Readability & unsafe Optional.get() on empty stream.
     * Known Expected Answers:
     *   Highest PENDING order = "ORD-05 ($200.00)"
     *   Highest REFUNDED order = "NONE" (no crash!)
     */
    private static boolean validatePipeline3_HighestPendingOrder(List<OrderRecord> orders) {
        System.out.println("[CASE 3] Highest Order by Status (Unsafe Optional.get() & Readability)");
        String expectedPending = "ORD-05 ($200.00)";
        String expectedRefunded = "NONE";

        // AI flawed pattern:
        // orders.stream().filter(o -> status.equals(o.status()))
        //       .sorted(Comparator.comparingDouble(OrderRecord::amount).reversed())
        //       .findFirst().get(); // Crashes with NoSuchElementException when empty!

        String actualPending = findHighestOrderLabel(orders, "PENDING");
        String actualRefunded = findHighestOrderLabel(orders, "REFUNDED");

        boolean ok = expectedPending.equals(actualPending) && expectedRefunded.equals(actualRefunded);
        System.out.println("  AI Defect    : Used .sorted().findFirst().get() (O(n log n) sort + crashes if empty).");
        System.out.println("  Expected     : PENDING=" + expectedPending + ", REFUNDED=" + expectedRefunded);
        System.out.println("  Actual (Fix) : PENDING=" + actualPending + ", REFUNDED=" + actualRefunded);
        System.out.println("  Status       : " + (ok ? "PASS" : "FAIL") + "\n");
        return ok;
    }

    private static String findHighestOrderLabel(List<OrderRecord> orders, String targetStatus) {
        Optional<OrderRecord> highest = orders.stream()
                .filter(o -> targetStatus.equals(o.status()))
                .max(Comparator.comparingDouble(OrderRecord::amount));

        return highest
                .map(o -> String.format("%s ($%.2f)", o.orderId(), o.amount()))
                .orElse("NONE");
    }
}
