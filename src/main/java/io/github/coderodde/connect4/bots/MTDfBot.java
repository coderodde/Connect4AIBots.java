package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.Shared.MOVE_ORDER;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *
 */
public final class MTDfBot extends AbstractAIBot {

    private static final int INF = Integer.MAX_VALUE;
    
    private record TranspositionTableKey(ConnectFourBoard   board,
                                         int                depth,
                                         PlayerType         playerType) {}
    
    private static final class TranspositionTableEntry {
        int lowerBound = -INF;
        int upperBound = +INF;
        
        ConnectFourBoard bestMove;
    }
    
    private final Map<TranspositionTableKey,
                      TranspositionTableEntry> transpositionTable = 
            new HashMap<>();
    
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
        transpositionTable.clear();
        
        if (board.isTerminal()) {
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        return wrapResults(mtdf(board,
                                depth,
                                playerType,
                                heuristicFunction,
                                0));
    }

    @Override
    public String getAlgorithmName() {
        return "MTD(f)";
    }
    
    private ConnectFourBoard mtdf(ConnectFourBoard      board,
                                  int                   depth,
                                  PlayerType            playerType,
                                  HeuristicFunction     heuristicFunction,
                                  int                   firstGuess) {
        int g           = firstGuess;
        int lowerBound  = -INF;
        int upperBound  = +INF;
        
        while (lowerBound < upperBound) {
            
            int beta = g == lowerBound ? g + 1 : g;
            
            g = alphaBetaWithMemory(board,
                                    depth,
                                    beta - 1,
                                    beta,
                                    playerType,
                                    heuristicFunction);
            if (g < beta) {
                upperBound = g;
            } else {
                lowerBound = g;
            }
        }
        
        TranspositionTableKey key = 
                new TranspositionTableKey(board, 
                                          depth,
                                          playerType);
        
        return transpositionTable.get(key).bestMove;
    }
    
    private int alphaBetaWithMemory(ConnectFourBoard    board,
                                    int                 depth,
                                    int                 alpha,
                                    int                 beta,
                                    PlayerType          playerType,
                                    HeuristicFunction   heuristicFunction) {
        
        TranspositionTableKey key = 
                new TranspositionTableKey(board,
                                          depth,
                                          playerType);
        
        TranspositionTableEntry entry = 
                transpositionTable.computeIfAbsent(
                        key, _ -> new TranspositionTableEntry());
        
        if (entry.lowerBound >= beta) {
            return entry.lowerBound;
        }
        
        if (entry.upperBound <= alpha) {
            return entry.upperBound;
        }
        
        alpha = Math.max(alpha, entry.lowerBound);
        beta  = Math.min(beta,  entry.upperBound);
        
        int originalAlpha = alpha;
        int originalBeta  = beta;
        
        if (depth == 0 || board.isTerminal()) {
            ++numberOfLeaves;
            
            int score = heuristicFunction.evaluate(board, depth);
            
            entry.lowerBound = score;
            entry.upperBound = score;
            
            return score;
        }
        
        ++numberOfExpansions;
        
        boolean maximizing = playerType == MAXIMIZING_PLAYER;
        
        int g = maximizing ? -INF
                           : +INF;
        
        ConnectFourBoard bestMove = null;
        
        for (int column : MOVE_ORDER) {
            
            ConnectFourBoard childBoard = new ConnectFourBoard(board);
            
            if (!childBoard.makePly(column, playerType)) {
                continue;
            }
            
            int score = alphaBetaWithMemory(childBoard, 
                                            depth - 1,
                                            alpha,
                                            beta, 
                                            playerType.flip(),
                                            heuristicFunction);
            
            if (maximizing) {
                if (bestMove == null || g < score) {
                    g        = score;
                    bestMove = childBoard;
                }
            
                alpha = Math.max(alpha, g);
            } else {
                if (bestMove == null || g > score) {
                    g        = score;
                    bestMove = childBoard;
                }
                
                beta = Math.min(beta, g);
            }
            
            if (alpha >= beta) {
                break;
            }
        }
        
        if (g <= originalAlpha) {
            entry.upperBound = Math.min(entry.upperBound, g);
            
            if (!maximizing) {
                entry.bestMove = bestMove;
            }
        } else if (g >= originalBeta) {
            entry.lowerBound = Math.max(entry.lowerBound, g);
            
            if (maximizing) {
                entry.bestMove = bestMove;
            }
        } else {
            entry.lowerBound = g;
            entry.upperBound = g;
            entry.bestMove   = bestMove;
        }
        
        return g;
    }
}
