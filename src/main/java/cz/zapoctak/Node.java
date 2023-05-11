package cz.zapoctak;

/**
 * Representation of a Node used in Huffman tree
 * Contract for inheritance of Leave and Inner nodes
 */
abstract class Node {
    public Node(long balance, Node left, Node right) {
        this.balance = balance;
        this.left = left;
        this.right = right;
    }

    public Node(long balance) {
        this.balance = balance;
        this.left = null;
        this.right = null;
    }

    private final long balance;
    private final Node left;
    private final Node right;

    /**
     * Gets node's balance
     *
     * @return node's balance
     */
    public long getBalance() {
        return balance;
    }

    /**
     * Gets left son of the node
     *
     * @return left son of the node
     */
    public Node getLeft() {
        return left;
    }

    /**
     * Gets right son of the node
     *
     * @return right son of the node
     */
    public Node getRight() {
        return right;
    }
}

/**
 * Represents inner nodes -> those that do not hold any Unicode symbol
 */
class InnerNode extends Node {
    public InnerNode(long balance, Node left, Node right) {
        super(balance, left, right);
    }

    public InnerNode(long balance) {
        super(balance);
    }
}

class LeaveNode extends Node {
    private final UnicodeSymbol symbol;

    public LeaveNode(UnicodeSymbol symbol, long balance, Node left, Node right) {
        super(balance, left, right);
        this.symbol = symbol;
    }

    public LeaveNode(UnicodeSymbol symbol, long balance) {
        super(balance);
        this.symbol = symbol;
    }

    /**
     * Gets Unicode symbol stored in the node
     *
     * @return Unicode symbol stored in the node
     */
    public UnicodeSymbol getSymbol() {
        return symbol;
    }
}
