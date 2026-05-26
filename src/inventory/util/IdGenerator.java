package inventory.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe unique ID generator.
 * Format: &lt;CATEGORY_PREFIX&gt;-&lt;TIMESTAMP&gt;-&lt;SEQUENCE&gt;
 * Example: ELEC-1716825600000-001
 */
public class IdGenerator {

    private static final AtomicLong sequence = new AtomicLong(0);

    private IdGenerator() {}

    public static String generate(String category) {
        String prefix = (category != null && !category.isBlank())
            ? category.trim().toUpperCase().replaceAll("\\s+", "_").substring(0, Math.min(6, category.trim().length()))
            : "PROD";
        long ts  = System.currentTimeMillis();
        long seq = sequence.incrementAndGet();
        return String.format("%s-%d-%03d", prefix, ts, seq);
    }
}
