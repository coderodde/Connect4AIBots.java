package io.github.coderodde.connect4.bots.benchmark;

import io.github.coderodde.connect4.bots.ConnectFourBoard;
import static io.github.coderodde.connect4.bots.ConnectFourBoard.COLUMNS;
import static io.github.coderodde.connect4.bots.ConnectFourBoard.ROWS;
import io.github.coderodde.connect4.bots.HeuristicFunction;
import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import io.github.coderodde.connect4.bots.SimplifiedHeuristicFunction;
import io.github.coderodde.connect4.bots.VerboseHeuristicFunction;
import java.util.Random;

/**
 *
 * @author rodio
 */
public class Benchmark {
    
    private static final int N = 10_000;

    public static void main(String[] args) {
        ConnectFourBoard board = getRandomFullBoard();
        
        HeuristicFunction hv = new VerboseHeuristicFunction();
        HeuristicFunction hs = new SimplifiedHeuristicFunction();
        
        long t = System.nanoTime();
        
        for (int i = 0; i < N; ++i) {
            hv.evaluate(board, 5);
        }
        
        long d = System.nanoTime() - t;
        
        System.out.println("Verbose: " + d);
        
        t = System.nanoTime();
        
        for (int i = 0; i < N; ++i) {
            hs.evaluate(board, 5);
        }
        
        d = System.nanoTime() - t;
        
        System.out.println("Simplified: " + d);
    }

    private static ConnectFourBoard getRandomFullBoard() {
        Random random = new Random(13L);
        ConnectFourBoard board = new ConnectFourBoard();
        
        for (int y = 0; y < ROWS; ++y) {
            for (int x = 0; x < COLUMNS; ++x) {
                board.set(x, 
                          y, 
                          random.nextBoolean() ? 
                                  MAXIMIZING_PLAYER : 
                                  MINIMIZING_PLAYER);
            }
        }
        
        return board;
    }
}
