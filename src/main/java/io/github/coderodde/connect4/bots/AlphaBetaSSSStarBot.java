package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.AbstractAIBot.INF;
import java.util.HashMap;
import java.util.Objects;

/**
 *
 */
public final class AlphaBetaSSSStarBot extends AbstractAIBot {
    
    public AlphaBetaSSSStarBot() {
        super(new HashMap<>());
    }
    
    @Override
    public AbstractAIBot.Result search(ConnectFourBoard board, 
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
        
        int value = alphaBetaSSSStar(board,
                                     depth,
                                     playerType,
                                     heuristicFunction);
        
        return wrapResults(
                findBestMove(board,
                             depth, 
                             value,
                             playerType, 
                             heuristicFunction));
    }

    @Override
    public String getAlgorithmName() {
        return "AB-SSS*";
    }
    
    private int alphaBetaSSSStar(ConnectFourBoard   board,
                                 int                depth,
                                 PlayerType         playerType,
                                 HeuristicFunction  heuristicFunction) {
        
        int g = INF;
        int gamma;
        
        do {
            gamma = g;
            
            g = alphaBetaWithMemory(board, 
                                    depth - 1, 
                                    gamma - 1, 
                                    gamma,
                                    playerType, 
                                    heuristicFunction);
        } while (g != gamma);
        
        return g;
    }
}
