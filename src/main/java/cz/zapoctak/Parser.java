package cz.zapoctak;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Class for parsing the command line. Very simplified parser that is able to parse one compress algorithm option and verbose or help tag
 */
public class Parser {
    private final HashMap<Character, Option> definedOptions;
    private Executor command;
    private boolean verbose;

    public Parser() {
        definedOptions = new HashMap<>();
        verbose = false;
    }

    /**
     * Method for adding compression/decompression option
     *
     * @param alias       character that has to be present on the command line to invoke the option
     * @param description description of the option
     */
    public void addCommandOption(char alias, String description, String usage) {
        definedOptions.put(alias, new CommandOption(alias, description, usage));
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
                        //start of defining commandline options
                        if (option.getAlias() == 'e') {
                            commandOptionAlreadyPresent = true;
                            switch (params.size()) {
                                case 1 -> command = new HuffmanEncoding(new File(params.get(0)));
                                case 2 -> command = new HuffmanEncoding(new File(params.get(0)), new File(params.get(1)));
                                default -> throw new ParsingException("Invalid number of arguments");
                            }
                        }
                        if (option.getAlias() == 'd') {
                            commandOptionAlreadyPresent = true;
                            switch (params.size()) {
                                case 1 -> command = new HuffmanDecoding(new File(params.get(0)));
                                case 2 -> command = new HuffmanDecoding(new File(params.get(0)), new File(params.get(1)));
                                default -> throw new ParsingException("Invalid number of arguments");
                            }
                        }
                        if (option.getAlias() == 'r') {
                            commandOptionAlreadyPresent = true;
                            switch (params.size()) {
                                case 1 -> command = new RunLengthEncoding(new File(params.get(0)));
                                case 2 -> command = new RunLengthEncoding(new File(params.get(0)), new File(params.get(1)));
                                default -> throw new ParsingException("Invalid number of arguments");
                            }
                        }
                        if (option.getAlias() == 'l') {
                            commandOptionAlreadyPresent = true;
                            switch (params.size()) {
                                case 1 -> command = new RunLengthEncoding(new File(params.get(0)));
                                case 2 -> command = new RunLengthDecoding(new File(params.get(0)), new File(params.get(1)));
                                default -> throw new ParsingException("Invalid number of arguments");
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
        if (command == null) {
            throw new ParsingException("Compression algorithm option not found");
        }
        if (verbose)
            command.setVerbose();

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

    /**
     * Returns parsed compression/decompression alg
     *
     * @return Reference on executor command
     */
    public Executor getCommand() {
        return command;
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
