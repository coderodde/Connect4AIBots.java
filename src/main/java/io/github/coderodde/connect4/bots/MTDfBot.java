package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.HashMap;
import java.util.Objects;

public final class MTDfBot extends AbstractAIBot {
    
    public MTDfBot() {
        super(new HashMap<>());
    }
    
    @Override
    public Result search(ConnectFourBoard   board, 
                         int                depth,
                         PlayerType         playerType, 
                         HeuristicFunction  heuristicFunction) {
    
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
        
        if (board.isTie() ||
            board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        int value = mtdf(board,
                         depth,
                         playerType,
                         heuristicFunction,
                         0);
        
        return wrapResults(
                findBestMove(board, 
                             depth,
                             value, 
                             playerType, 
                             heuristicFunction));
    }

    @Override
    public String getAlgorithmName() {
        return "MTD(f)";
    }
    
    private int mtdf(ConnectFourBoard      board,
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
        
        return g;
    }
}
