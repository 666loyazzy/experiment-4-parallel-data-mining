import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import scala.Tuple2;

public class AprioriSpark {
    private static Iterator<Tuple2<String, Long>> records(Map<String, Long> counts) {
        List<Tuple2<String, Long>> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) result.add(new Tuple2<>(entry.getKey(), entry.getValue()));
        return result.iterator();
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("AprioriSpark <input> <output> <minimum-support-count>");
        long minimumSupport = Long.parseLong(args[2]);
        if (minimumSupport <= 0) throw new IllegalArgumentException("Minimum support must be positive");
        try (JavaSparkContext context = new JavaSparkContext(new SparkConf().setAppName("Apriori"))) {
            JavaRDD<Set<String>> transactions = context.textFile(args[0], 2)
                    .filter(line -> !line.isBlank()).map(AprioriCommon::parse).cache();
            JavaPairRDD<String, Long> singles = transactions.mapPartitionsToPair(rows -> {
                Map<String, Long> local = new HashMap<>();
                while (rows.hasNext()) {
                    for (String item : rows.next()) local.merge(item, 1L, Long::sum);
                }
                return records(local);
            }).reduceByKey(Long::sum);
            Map<String, Long> frequent = new TreeMap<>(singles.filter(entry -> entry._2 >= minimumSupport).collectAsMap());
            Map<String, Long> all = new TreeMap<>();
            while (!frequent.isEmpty()) {
                all.putAll(frequent);
                Map<String, List<String>> candidates = AprioriCommon.candidates(frequent.keySet());
                if (candidates.isEmpty()) break;
                JavaPairRDD<String, Long> counts = transactions.mapPartitionsToPair(rows -> {
                    Map<String, Long> local = new HashMap<>();
                    while (rows.hasNext()) {
                        Set<String> transaction = rows.next();
                        for (Map.Entry<String, List<String>> entry : candidates.entrySet()) {
                            if (transaction.containsAll(entry.getValue())) local.merge(entry.getKey(), 1L, Long::sum);
                        }
                    }
                    return records(local);
                }).reduceByKey(Long::sum);
                frequent = new TreeMap<>(counts.filter(entry -> entry._2 >= minimumSupport).collectAsMap());
            }
            context.parallelize(AprioriCommon.format(all), 1).saveAsTextFile(args[1]);
            transactions.unpersist();
        }
    }
}
