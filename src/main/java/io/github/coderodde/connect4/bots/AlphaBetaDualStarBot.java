package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.AbstractAIBot.INF;
import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.HashMap;
import java.util.Objects;

public final class AlphaBetaDualStarBot extends AbstractAIBot {
    
    public AlphaBetaDualStarBot() {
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
        return "AB-DUAL*";
    }
    
    private int alphaBetaSSSStar(ConnectFourBoard   board,
                                 int                depth,
                                 PlayerType         playerType,
                                 HeuristicFunction  heuristicFunction) {
        
        int g = -INF;
        int gamma;
        
        do {
            gamma = g;
            
            g = alphaBetaWithMemory(board, 
                                    depth,
                                    gamma, 
                                    gamma + 1,
                                    playerType, 
                                    heuristicFunction);
        } while (g != gamma);
        
        return g;
    }
}
