package dev.cerez.titan.command;

import dev.cerez.titan.command.exception.*;
import dev.cerez.titan.log.Log;
import dev.cerez.titan.utils.Switch;
import dev.cerez.titan.utils.Utils;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

public class CommandHander implements Switch {

    private final HashMap<String, BaseCommand> commands = new LinkedHashMap<>();
    private final HashMap<String, String> aliases = new HashMap<>();
    private final InputUser input = new InputUser();
    private final ScheduledExecutorService executor;
    private boolean isPostSetup = false;

    public CommandHander() {
        this.executor = Executors.newScheduledThreadPool(4, Utils.getThreadFactory(this));
    }

    public void dispatch(ContextExecution context, BaseCommand command, @NotNull List<String> args) {

        try {
            command.execute(Arguments.buildArgs(command, args));
        }catch (CommandException e){
            StringBuilder msg = new StringBuilder("command=%s exception=%s".formatted(
                    command.getClass().getSimpleName(),
                    e.getClass().getSimpleName()
            ));

            if (e instanceof CommandUserException eu) {
                msg.append(" reason=%s".formatted(eu.getReason()));
            }

            String commandRaw = args.isEmpty() ? context.cmdRawExecute() : "%s %s".formatted(context.cmdRawExecute(), String.join(" ", args));

            if (e instanceof CommandArgumentException ea) {
                int indexProblem = ea.getArgumentIndex();
                if (indexProblem >= 0 && indexProblem < args.size()) {
                    int start = context.cmdRawExecute().length();
                    for (int i = 0; i < indexProblem; i++) start += args.get(i).length() + 1;

                    start++;
                    int end = start + args.get(indexProblem).length();
                    String error = " ".repeat(start).concat("~".repeat(end - start));
                    msg.append("\n > ").append(commandRaw).append("\n > ").append(error);
                }
            }

            if (e instanceof CommandArgumentTooSmallException ea) {
                String s = " ?".repeat(ea.getRequiredLeng() - ea.getCurrentLeng());
                msg.append("\n > ").append(commandRaw.concat(s)).append("\n > ").append(" ".repeat(commandRaw.length() + 1).concat("~".repeat(s.length() - 1)));
            }

            Log.error(msg.toString());
        }catch (Exception e){
            Log.exception(e);
        }
    }

    @Getter
    public boolean running = false;

    @Override
    public void start() {
        if (running) return;
        running = true;
        executor.execute(() -> {
            HashMap<Integer, String> indexCommands = new HashMap<>();
            StringBuilder sb = new StringBuilder();
            int i = 0;
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(100));
            for (Map.Entry<String, String> entry : aliases.entrySet()) {
                int index = i++;
                sb.append("\t[%d/%s]: %s%n".formatted(index, entry.getKey(), entry.getValue()));
                indexCommands.put(index, entry.getValue());
            }
            System.out.println(sb);
            String raw = input.in("Select: ");
            dispatchFromRaw(raw);
            isPostSetup = true;
            while (running) {
                try {
                    dispatchFromRaw(input.in(""));
                } catch (Exception e) {
                    Log.exception(e);
                }
            }
        });
    }

    @Override
    public void stop() {
        running = false;
    }

    public void dispatchFromRaw(@NotNull String raw) {
        String[] args = raw.split(";");
        for (String cmd : args) {
            List<String> arguments = parsingArguments(cmd);
            BaseCommand baseCommand = getCommand(arguments.getFirst());
            if (baseCommand == null) {
                throw new CommandNotFoundException();
            }
            if (baseCommand instanceof ProfilerSetup){
                if (isPostSetup) {
                    throw new CommandSetupDispatchPostSetupException();
                }
            }
            dispatch(new ContextExecution(arguments.getFirst()), baseCommand, arguments.subList(1, arguments.size()));
        }
    }

    private static @NotNull List<String> parsingArguments(@NotNull String cmd) {
        List<String> argumentRaw = new LinkedList<>();
        for (String arg : List.of(cmd.split(" "))) {
            if (arg.startsWith("\"")) argumentRaw.add("\"");
            String[] split = arg.split("\"");
            for (int i = 0; i < split.length; i++) {
                argumentRaw.add(split[0]);
                if (i > 0 && i < split.length-1) argumentRaw.add("\"");
            }
            if (arg.endsWith("\"")) argumentRaw.add("\"");
        }

        argumentRaw.removeIf(String::isBlank);

        List<String> arguments = new LinkedList<>();
        AtomicBoolean isInQuotationMarks = new AtomicBoolean(false);
        LinkedList<String> argumentInQuotaMarks = new LinkedList<>();
        for (String arg : argumentRaw) {
            if (arg.contains("\"")) {
                isInQuotationMarks.set(!isInQuotationMarks.get());
            }
            argumentInQuotaMarks.add(arg);
            if (!isInQuotationMarks.get()) {
                arguments.add(String.join(" ", argumentInQuotaMarks));
                argumentInQuotaMarks.clear();
            }
        }

        if (arguments.isEmpty()) {
            throw new CommandNameUndefineException();
        }
        return arguments;
    }

    public void registerCommand(BaseCommand @NotNull ... command) {
        for (BaseCommand c : command) {
            if (commands.containsKey(c.getName())) {
                throw new IllegalArgumentException("Command with name %s already exists".formatted(c.getName()));
            }
            if (aliases.containsKey(c.getAlias())) {
                throw new IllegalArgumentException("Command with aliases %s already exists".formatted(c.getName()));
            }
            commands.put(c.getName(), c);
            aliases.put(c.getAlias(), c.getName());
        }
    }

    public BaseCommand getCommand(@NotNull String name) {
        return commands.getOrDefault(name, commands.get(aliases.get(name)));
    }

    public record ContextExecution(String cmdRawExecute){}
}
