package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.Objects;

public final class MinimaxBot extends AbstractAIBot {

    public MinimaxBot() {
        super(null);
    }
    
    @Override
    public String getAlgorithmName() {
        return "Minimax";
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
        
        int bestValue  = maximizing ? Integer.MIN_VALUE
                                    : Integer.MAX_VALUE;
        
        int bestColumn = -1;
        
        PlayerType opponent = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int value = minimaxImpl(board,
                                    depth - 1,
                                    opponent,
                                    heuristicFunction);
            
            board.unmakePly(column);
            
            if (bestColumn == -1 || 
                    (maximizing ? value > bestValue 
                                : value < bestValue)) {
                
                bestValue  = value;
                bestColumn = column;
            }
        }
        
        if (bestColumn == -1) {
            throw new IllegalStateException("Shoould not get here.");
        }
        
        ConnectFourBoard bestMoveBoard = new ConnectFourBoard(board);
        bestMoveBoard.makePly(bestColumn, playerType);
        
        return wrapResults(bestMoveBoard);
    }
    
    private int minimaxImpl(ConnectFourBoard board,
                            int depth,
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
            
            int value = minimaxImpl(board, 
                                    depth - 1,
                                    opponent,
                                    heuristicFunction);
            
            board.unmakePly(column);
            
            bestValue = maximizing ? Math.max(bestValue, value)
                                   : Math.min(bestValue, value);
        }
        
        return bestValue;
    }
}
