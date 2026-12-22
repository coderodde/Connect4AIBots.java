package io.github.coderodde.connect4.bots;

import static io.github.coderodde.connect4.bots.ConnectFourBoard.COLUMNS;
import static io.github.coderodde.connect4.bots.PlayerType.MAXIMIZING_PLAYER;
import static io.github.coderodde.connect4.bots.PlayerType.MINIMIZING_PLAYER;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;

public final class SSSStarBot extends AbstractAIBot {

    public SSSStarBot() {
        super(null);
    }
    
    private enum Status {
        LIVE,
        SOLVED
    }
    
    private static final class Node {
        ConnectFourBoard    board;
        Node                parent;
        PlayerType          playerType;
        int                 depth;
        int[]               path;
        
        List<Node>          children;
        Node                bestChild;
        
        Node(ConnectFourBoard   board,
             Node               parent,
             PlayerType         playerType,
             int                depth,
             int[]              path) {
            
            this.board          = board;
            this.parent         = parent;
            this.playerType     = playerType;
            this.depth          = depth;
            this.path           = path;
        }
    }
    
    private record Entry(Node      node, 
                         Status    status, 
                         long      merit) {}
    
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
        
        if (board.isTie() ||
            board.isWinningFor(MAXIMIZING_PLAYER) ||
            board.isWinningFor(MINIMIZING_PLAYER)) {
            
            ++numberOfLeaves;
            return wrapResults(null);
        }
        
        return wrapResults(sssStar(board,
                           depth,
                           playerType,
                           heuristicFunction));
    }

    @Override
    public String getAlgorithmName() {
        return "SSS*";
    }
    
    private ConnectFourBoard sssStar(ConnectFourBoard   board,
                                     int                depth,
                                     PlayerType         rootPlayerType,
                                     HeuristicFunction  heuristicFunction) {
        
        PriorityQueue<Entry> open = 
            new PriorityQueue<>(SSSStarBot::compareEntries);
        
        Node root = new Node(new ConnectFourBoard(board),
                             null,
                             rootPlayerType,
                             depth,
                             new int[0]);
        
        open.add(new Entry(root, Status.LIVE, INF));
        
        while (!open.isEmpty()) {
            Entry entry = open.remove();
            Node node   = entry.node();
            long merit  = entry.merit();
            
            if (entry.status() == Status.SOLVED) {
                if (node == root) {
                    return root.bestChild == null
                            ? null
                            : root.bestChild.board;
                }
                
                processSolved(entry,
                              open,
                              rootPlayerType);
                
            } else if (node.depth == 0 || 
                       node.board.isWinningFor(MAXIMIZING_PLAYER) ||
                       node.board.isWinningFor(MINIMIZING_PLAYER) ||
                       node.board.isTie()) {
                
                ++numberOfLeaves;
                
                int score = node.board.isWinningFor(MAXIMIZING_PLAYER) ||
                            node.board.isWinningFor(MINIMIZING_PLAYER) 
                        ? heuristicFunction.evaluate(node.board, 
                                                     node.depth)
                        : node.board.isTie()
                            ? 0
                            : heuristicFunction.evaluate(node.board, 
                                                         node.depth);
                        
                        heuristicFunction.evaluate(node.board, 
                                                        node.depth);
                
                if (rootPlayerType != MAXIMIZING_PLAYER) {
                    score = -score;
                }
                
                open.add(new Entry(node,
                                   Status.SOLVED,
                                   Math.min(merit, score)));
            } else {
                ++numberOfExpansions;
                
                generateChildren(node);
                
                if (node.playerType == rootPlayerType) {
                    for (Node child : node.children) {
                        open.add(new Entry(child,
                                           Status.LIVE,
                                           merit));
                    }
                } else {
                    open.add(new Entry(node.children.getFirst(),
                                       Status.LIVE,
                                       merit));
                }
            }
        }
        
        throw new IllegalStateException("Should not get here.");
    }
    
    private static void processSolved(Entry                 entry,
                                      PriorityQueue<Entry>  open,
                                      PlayerType            rootPlayerType) {
        
        Node node       = entry.node();
        Node parent     = node.parent;
        long merit      = entry.merit();
        
        if (parent.playerType == rootPlayerType) {
            parent.bestChild = node;
            
            open.removeIf(
                    candidate -> isDescendant(candidate.node(), parent));
        
            open.add(new Entry(parent, Status.SOLVED, merit));
        } else {
            int index       = node.path[node.path.length - 1];
            int nextIndex   = index + 1;
            
            if (nextIndex < parent.children.size()) {
                Node sibling = parent.children.get(nextIndex);
                
                open.add(new Entry(sibling, Status.LIVE, merit));
            } else {
                open.add(new Entry(parent, Status.SOLVED, merit));
            }
        }
    }
    
    private static void generateChildren(Node node) {
        node.children = new ArrayList<>(COLUMNS);
        
        for (int column : MOVE_ORDER) {
            
            ConnectFourBoard childBoard = 
                new ConnectFourBoard(node.board);
            
            if (!childBoard.makePly(column, node.playerType)) {
                continue;
            }
            
            int[] childPath = Arrays.copyOf(node.path,
                                            node.path.length + 1);
            
            childPath[node.path.length] = node.children.size();
            
            node.children.add(new Node(childBoard,
                                       node,
                                       node.playerType.flip(),
                                       node.depth - 1,
                                       childPath));
        }
    }
        
    private static int compareEntries(Entry a, Entry b) {

        int cmp = Long.compare(b.merit(), a.merit());

        if (cmp != 0) {
            return cmp;
        }
        
        return Arrays.compare(a.node().path, 
                              b.node().path);
    }
    
    private static boolean isDescendant(Node node,
                                        Node ancestor) {
        
        for (Node current = node.parent;
                  current != null;
                  current = current.parent) {
            
            if (current == ancestor) {
                return true;
            }
        }
        
        return false;
    }
}
