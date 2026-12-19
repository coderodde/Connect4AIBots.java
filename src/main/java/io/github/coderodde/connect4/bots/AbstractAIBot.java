package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import java.util.Map;

/**
 * Specifies the API for the state movement algorithms.
 */
public abstract sealed class AbstractAIBot permits AlphaBetaDualStarBot,
                                                   AlphaBetaPruningBot,
                                                   AlphaBetaSSSStarBot,
                                                   MinimaxBot,
                                                   MTDfBot,
                                                   NegaScoutBot,
                                                   PVSBot,
                                                   SSSStarBot {
    
    protected static final int INF = Integer.MAX_VALUE;
    
    protected static final int[] MOVE_ORDER = { 3, 2, 4, 1, 5, 0, 6 };

    /**
     * The number of expansions.
     */
    protected int numberOfExpansions;
    
    /**
     * The number of leaves encountered.
     */
    protected int numberOfLeaves;
    
    protected final Map<TranspositionTableKey,
                        TranspositionTableEntry> transpositionTable;
    
    protected AbstractAIBot(Map<TranspositionTableKey,
                                TranspositionTableEntry> transpositionTable) {
        
        this.transpositionTable = transpositionTable;
    }
    
    /**
     * Returns the next move starting from {@code board}.
     * 
     * @param board             the search starting state.
     * @param depth             the search depth.
     * @param playerType        the type of the player making a ply.
     * @param heuristicFunction the heuristic function to use.
     * 
     * @return the result object describing the next move, number of leaves and
     *         the number of game tree node expansions.
     */
    public abstract Result search(ConnectFourBoard board,
                                  int depth,
                                  PlayerType playerType,
                                  HeuristicFunction heuristicFunction);
    
    /**
     * Returns the human-readable name of this algorithm.
     * 
     * @return the name of this algorithm.
     */
    public abstract String getAlgorithmName();
    
    /**
     * Stores the search related data: the next board, the number of leaves and
     * the number of game tree node expansions in the search process.
     */
    public static final record Result(ConnectFourBoard board, 
                                      int numberOfExpansions,
                                      int numberOfLeaves) {}
    
    /**
     * Sets both the counters to zero.
     */
    protected void zeroCounters() {
        numberOfExpansions = 0;
        numberOfLeaves     = 0;
    }
    
    protected int alphaBetaWithMemory(ConnectFourBoard    board,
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
    
    protected ConnectFourBoard 
        findBestMove(ConnectFourBoard   board,
                     int                depth,
                     int                value,
                     PlayerType         playerType,
                     HeuristicFunction  heuristicFunction) {
            
         PlayerType opponent = playerType.flip();
         
         ++numberOfExpansions;
         
         for (int x : MOVE_ORDER) {
             if (!board.makePly(x, playerType)) {
                 continue;
             }
             
             int score = -alphaBetaWithMemory(board, 
                                              depth - 1, 
                                              -value,
                                              -value + 1, 
                                              playerType, 
                                              heuristicFunction);
             
             if (score == value) {
                 ConnectFourBoard result = new ConnectFourBoard(board);
                 
                 result.unmakePly(x);
                 
                 return result;
             }
             
             board.unmakePly(x);
         }
         
         throw new IllegalStateException("Should not get here.");
    }
    
    protected ConnectFourBoard findBestMove(
            ConnectFourBoard board,
            int depth,
            int value,
            PlayerType playerType,
            HeuristicFunction heuristicFunction,
            Map<Integer, TranspositionTableEntry> transpositionTable) {
        
        PlayerType opponent = playerType.flip();
        
        ++numberOfExpansions;
        
        for (int x : MOVE_ORDER) {
            if (!board.makePly(x, playerType)) {
                continue;
            }
            
            int score = -alphaBetaWithMemory(board, 
                                             depth - 1,
                                             -value, 
                                             -value + 1, 
                                             opponent, 
                                             heuristicFunction);
            
            if (score >= value) {
                return new ConnectFourBoard(board);
            }
            
            board.unmakePly(x);
        }
        
        throw new IllegalStateException("Should not get here.");
    }
    
    /**
     * Wraps the expansion and leaf counters with the input board.
     * 
     * @param board the board to wrap into the result object.
     * 
     * @return the result object.
     */
    protected Result wrapResults(ConnectFourBoard board) {
        return new Result(board, 
                          numberOfExpansions, 
                          numberOfLeaves);
    }
    
    record TranspositionTableKey(ConnectFourBoard   board,
                                 int                depth,
                                 PlayerType         playerType) {}
    
    static final class TranspositionTableEntry {
        int lowerBound = -INF;
        int upperBound = +INF;
        
        ConnectFourBoard bestMove;
    }
}
