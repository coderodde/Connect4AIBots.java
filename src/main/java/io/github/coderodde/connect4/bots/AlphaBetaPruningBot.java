package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.Objects;

public final class AlphaBetaPruningBot extends AbstractAIBot {

    public AlphaBetaPruningBot() {
        super(null);
    }
    
    @Override
    public String getAlgorithmName() {
        return "Alpha-beta pruning";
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
                "The search depth must be posiitive. Received: " + depth
            );
        }
        
        zeroCounters();
        
        if (board.isTie() || 
            board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        boolean maximizing = playerType == MAXIMIZING_PLAYER;
        
        int alpha = Integer.MIN_VALUE;
        int beta  = Integer.MAX_VALUE;
        
        int bestValue  = maximizing ? alpha : beta;
        int bestColumn = -1;
        
        PlayerType opponent = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int value = alphaBetaImpl(board,
                                      depth - 1,
                                      alpha,
                                      beta,
                                      opponent,
                                      heuristicFunction);
            
            board.unmakePly(column);
            
            if (bestColumn == -1 || 
                    (maximizing ? value > bestValue : value < bestValue)) {
                
                bestValue  = value;
                bestColumn = column;
            }
            
            if (maximizing) {
                alpha = Math.max(alpha, bestValue);
            } else {
                beta = Math.min(beta, bestValue);
            }
        }
        
        if (bestColumn == -1) {
            throw new IllegalStateException("Should not get here.");
        }
        
        ConnectFourBoard bestMoveBoard = new ConnectFourBoard(board);
        bestMoveBoard.makePly(bestColumn, playerType);
        
        return wrapResults(bestMoveBoard);
    }
    
    private int alphaBetaImpl(ConnectFourBoard board,
                              int depth,
                              int alpha,
                              int beta,
                              PlayerType playerType,
                              HeuristicFunction heuristicFunction) {
        if (board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            
            ++numberOfLeaves;
            return heuristicFunction.evaluate(board, depth);
        }
        
        if (board.isTie()) {
            ++numberOfLeaves;
            return 0;
        }
        
        if (depth == 0) {
            ++numberOfLeaves;
            return heuristicFunction.evaluate(board, depth);
        }
        
        ++numberOfExpansions;
        
        boolean maximizing = playerType == MAXIMIZING_PLAYER;
        
        int bestValue = maximizing ? Integer.MIN_VALUE
                                   : Integer.MAX_VALUE;
        
        PlayerType opponent = playerType.flip();
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int value = alphaBetaImpl(board, 
                                      depth - 1,
                                      alpha,
                                      beta,
                                      opponent,
                                      heuristicFunction);
            
            board.unmakePly(column);
            
            if (maximizing) {
                bestValue = Math.max(bestValue, value);
                alpha     = Math.max(bestValue, alpha);
            } else {
                bestValue = Math.min(bestValue, value);
                beta      = Math.min(bestValue, beta);
            }
            
            if (alpha >= beta) {
                break;
            }
        }
        
        return bestValue;
    }
}
