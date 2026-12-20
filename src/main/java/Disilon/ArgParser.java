package Disilon;

import java.util.*;

public class ArgParser {
    private final Map<String, String> options = new HashMap<>();
    private final List<String> positional = new ArrayList<>();
    private final Set<String> flags = new HashSet<>();

    public void parse(String[] args) {
        boolean endOfOptions = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (endOfOptions) {
                positional.add(arg);
                continue;
            }
            if (arg.equals("--")) {
                endOfOptions = true;
                continue;
            }
            if (arg.startsWith("--")) {
                parseLong(arg, args, i);
                if (takesValue(arg)) i++;
            } else if (arg.startsWith("-") && arg.length() > 1) {
                parseShort(arg, args, i);
                if (takesShortValue(arg)) i++;
            } else {
                positional.add(arg);
            }
        }
    }

    private void parseLong(String arg, String[] args, int i) {
        String body = arg.substring(2);
        int eq = body.indexOf('=');
        if (eq >= 0) {
            options.put(body.substring(0, eq), body.substring(eq + 1));
        } else if (isFlag(body)) {
            flags.add(body);
        } else if (i + 1 < args.length) {
            options.put(body, args[i + 1]);
        } else {
            throw new IllegalArgumentException("Missing value for --" + body);
        }
    }

    private void parseShort(String arg, String[] args, int i) {
        // Support for -p8080 и -p 8080
        String body = arg.substring(1);
        if (body.length() == 1) {
            if (i + 1 < args.length) options.put(body, args[i + 1]);
            else throw new IllegalArgumentException("Missing value for -" + body);
        } else {
            options.put(body.substring(0, 1), body.substring(1));
        }
    }

    private boolean isFlag(String name) {
        return Set.of("short", "help", "every_zone").contains(name);
    }
    private boolean takesValue(String arg) {
        String body = arg.substring(2);
        return !body.contains("=") && !isFlag(body);
    }
    private boolean takesShortValue(String arg) {
        return arg.length() == 2;
    }

    public String get(String name) { return options.get(name); }
    public boolean hasFlag(String name) { return flags.contains(name); }
    public List<String> getPositional() { return positional; }
}