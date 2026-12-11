package io.github.coderodde.connect4.bots;

/**
 * 
 */
public enum PlayerType {
    
    MAXIMIZING_PLAYER('X'),
    MINIMIZING_PLAYER('O');
    
    private final char symbol;
    
    private PlayerType(char symbol) {
        this.symbol = symbol;
    }
    
    public PlayerType flip() {
        return this == MAXIMIZING_PLAYER 
                ? MINIMIZING_PLAYER
                : MAXIMIZING_PLAYER;
    }
    
    @Override
    public String toString() {
        return Character.toString(symbol);
    }
}
