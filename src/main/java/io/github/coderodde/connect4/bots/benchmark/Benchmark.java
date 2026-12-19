package io.github.coderodde.connect4.bots.benchmark;

import io.github.coderodde.connect4.bots.AbstractAIBot;
import io.github.coderodde.connect4.bots.AbstractAIBot.Result;
import io.github.coderodde.connect4.bots.AlphaBetaDualStarBot;
import io.github.coderodde.connect4.bots.AlphaBetaPruningBot;
import io.github.coderodde.connect4.bots.AlphaBetaSSSStarBot;
import io.github.coderodde.connect4.bots.MTDfBot;
import io.github.coderodde.connect4.bots.MinimaxBot;
import io.github.coderodde.connect4.bots.NegaScoutBot;
import io.github.coderodde.connect4.bots.PVSBot;
import io.github.coderodde.connect4.bots.SSSStarBot;
import io.github.coderodde.statistics.run.BenchmarkRunner;
import io.github.coderodde.statistics.run.BenchmarkSummary;
import io.github.coderodde.statistics.run.SignificanceLevel;
import org.openjdk.jol.info.GraphLayout;

/**
 * This class runs a benchmark over all implemented Tic Tac Toe AI bots.
 */
public final class Benchmark {
    
    private static final int BENCHMARK_ITERATIONS = 10;
    private static final double SIGNIFICANCE_LEVEL_VALUE = 0.01;
    private static final SignificanceLevel SIGNIFICANCE_LEVEL = 
                     new SignificanceLevel(SIGNIFICANCE_LEVEL_VALUE);
    
    private static final AbstractAIBot[] BOTS = {
        new MinimaxBot(),
        new AlphaBetaPruningBot(),
        new NegaScoutBot(),
        new PVSBot(),
        new MTDfBot(),
        new SSSStarBot(),
        new AlphaBetaSSSStarBot(),
        new AlphaBetaDualStarBot()
    };
    
    public static void main(String[] args) {
        warmup();
        benchmark();
    }
    
    private static void warmup() {
        System.out.println("Warming up...");
        
        long startTime = System.currentTimeMillis();
        
        benchmarkImpl(false);
        
        long duration = System.currentTimeMillis() - startTime;
        
        System.out.println(
            "Warming up done in %d milliseconds!".formatted(duration));
    }
    
    private static void benchmark() {
        benchmarkImpl(true);
    }
    
    private static void benchmarkImpl(boolean doPrint) {
        BenchmarkRunner[] benchmarkRunners = createBenchmarkRunners();
        AIBotBenchmarkRunnable[] benchmarkRunnables = 
            createBenchmarkRunnables();
        
        for (int botIndex = 0; botIndex < BOTS.length; ++botIndex) {
            benchmarkRunners[botIndex].measure(benchmarkRunnables[botIndex],
                                               BENCHMARK_ITERATIONS);
        }
        
        if (doPrint) {
            
            System.out.println("=== Running time statistics ===");
            
            printSummaries(benchmarkRunners);
            
            System.out.println(
                "AI bots produce the same game: %b."
                    .formatted(gameHistoriesAreSame(benchmarkRunnables)));
            
            System.out.println();
            System.out.println("=== Space consuption statistics ===");
            
            printSpaceStatistics();
            
            System.out.println();
            System.out.println("=== Search statistics ===");
            
            printSearchStatistics(benchmarkRunnables);
        }
    }
    
    private static BenchmarkRunner[] createBenchmarkRunners() {
        BenchmarkRunner[] runners = new BenchmarkRunner[BOTS.length];
        
        for (int i = 0; i < runners.length; ++i) {
            runners[i] = new BenchmarkRunner(SIGNIFICANCE_LEVEL);
        }
        
        return runners;
    }
    
    private static AIBotBenchmarkRunnable[] createBenchmarkRunnables() {
        AIBotBenchmarkRunnable[] runnables = 
            new AIBotBenchmarkRunnable[BOTS.length];
        
        for (int i = 0; i < runnables.length; ++i) {
            runnables[i] = new AIBotBenchmarkRunnable(BOTS[i]);
        }
        
        return runnables;
    }
    
