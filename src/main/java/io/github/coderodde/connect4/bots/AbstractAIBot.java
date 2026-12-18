package io.github.coderodde.connect4.bots;

/**
 * Specifies the API for the state movement algorithms.
 */
public abstract sealed class AbstractAIBot permits AlphaBetaPruningBot,
                                                   MinimaxBot,
                                                   MTDfBot,
                                                   NegaScoutBot,
                                                   PVSBot,
                                                   SSSStarBot {

    /**
     * The number of expansions.
     */
    protected int numberOfExpansions;
    
    /**
     * The number of leaves encountered.
     */
    protected int numberOfLeaves;
    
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
}
