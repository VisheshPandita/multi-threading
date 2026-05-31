package dev.vishesh.multi_threading.fork_join_pool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.RecursiveTask;

/**
 * Demonstrates a RecursiveTask for the ForkJoinPool.
 * SDE-2 Concept: Divide and Conquer for CPU-bound workloads.
 * 
 * If a task returns a result, extend RecursiveTask<V>.
 * If a task does NOT return a result, extend RecursiveAction.
 */
public class PortfolioValuationTask extends RecursiveTask<Double> {
    private static final Logger log = LoggerFactory.getLogger(PortfolioValuationTask.class);

    // The threshold at which the task is "small enough" to be computed sequentially 
    // rather than splitting it further. Tuning this is crucial for performance.
    private static final int THRESHOLD = 500;

    private final List<Asset> portfolio;
    private final int start;
    private final int end;

    public PortfolioValuationTask(List<Asset> portfolio, int start, int end) {
        this.portfolio = portfolio;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Double compute() {
        int length = end - start;

        // Base Case: If the workload is small enough, compute it directly.
        if (length <= THRESHOLD) {
            return computeSequentially();
        }

        // Recursive Case: Split the workload in half
        int mid = start + (length / 2);

        // Create sub-tasks
        PortfolioValuationTask leftTask = new PortfolioValuationTask(portfolio, start, mid);
        PortfolioValuationTask rightTask = new PortfolioValuationTask(portfolio, mid, end);

        // Concept: fork() submits the left task to the pool to be executed asynchronously
        leftTask.fork();

        // Concept: We compute the right task synchronously on the CURRENT thread.
        // This avoids creating an unnecessary extra thread when the current thread could just do the work.
        Double rightResult = rightTask.compute();

        // Concept: join() waits for the left task to finish and retrieves its result.
        // During join(), the ForkJoinPool employs "Work-Stealing" (if this thread is blocked waiting, 
        // it can steal work from another thread's queue).
        Double leftResult = leftTask.join();

        return leftResult + rightResult;
    }

    private Double computeSequentially() {
        // log.debug("Computing sequentially from index {} to {}", start, end);
        double totalValue = 0;
        for (int i = start; i < end; i++) {
            totalValue += portfolio.get(i).calculateValue();
        }
        return totalValue;
    }
}
