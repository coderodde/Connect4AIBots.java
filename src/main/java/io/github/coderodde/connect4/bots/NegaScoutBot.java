package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.Objects;

public final class NegaScoutBot extends AbstractAIBot {

    public NegaScoutBot() {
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
        
        return wrapResults(negascoutRootImpl(board, 
                                             depth,
                                             -INF, 
                                             +INF, 
                                             playerType, 
                                             heuristicFunction));
    }

    @Override
    public String getAlgorithmName() {
        return "NegaScout";
    }
    
    private ConnectFourBoard
         negascoutRootImpl(ConnectFourBoard board,
                           int depth,
                           int alpha,
                           int beta,
                           PlayerType playerType,
                           HeuristicFunction heuristicFunction) {
    
        int best       = -INF;
        int b          = beta;
        int bestColumn = -1;
        
        PlayerType opponent = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int t = -negascoutImpl(board,
                                   depth - 1,
                                   -b,
                                   -alpha,
                                   opponent,
                                   heuristicFunction);
            
            if (b != beta && alpha < t && t < beta) {
                t = -negascoutImpl(board,
                                   depth - 1,
                                   -beta,
                                   -alpha,
                                   opponent,
                                   heuristicFunction);
            }
            
            board.unmakePly(column);
            
            if (bestColumn == -1 || best < t) {
                best       = t;
                bestColumn = column;
            }
            
            alpha = Math.max(alpha, t);
            
            if (alpha >= beta) {
                break;
            }
            
            b = alpha + 1;
        }
        
        if (bestColumn == -1) {
            throw new IllegalStateException("fdsfdsds");
        }
        
        ConnectFourBoard bestMoveBoard = new ConnectFourBoard(board);
        bestMoveBoard.makePly(bestColumn, playerType);
        
        return bestMoveBoard;
    }
         
    private int negascoutImpl(ConnectFourBoard board,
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
        
        int best = -INF;
        int b    = beta;
        
        PlayerType opponent = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int column : MOVE_ORDER) {
            if (!board.makePly(column, playerType)) {
                continue;
            }
            
            int t = -negascoutImpl(board, 
                                   depth - 1,
                                   -b,
                                   -alpha,
                                   opponent,
                                   heuristicFunction);
            
            if (b != beta && alpha < t && t < beta) {
                t = -negascoutImpl(board, 
                                   depth - 1,
                                   -beta,
                                   -alpha,
                                   opponent,
                                   heuristicFunction);
            }
            
            board.unmakePly(column);
            
            best  = Math.max(t, best);
            alpha = Math.max(t, alpha);
            
            if (alpha >= beta) {
                return best;
            }
            
            b = alpha + 1;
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
