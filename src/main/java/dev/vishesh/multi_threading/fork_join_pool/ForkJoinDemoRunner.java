package dev.vishesh.multi_threading.fork_join_pool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

@Component
@Order(10)
public class ForkJoinDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(ForkJoinDemoRunner.class);

    @Override
    public void run(String... args) throws Exception {
        log.info("========== Starting ForkJoinPool Demo ==========");

        // Scenario: A wealth management system needs to calculate the total Net Asset Value (NAV) 
        // of a massive portfolio containing 10,000 distinct assets.
        // Each asset requires a small calculation (simulated by a 1ms sleep).
        
        int numberOfAssets = 10_000;
        List<Asset> largePortfolio = new ArrayList<>(numberOfAssets);
        for (int i = 0; i < numberOfAssets; i++) {
            largePortfolio.add(new Asset("AST-" + i, 10, 150.50)); // Dummy values
        }

        log.info("Starting sequential calculation for baseline...");
        long startSeq = System.currentTimeMillis();
        double seqTotal = 0;
        for (Asset asset : largePortfolio) {
            seqTotal += asset.calculateValue();
        }
        long endSeq = System.currentTimeMillis();
        log.info("Sequential Total: {}, Time: {} ms", seqTotal, (endSeq - startSeq));

        log.info("Starting ForkJoinPool calculation...");
        
        // SDE-2 Concept: The common pool.
        // ForkJoinPool.commonPool() is available since Java 8. It sizes itself automatically 
        // based on the number of available CPU cores. It is the engine behind Java Parallel Streams.
        ForkJoinPool pool = ForkJoinPool.commonPool();
        log.info("ForkJoinPool Parallelism (Core count): {}", pool.getParallelism());

        long startFj = System.currentTimeMillis();
        
        // Create the root task covering the entire list
        PortfolioValuationTask rootTask = new PortfolioValuationTask(largePortfolio, 0, largePortfolio.size());
        
        // invoke() submits the task and blocks until the final result is ready
        double fjTotal = pool.invoke(rootTask);
        
        long endFj = System.currentTimeMillis();
        log.info("ForkJoinPool Total: {}, Time: {} ms", fjTotal, (endFj - startFj));

        log.info("========== ForkJoinPool Demo Completed ==========\n");
    }
}