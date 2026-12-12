package io.github.coderodde.connect4.bots.benchmark;

import io.github.coderodde.connect4.bots.AbstractAIBot;
import io.github.coderodde.connect4.bots.AbstractAIBot.Result;
import io.github.coderodde.connect4.bots.ConnectFourBoard;
import io.github.coderodde.connect4.bots.HeuristicFunction;
import io.github.coderodde.connect4.bots.PlayerType;
import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import io.github.coderodde.connect4.bots.SimplifiedHeuristicFunction;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implements the runnable for the benchmarking a particular AI bot.
 */
final class AIBotBenchmarkRunnable implements Runnable {
    
    private static final int DEPTH   = 4;
    private static final int REPEATS = 5;
    private static final HeuristicFunction HEURISTIC_FUNCTION = 
            new SimplifiedHeuristicFunction();
    
    private Result firstRunResult;
    private final AbstractAIBot bot;
    private final List<ConnectFourBoard> gameHistory = new ArrayList<>();
    
    AIBotBenchmarkRunnable(AbstractAIBot bot) {
        this.bot = bot;
    }

    @Override
    public void run() {
        boolean firstIteration = true;
        
        for (int i = 0; i < REPEATS; ++i) {
            gameHistory.clear();

            ConnectFourBoard board = new ConnectFourBoard();
            PlayerType player      = MAXIMIZING_PLAYER;

            while (true) {
                gameHistory.add(board);

                Result result = bot.search(board, 
                                           DEPTH, 
                                           player, 
                                           HEURISTIC_FUNCTION);
                
                board         = result.board();
                
                if (firstIteration) {
                    firstIteration = false;
                    firstRunResult = result;
                }

                if (board == null) {
                    break;
                }

                player = player.flip();
            }
        }
    }
    
    public List<ConnectFourBoard> getHistory() {
        return Collections.unmodifiableList(gameHistory);
    }
    
    public Result getFirstRunResult() {
        return firstRunResult;
    }
}
