package io.github.coderodde.connect4.bots;

import java.util.Objects;

/**
 *
 */
public final class MTDfBot extends AbstractAIBot {
    
    public MTDfBot() {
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
}
