package cz.zapoctak;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Class for parsing the command line. Very simplified parser that is able to parse one compress algorithm option and verbose or help tag
 */
public class Parser {
    private final Map<Character, Option> definedOptions;
    private final Map<Character, CompressionStrategy> strategies;
    private File inputFile;
    private File outputFile;

    public CompressionStrategy getStrategy() {
        return strategy;
    }

    private CompressionStrategy strategy;

    public File getInputFile() {
        return inputFile;
    }

    public File getOutputFile() {
        return outputFile;
    }

    public boolean isVerbose() {
        return verbose;
    }

    private boolean verbose;

    public Parser() {
        strategies = new HashMap<>();
        definedOptions = new HashMap<>();
    }

    /**
     * Method for adding compression/decompression option
     *
     * @param alias       character that has to be present on the command line to invoke the option
     * @param description description of the option
     */
    public void addStrategyOption(CompressionStrategy strategy, char alias, String description, String usage) {
        definedOptions.put(alias, new CommandOption(alias, description, usage));
        strategies.put(alias, strategy);
    }

    /**
     * Method for adding non parametric option, in this case verbose or help
     *
     * @param alias       character that has to be present on the command line to invoke the option
     * @param description description of the option
     */
    public void addTag(char alias, String description, String usage) {
        definedOptions.put(alias, new Tag(alias, description, usage));
    }

    /**
     * Method that parser the command line
     *
     * @param args command line arguments
     */
    public void parse(String[] args) throws ParsingException {
        if (args.length == 0) {
            throw new ParsingException("No arguments present");
        }
        boolean commandOptionAlreadyPresent = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("-")) {
                if (definedOptions.containsKey(arg.charAt(1))) {
                    Option option = getOption(arg.charAt(1));
                    if (option instanceof CommandOption) {
                        if (commandOptionAlreadyPresent) {
                            throw new ParsingException("Multiple compression options present");
                        }
                        ArrayList<String> params = new ArrayList<>();
                        while (i < args.length - 1 && (!args[i + 1].startsWith("-"))) {
                            i++;
                            params.add(args[i]);
                        }
                        if (definedOptions.containsKey(option.getAlias())) {
                            strategy=parseStrategy(option.getAlias());
                            commandOptionAlreadyPresent = true;
                            switch (params.size()) {
                                case 1 -> {
                                    inputFile = parseFile(params.get(0));
                                    outputFile = new File(inputFile.getAbsolutePath() + ".out");
                                }
                                case 2 -> {
                                    inputFile = parseFile(params.get(0));
                                    outputFile = new File(params.get(1));
                                }
                                default -> throw new ParsingException("Invalid number of arguments for Option");
                            }
                        }
                    }
                    //define nonparametric options
                    else {
                        if (option.getAlias() == 'v')
                            verbose = true;

                    }
                    if (option.getAlias() == 'h') {
                        printHelp();
                        System.exit(0);
                    }
                    //end of defining nonparametric options
                } else {
                    throw new ParsingException("Invalid option");
                }
            } else {
                throw new ParsingException("Option has to start with -");
            }
        }

    }

    /**
     * Method returning option by instance by the provided alias
     *
     * @param alias option alias
     * @return option by the alias
     */
    private Option getOption(char alias) {
        return definedOptions.getOrDefault(alias, null);
    }


    private CompressionStrategy parseStrategy(char alias) throws ParsingException {
        return Optional.ofNullable(strategies.get(alias)).orElseThrow(() -> new ParsingException("Unsupported option!"));
    }

    private File parseFile(String arg) throws ParsingException {
        var file = new File(arg);
        if (!file.exists()) {
            throw new ParsingException("Provided file does not exist");
        }
        if (file.length() == 0) {
            throw new ParsingException("Provided file is empty");
        }
        return file;
    }


    /**
     * Method for automatic help print
     */
    public void printHelp() {
        System.out.println("Compressor");
        System.out.println("[option] [mandatory arguments] <optional arguments>");
        System.out.println();
        System.out.println("Compression algorithms options:");
        for (Map.Entry<Character, Option> entry : definedOptions.entrySet()) {
            if (entry.getValue() instanceof CommandOption)
                System.out.println("-" + entry.getKey() + " " + entry.getValue().getUsage() + "\n" + "    " + entry.getValue().getDescription());
        }
        System.out.println();
        System.out.println("Tags:");
        for (Map.Entry<Character, Option> entry : definedOptions.entrySet()) {
            if (entry.getValue() instanceof Tag)
                System.out.println("-" + entry.getKey() + " " + entry.getValue().getUsage() + "\n" + "    " + entry.getValue().getDescription());
        }
    }

}
