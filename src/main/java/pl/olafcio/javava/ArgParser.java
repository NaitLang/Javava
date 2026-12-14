package pl.olafcio.javava;

import org.jetbrains.annotations.MustBeInvokedByOverriders;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class ArgParser {
    private final HashMap<String, Object> args
            = new HashMap<>();

    @MustBeInvokedByOverriders
    public AtomicReference<String> newValue(String name) {
        var val = new AtomicReference<String>();
        args.put(name, val);
        return val;
    }

    @MustBeInvokedByOverriders
    public AtomicReference<String> newValue(String name, boolean required) {
        if (!required)
            return newValue(name);

        var val = new AtomicReference<String>() {};
        args.put(name, val);
        return val;
    }

    @MustBeInvokedByOverriders
    public AtomicBoolean newSwitch(String name) {
        var val = new AtomicBoolean();
        args.put(name, val);
        return val;
    }

    @MustBeInvokedByOverriders
    public void newCommand(String name, Runnable runnable) {
        args.put(name, runnable);
    }

    @SuppressWarnings({"unchecked", "RedundantStringFormatCall"})
    public void run(String[] argv) {
        AtomicReference<String> argref = null;

        for (var arg : argv) {
            if (argref != null) {
                argref.set(arg);
                argref = null;

                continue;
            }

            var val = args.get(arg);
            if (val instanceof AtomicReference<?>) {
                argref = (AtomicReference<String>) val;

                if (argref.get() != null) {
                    System.out.println("error: repeated argument '%s'".formatted(val));
                    System.exit(1);
                }
            } else if (val instanceof AtomicBoolean bool) {
                if (bool.get()) {
                    System.out.println("error: repeated argument '%s'".formatted(val));
                    System.exit(1);
                }

                bool.set(true);
            } else if (val instanceof Runnable runnable) {
                runnable.run();
                System.exit(0);
            } else {
                System.out.println("error: unknown argument '%s'".formatted(arg));
                System.exit(1);
            }
        }

        for (var arg : args.entrySet()) {
            //TODO Beautify...
            if (arg.getValue() instanceof AtomicReference<?> ref && ref.get() == null && ref.getClass() != AtomicReference.class) {
                System.out.println("error: missing argument '%s'".formatted(arg.getKey()));
                System.exit(1);
            }
        }
    }
}
