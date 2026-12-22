package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.Objects;

/**
 * Implements the
 * <a href="https://www.chessprogramming.org/Principal_Variation_Search">
 * Principal Variation Search</a> game tree search algorithm.
 */
public final class PVSBot extends AbstractAIBot {

    public PVSBot() {
        super(null);
    }
    
    @Override
    public Result search(ConnectFourBoard board, 
                         int depth, 
                         PlayerType playerType, 
                         HeuristicFunction heuristicFunction) {
        
        Objects.requireNonNull(board);
        Objects.requireNonNull(playerType);
        Objects.requireNonNull(heuristicFunction);
    
        if (depth < 1) {
            throw new IllegalArgumentException(
                "The search depth must be positive. Received: " + depth
            );
        }
        
        zeroCounters();
        
        if (board.isTie() ||
            board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        return wrapResults(pvsRootImpl(board, 
                                       depth,
                                       -INF, 
                                       +INF, 
                                       playerType, 
                                       heuristicFunction));
    }

    @Override
    public String getAlgorithmName() {
        return "Principal Variation Search";
    }
    
    private ConnectFourBoard
         pvsRootImpl(ConnectFourBoard board,
                     int depth,
                     int alpha,
                     int beta,
                     PlayerType playerType,
                     HeuristicFunction heuristicFunction) {
        
        int best       = -INF;
        int bestColumn = -1;
        
        boolean       firstChild = true;
        PlayerType    opponent   = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int value;
            
            if (firstChild) {
                value = -pvsImpl(board,
                                 depth - 1,
                                 -beta,
                                 -alpha, 
                                 opponent,
                                 heuristicFunction);
                
                firstChild = false;
            } else {
                value = -pvsImpl(board,
                                 depth  - 1,
                                 -alpha - 1,
                                 -alpha,
                                 opponent,
                                 heuristicFunction);
                
                if (alpha < value && value < beta) {
                    value = -pvsImpl(board,
                                     depth - 1,
                                     -beta,
                                     -alpha,
                                     opponent,
                                     heuristicFunction);
                }
            }
            
            board.unmakePly(column);
            
            if (bestColumn == -1 || best < value) {
                best       = value;
                bestColumn = column;
            }
            
            alpha = Math.max(alpha, value);
            
            if (alpha >= beta) {
                break;
            }
        }
        
        ConnectFourBoard bestMoveBoard = new ConnectFourBoard(board);
        
        bestMoveBoard.makePly(bestColumn, 
                              playerType);
        
        return bestMoveBoard;
    }
         
    private int pvsImpl(ConnectFourBoard board,
                        int depth,
                        int alpha,
                        int beta,
                        PlayerType playerType,
                        HeuristicFunction heuristicFunction) {
        
        if (board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            
            ++numberOfLeaves;
            
            return evaluate(board,
                            depth,
                            playerType,
                            heuristicFunction);
        }
        
        if (board.isTie()) {
            ++numberOfLeaves;
            
            return 0;
        }
        
        if (depth == 0) {
            ++numberOfLeaves;
            
            return evaluate(board, 
                            depth,
                            playerType,
                            heuristicFunction);
        }
        
        int        best         = -INF;
        boolean    firstChild   = true;
        PlayerType opponent     = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int value;
            
            if (firstChild) {
                value = -pvsImpl(board,
                                 depth - 1,
                                 -beta,
                                 -alpha,
                                 opponent,
                                 heuristicFunction);
                
                firstChild = false;
            } else {
                value = -pvsImpl(board,
                                 depth - 1,
                                 -alpha - 1,
                                 -alpha,
                                 opponent,
                                 heuristicFunction);
                
                if (alpha < value && value < beta) {
                    value = -pvsImpl(board,
                                     depth - 1,
                                     -beta,
                                     -alpha,
                                     opponent,
                                     heuristicFunction);
                }
            }
            
            board.unmakePly(column);
            
            best  = Math.max(value, best);
            alpha = Math.max(value, alpha);
            
            if (alpha >= beta) {
                break;
            }
        }
        
        return best;
    }
    
    private static int evaluate(ConnectFourBoard board,
                                int depth,
                                PlayerType playerType,
                                HeuristicFunction heuristicFunction) {
        
        int value = heuristicFunction.evaluate(board, depth);
        
        return playerType == MAXIMIZING_PLAYER ? value : -value;
    }
}