    private static int getLongestAlgorithmNameLength() {
        int longestNameLength = 0;
        
        for (AbstractAIBot bot : BOTS) {
            longestNameLength = Math.max(longestNameLength, 
                                         bot.getAlgorithmName().length());
        }
        
        return longestNameLength;
    }

    private static void printSummaries(BenchmarkRunner[] benchmarkRunners) {
        String format = getAlgorithmNameFormatString();
        
        for (int i = 0; i < benchmarkRunners.length; ++i) {
            AbstractAIBot bot = BOTS[i];
            
            BenchmarkSummary summary = 
                benchmarkRunners[i].getBenchmarkSummary();
            
            System.out.println(format.formatted(bot.getAlgorithmName(), summary));
        }
    }
    
    private static boolean gameHistoriesAreSame(
        AIBotBenchmarkRunnable[] benchmarkRunnables) {
        
        if (benchmarkRunnables.length < 2) {
            throw new IllegalArgumentException("Nothing to compare.");
        }
        
        for (int i = 0; i < benchmarkRunnables.length - 1; ++i) {
            AIBotBenchmarkRunnable runnable1 = benchmarkRunnables[i];
            AIBotBenchmarkRunnable runnable2 = benchmarkRunnables[i + 1];
            
            if (!runnable1.getHistory().equals(runnable2.getHistory())) {
                return false;
            }
        }
        
        return true;
    }
    
    private static String getAlgorithmNameFormatString() {
        int algorithmNameLength = getLongestAlgorithmNameLength();
        
        return "%%%ds: %%s".formatted(algorithmNameLength);
    }
    
    private static void 
            printSearchStatistics(AIBotBenchmarkRunnable[] runnables) {
                
                // TODO: REFACTOR.
        int maxAlgorithmNameLength = getLongestAlgorithmNameLength();
        int maxExpansionsCount     = getIntStringLength(
                                        getMaximumExpansionsCount(runnables));
        
        int maxLeavesCount         = getIntStringLength(
                                        getMaximumLeavesCount(runnables));
        String format = "%" 
                      + maxAlgorithmNameLength 
                      + "s: expansions: %" 
                      + maxExpansionsCount
                      + "d, leaves: %"
                      + maxLeavesCount 
                      + "d";
        
        for (int i = 0; i < BOTS.length; ++i) {
            AbstractAIBot bot = BOTS[i];
            
            Result result = runnables[i].getFirstRunResult();
            
            System.out.println(
                format.formatted(
                    bot.getAlgorithmName(), 
                    result.numberOfExpansions(),
                    result.numberOfLeaves()));
        }
    }
            
    private static int 
        getMaximumLeavesCount(AIBotBenchmarkRunnable[] runnables) {
        
        int count = 0;
        
        for (AIBotBenchmarkRunnable runnable : runnables) {
            count = Math.max(count, runnable.getFirstRunResult()
                                            .numberOfLeaves());
        }
        
        return count;
    }
            
    private static int 
        getMaximumExpansionsCount(AIBotBenchmarkRunnable[] runnables) {
        
        int count = 0;
        
        for (AIBotBenchmarkRunnable runnable : runnables) {
            count = Math.max(count, runnable.getFirstRunResult()
                                            .numberOfExpansions());
        }
        
        return count;
    }
        
    private static int getIntStringLength(int i) {
        return Integer.toString(i).length();
    }

    private static void printSpaceStatistics() {
        long[] sizes     = new long[BOTS.length];
        long largestSize = 0L;
        
        for (int i = 0; i < sizes.length; ++i) {
            long size = GraphLayout.parseInstance(BOTS[i]).totalSize();
        
            largestSize = Math.max(largestSize, size);
            sizes[i]    = size;
        }
        
        int bytesFieldMaxLength = Long.toString(largestSize).length();
        
        String format = "%" 
                      + getLongestAlgorithmNameLength() 
                      + "s: %"
                      + bytesFieldMaxLength
                      + "d%n";
        
        for (int i = 0; i < BOTS.length; ++i) {
            AbstractAIBot bot = BOTS[i];
            
            System.out.print(
                format.formatted(bot.getAlgorithmName(),
                                 sizes[i]));
            
        }
    }
}
