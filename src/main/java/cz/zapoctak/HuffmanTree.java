package cz.zapoctak;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Huffman tree representation
 */
public class HuffmanTree {
    private final ArrayList<Boolean>[] symbolsCoding = new ArrayList[256];
    private final ArrayList<Node> nodes = new ArrayList<>();
    private final Node root;

    /**
     * Construct and initialize the tree by with the root node build by the Huffman tree rules
     *
     * @param symbolsFrequencies number of occurrences for each symbol in input file
     */
    public HuffmanTree(long[] symbolsFrequencies) {
        this.root = buildTree(symbolsFrequencies);
    }

    /**
     * Construct the tree with provided root Node
     *
     * @param root root node of Huffman tree
     */
    public HuffmanTree(Node root) {
        this.root = root;
    }

    /**
     * Builds the tree by the rules of Huffman tree construction
     *
     * @param symbolsFrequencies Number of occurrences of every symbol
     * @return Root node of the tree
     */
    private Node buildTree(long[] symbolsFrequencies) {
        createLeaves(symbolsFrequencies);
        while (nodes.size() > 2) {
            Node left = findMinimum();
            nodes.remove(left);
            Node right = findMinimum();
            nodes.remove(right);
            nodes.add(new InnerNode(left.getBalance() + right.getBalance(), left, right));
        }
        Node left = findMinimum();
        nodes.remove(left);
        Node right = findMinimum();
        return right != null ? new InnerNode(left.getBalance() + right.getBalance(), left, right)
                : new InnerNode(left.getBalance(), left, null);     //in case of only one symbol in the input file


    }

    /**
     * Computes prefix representation of the tree
     *
     * @return Prefix representation in String
     */
    public String getPrefixRepresentation() {

        return prefix(root, new StringBuilder());
    }

    /**
     * Calls recursive fillSymbols coding method to compute coding for each symbol based on its position in the tree
     *
     * @return List of codings, where index is UnicodeSymbol's id
     */
    public ArrayList<Boolean>[] getSymbolsCoding() {

        fillSymbolsCoding(root, new ArrayList<>());
        return symbolsCoding;

    }

    /**
     * Gets number of symbols in the input file which is the balance of the root of Huffman tree
     *
     * @return Number of symbols in the input file
     */
    public long getNumberOfSymbols() {
        return root.getBalance();
    }

    /**
     * Gets Huffman tree root node
     *
     * @return Root node of the tree
     */
    public Node getRoot() {
        return root;
    }

    /**
     * Recursive method that finds prefix representation of the Huffman tree
     * LeaveNode format is *[symbol]:[balance]
     * InnerNode format is [balance]
     *
     * @param r  Node that determines the depth of recursion
     * @param sb For writing down the representation
     * @return String representation of the Huffman tree
     */
    private String prefix(Node r, StringBuilder sb) {
        if (r instanceof InnerNode) {
            sb.append(r.getBalance()).append(" ");
        } else if (r instanceof LeaveNode)
            sb.append("*").append(((LeaveNode) r).getSymbol().getId()).append(":").append(r.getBalance()).append(" ");

        if (r.getLeft() != null)
            prefix(r.getLeft(), sb);
        if (r.getRight() != null)
            prefix(r.getRight(), sb);
        return sb.toString();
    }

    /**
     * Calls prefix forOutput recursive  method with root node
     *
     * @param writer File writer
     * @throws IOException Thrown when writing is impossible
     */
    public void writePrefixToFile(FileWriter writer) throws IOException {
        prefixForOutput(root, writer);
    }

    /**
     * Writes prefix representation in the required format to provided file
     *
     * @param r      Node to write and recursively go through its sons
     * @param writer stream of a file where the output should be written
     * @throws IOException Thrown when writing is impossible
     */
    private void prefixForOutput(Node r, FileWriter writer) throws IOException {
        writer.writeLong(codeNode(r));
        if (r.getLeft() != null)
            prefixForOutput(r.getLeft(), writer);
        if (r.getRight() != null)
            prefixForOutput(r.getRight(), writer);

    }

    /**
     * Creates all leaves of the Huffman tree
     *
     * @param symbolsFrequencies Number of symbols occurrences in the input file
     */
    private void createLeaves(long[] symbolsFrequencies) {
        for (int i = 0; i < 256; i++) {
            long balance = symbolsFrequencies[i];
            if (balance == 0)
                continue;
            nodes.add(new LeaveNode(new UnicodeSymbol((byte) i), balance));
        }
    }

    /**
     * Finds current minimum Node by balance and symbol unicode value
     *
     * @return Minimum node
     */
    private Node findMinimum() {
        Node minimum = null;
        for (Node candidate : nodes) {
            if (minimum == null) {
                minimum = candidate;
                continue;
            }
            if (candidate.getBalance() < minimum.getBalance()) {
                minimum = candidate;
                continue;
            }
            if (candidate.getBalance() == minimum.getBalance()) {
                if (candidate instanceof InnerNode && minimum instanceof InnerNode)
                    continue;
                if (candidate instanceof LeaveNode && minimum instanceof InnerNode) {
                    minimum = candidate;
                    continue;
                }
                if (candidate instanceof InnerNode && minimum instanceof LeaveNode) {
                    continue;
                }
                if (candidate instanceof LeaveNode && minimum instanceof LeaveNode) {

                    if (((LeaveNode) candidate).getSymbol().isLower(((LeaveNode) minimum).getSymbol()))
                        minimum = candidate;
                }
            }
        }
        return minimum;
    }

    /**
     * Converts each Node to 8 byte number representation
     *
     * @param r Node to convert
     * @return Long representation of the Node
     */
    private long codeNode(Node r) {
        long code = 0;
        long balance = r.getBalance();
        if (r instanceof LeaveNode) {
            long symbol = ((LeaveNode) r).getSymbol().getValue();
            code |= symbol << 56;
            code |= balance << 1;
            code |= 1;
            return code;
        }
        code |= (balance << 1);
        return code;
    }

    /**
     * Counts coding for each symbol based on Huffman tree rules
     *
     * @param n      Node to find coding for
     * @param coding coding for Node n recursively made
     */
    private void fillSymbolsCoding(Node n, ArrayList<Boolean> coding) {
        if (n.getLeft() != null) {
            coding.add(false);
            fillSymbolsCoding(n.getLeft(), coding);
        }
        if (n.getRight() != null) {
            coding.add(true);
            fillSymbolsCoding(n.getRight(), coding);
        }
        if (n instanceof LeaveNode) {
            UnicodeSymbol symbol = ((LeaveNode) n).getSymbol();
            ArrayList<Boolean> codingDone = new ArrayList<>(coding);
            symbolsCoding[symbol.getId()] = codingDone;
        }
        if (coding.size() > 0)
            coding.remove(coding.size() - 1);
    }
}

