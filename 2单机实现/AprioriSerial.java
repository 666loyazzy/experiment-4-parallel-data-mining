import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AprioriSerial {
    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("AprioriSerial <input> <output> <minimum-support-count>");
        long minimumSupport = Long.parseLong(args[2]);
        if (minimumSupport <= 0) throw new IllegalArgumentException("Minimum support must be positive");
        List<Set<String>> transactions = new ArrayList<>();
        Map<String, Long> counts = new HashMap<>();
        for (String line : Files.readAllLines(Paths.get(args[0]), StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            Set<String> transaction = AprioriCommon.parse(line);
            transactions.add(transaction);
            for (String item : transaction) counts.merge(item, 1L, Long::sum);
        }
        Map<String, Long> all = new TreeMap<>();
        Map<String, Long> frequent = new TreeMap<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            if (entry.getValue() >= minimumSupport) frequent.put(entry.getKey(), entry.getValue());
        }
        while (!frequent.isEmpty()) {
            all.putAll(frequent);
            Map<String, List<String>> candidates = AprioriCommon.candidates(frequent.keySet());
            counts.clear();
            for (Set<String> transaction : transactions) {
                for (Map.Entry<String, List<String>> entry : candidates.entrySet()) {
                    if (transaction.containsAll(entry.getValue())) counts.merge(entry.getKey(), 1L, Long::sum);
                }
            }
            frequent = new TreeMap<>();
            for (Map.Entry<String, Long> entry : counts.entrySet()) {
                if (entry.getValue() >= minimumSupport) frequent.put(entry.getKey(), entry.getValue());
            }
        }
        Path output = Paths.get(args[1]);
        if (output.getParent() != null) Files.createDirectories(output.getParent());
        Files.write(output, AprioriCommon.format(all), StandardCharsets.UTF_8);
    }
}
