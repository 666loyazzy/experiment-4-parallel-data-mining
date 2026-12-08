import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class AprioriCommon {
    public static Set<String> parse(String line) {
        Set<String> transaction = new HashSet<>();
        for (String value : line.split(",", -1)) {
            String item = value.trim();
            if (!item.matches("[a-z]+")) throw new IllegalArgumentException("Invalid item: " + item);
            transaction.add(item);
        }
        return transaction;
    }

    public static Map<String, List<String>> candidates(Set<String> previous) {
        List<String> ordered = new ArrayList<>(new TreeSet<>(previous));
        TreeSet<String> keys = new TreeSet<>();
        for (int i = 0; i < ordered.size(); i++) {
            List<String> left = Arrays.asList(ordered.get(i).split(","));
            for (int j = i + 1; j < ordered.size(); j++) {
                List<String> right = Arrays.asList(ordered.get(j).split(","));
                int size = left.size();
                if (!left.subList(0, size - 1).equals(right.subList(0, size - 1))) continue;
                List<String> candidate = new ArrayList<>(left);
                candidate.add(right.get(size - 1));
                boolean valid = true;
                for (int omitted = 0; omitted < candidate.size(); omitted++) {
                    List<String> subset = new ArrayList<>(candidate);
                    subset.remove(omitted);
                    if (!previous.contains(String.join(",", subset))) {
                        valid = false;
                        break;
                    }
                }
                if (valid) keys.add(String.join(",", candidate));
            }
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (String key : keys) result.put(key, Arrays.asList(key.split(",")));
        return result;
    }

    public static List<String> format(Map<String, Long> counts) {
        List<String> result = new ArrayList<>();
        for (String key : new TreeSet<>(counts.keySet())) result.add(key + "\t" + counts.get(key));
        return result;
    }
}
