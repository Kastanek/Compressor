package cz.zapoctak;

/**
 * Represents command line option for invoking algorithms
 * Contract for inherited CommandOption and Tag
 */
abstract public class Option {
    private final char alias;
    private final String description;
    private final String usage;

    public Option(char alias, String description, String usage) {
        this.alias = alias;
        this.description = description;
        this.usage = usage;
    }

    /**
     * Gets option description
     *
     * @return Option description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets option alias
     *
     * @return Option alias char
     */
    public char getAlias() {
        return alias;
    }

    /**
     * Gets usage message
     *
     * @return Usage of the option in string
     */
    public String getUsage() {
        return usage;
    }
}

/**
 * Represents the compression/decompression algorithm option on the command line
 */
class CommandOption extends Option {
    public CommandOption(char alias, String description, String usage) {
        super(alias, description, usage);
    }
}

/**
 * Represents non-parametric options such as verbose or help
 */
class Tag extends Option {
    public Tag(char alias, String description, String usage) {
        super(alias, description, usage);
    }
}
