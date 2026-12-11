package io.github.coderodde.connect4.bots;

/**
 * 
 */
public sealed interface HeuristicFunction permits VerboseHeuristicFunction,
                                                  SimplifiedHeuristicFunction {
    
    public int evaluate(ConnectFourBoard board, int depth);
}
