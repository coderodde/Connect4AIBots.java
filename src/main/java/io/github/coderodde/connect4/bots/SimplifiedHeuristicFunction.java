package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.ConnectFourBoard.COLUMNS;
import static io.github.coderodde.connect4.bots.ConnectFourBoard.ROWS;
import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;

/**
 *
 */
public final class SimplifiedHeuristicFunction implements HeuristicFunction {

    private static final int TWO_BLOCKS_SCORE   = 1;
    private static final int THREE_BLOCKS_SCORE = 10;
    private static final int VICTORY_SCORE      = 1_000_000;
    
    @Override
    public int evaluate(ConnectFourBoard board, int depth) {
        if (board.isWinningFor(MINIMIZING_PLAYER)) {
            return -VICTORY_SCORE - depth;
        }
        
        if (board.isWinningFor(MAXIMIZING_PLAYER)) {
            return +VICTORY_SCORE + depth;
        }
        
        return evaluateDirection(board, 1,  0) +
               evaluateDirection(board, 0,  1) +
               evaluateDirection(board, 1, -1) +
               evaluateDirection(board, 1,  1);
            }

    private static int evaluateDirection(ConnectFourBoard board, 
                                         int dx,
                                         int dy) {
        int sum = 0;
        
        for (int y = 0; y < ROWS; ++y) {
            for (int x = 0; x < COLUMNS; ++x) {
                PlayerType player = board.get(x, y);
                
                if (player != MAXIMIZING_PLAYER &&
                    player != MINIMIZING_PLAYER) {
                    continue;
                }
                
                int x2 = x + dx;
                int y2 = y + dy;
                
                if (!isWithinBoard(x2, y2) || board.get(x2, y2) != player) {
                    continue;
                }
                
                int sign = player == MAXIMIZING_PLAYER ? 1 : -1;
                
                sum += sign * TWO_BLOCKS_SCORE;
                
                int x3 = x2 + dx;
                int y3 = y2 + dy;
                
                if (isWithinBoard(x3, y3) && board.get(x3, y3) == player) {
                    sum += sign * THREE_BLOCKS_SCORE;
                }
                
//                int x4 = x3 + dx;
//                int y4 = y3 + dy;
//                
//                if (isWithinBoard(x4, y4) && board.get(x4, y4) == player) {
//                    return sign * (VICTORY_SCORE + depth);
//                }
            }
        }
        
        return sum;
    }

    private static boolean isWithinBoard(int x, int y) {
        return x >= 0 && x < COLUMNS &&
               y >= 0 && y < ROWS;
    }
}
