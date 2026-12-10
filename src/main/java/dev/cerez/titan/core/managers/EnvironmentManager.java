package dev.cerez.titan.core.managers;

import dev.cerez.titan.command.CommandHander;
import dev.cerez.titan.command.commands.EchoDiscord;
import dev.cerez.titan.command.commands.ExitCommand;
import dev.cerez.titan.command.commands.StartCommand;
import dev.cerez.titan.command.commands.StopCommand;
import dev.cerez.titan.command.profilers.FundingOnTimeCommand;
import dev.cerez.titan.command.profilers.GridCommand;
import dev.cerez.titan.command.profilers.TriangularCommand;
import dev.cerez.titan.connector.BaseExchangeConnector;
import dev.cerez.titan.connector.connectors.BinanceConnector;
import dev.cerez.titan.connector.model.FundingRate;
import dev.cerez.titan.connector.model.Symbol;
import dev.cerez.titan.core.ConfigNope;
import dev.cerez.titan.core.Manager;
import dev.cerez.titan.core.PersistentNope;
import dev.cerez.titan.core.StrategyManager;
import dev.cerez.titan.core.event.EventManager;
import dev.cerez.titan.core.event.EventPriority;
import dev.cerez.titan.core.event.events.manager.ChangeStatusEvent;
import dev.cerez.titan.core.exception.AlreadySubscribedException;
import dev.cerez.titan.core.exception.AlreadyUnsubscribedException;
import dev.cerez.titan.discord.DiscordConnector;
import dev.cerez.titan.infrastructure.model.in.Command;
import dev.cerez.titan.infrastructure.model.in.Conversion;
import dev.cerez.titan.infrastructure.model.in.Subscribe;
import dev.cerez.titan.infrastructure.model.in.Transfer;
import dev.cerez.titan.infrastructure.model.out.*;
import dev.cerez.titan.log.Log;
import dev.cerez.titan.storage.StorageManager;
import dev.cerez.titan.storage.storages.StorageManagerJsonLocal;
import dev.cerez.titan.utils.*;
import dev.cerez.titan.utils.telemtry.TelemetryCollector;
import lombok.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

@Data
@EqualsAndHashCode(callSuper = true)
public final class EnvironmentManager extends StrategyManager<ConfigNope, PersistentNope> implements Ownership, NoAutoRegister {

    @NotNull
    private final UUID idOwner;
    @Getter(AccessLevel.NONE)
    private final Map<UUID, Manager<?, ?>> managerMap = new HashMap<>();
    @Getter(AccessLevel.NONE)
    private final Map<String, Manager<?, ?>> managerByName = new HashMap<>();

    private final EnvironmentPort port = new EnvironmentPort();
    private final StorageManager storageManager;
    private final DiscordConnector discordConnector;
    private final CommandHander commandHandler;
    private final TelemetryCollector telemetry;
    private final long uptime = System.currentTimeMillis();
    private WebSocketServer webSocketServer = WebSocketServer.empty();
    private final Set<Subscribable> subscriptions = ConcurrentHashMap.newKeySet();
    private final EventManager eventManager = new EventManager();
    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(8, Utils.getThreadFactory(this));

    private EnvironmentManager(@NotNull StorageManager storageManager, @NotNull BinanceConnector binanceConnector, @NotNull UUID idOwner) {
        super(storageManager.getStorageProfiler(ConfigNope.class, PersistentNope.class), binanceConnector);
        this.storageManager = storageManager;
        this.idOwner = idOwner;
        this.commandHandler = new CommandHander();
        TelemetryCollector.TelemetryConfig config = TelemetryCollector.TelemetryConfig.builder()
                .maxDelaysDeltaComputeNanoTime(100)
                .stepsAddDelayComputeNanoTime(5)
                .build();
        this.telemetry = new TelemetryCollector(config);
        connector.setTelemetry(telemetry);
        commandHandler.registerCommand(
                new ExitCommand(this),
                new StartCommand(this),
                new StopCommand(this),
                new TriangularCommand(this),
                new GridCommand(this),
                new FundingOnTimeCommand(this),
                new EchoDiscord(this)
        );
//        connector.fGetFundingRate().values().stream().filter(f -> f.config().interval() == 4).forEach(f -> System.out.println(f.symbol()));
//        try {
//            new TitanApplication.FundingTelemetryCollector(Path.of("./telemetry.json")).initialize(binanceConnector);
//        } catch (Exception e) {
//            Log.exception(e);
//        }
        Log.info("Environment initialed name=%s id=%s", name, this.getIdOwner());
        discordConnector = new DiscordConnector(storageManager.saveIfNotExits(DiscordConnector.DiscordConfig.builder().build()));
    }

    @Contract(pure = true)
    public static @NotNull EnvironmentManager create(@NotNull UUID idUser) {
        StorageManager storageManager = new StorageManagerJsonLocal(idUser);
        BinanceConnector binanceConnector = new BinanceConnector(
                storageManager.loadOrSaveDefault(
                        BaseExchangeConnector.ConnectorConfig.builder()
                                .maxStreamsPerSubscribe(100)
                                .build()
                )
        );
        return CompletableFuture.supplyAsync(() -> {
            var environment = new EnvironmentManager(
                    storageManager,
                    binanceConnector,
                    idUser
            );
            environment.start();
            return environment;
        }, Executors.newSingleThreadExecutor(Utils.getThreadFactory(new Object(), idUser))).join();
    }

    @Override
    protected void internalStart() {
        connector.start();
        try {
            discordConnector.start();
        }catch (Exception e){
            Log.exception(e);
        }
        commandHandler.start();
    }

    @Override
    protected void internalStop() {
        connector.stop();
        commandHandler.stop();
        managerMap.values().forEach(Manager::stop);
        managerByName.clear();
        managerMap.clear();
        discordConnector.stop();
        getPort().unsubscribeAll();
    }

    public synchronized void registerManager(@NotNull Manager<?, ?> @NotNull... manager) {
        for (Manager<?, ?> m : manager) {
            if (this.equals(m.getEnvironmentManager())) return;
            managerMap.put(m.getId(), m);
            managerByName.put(m.getName(), m);
            Log.info("Manager Registrado: name=%s type=%s".formatted(m.getName(), m.getClass().getSimpleName()));
            webSocketServer.sendMessage(this.getPort().getStrategy());
        }
    }

    public synchronized void unregisterManager(@NotNull UUID @NotNull... id) {
        for (UUID i : id) managerByName.remove(managerMap.remove(i).getName());
        managerByName.values().removeIf(manager -> !managerMap.containsKey(manager.getId()));
    }

    @Contract(pure = true)
    public synchronized Manager<?, ?> getManager(@NotNull UUID id) {
        return managerMap.get(id);
    }

    @Contract(pure = true)
    public synchronized Manager<?, ?> getManager(@NotNull String name) {
        return managerByName.computeIfAbsent(name, s -> managerByName.values().stream().filter(manager -> manager.getName().equals(s)).findAny().orElse(null));
    }

    public class EnvironmentPort {

        public void executeCommand(Command command){
            EnvironmentManager.this.commandHandler.dispatchFromRaw(command.command());
        }

        public void addManager(@NotNull Manager<?, ?> @NotNull... manager) {
            for (Manager<?, ?> m : manager) EnvironmentManager.this.managerMap.put(m.getId(), m);
        }

        public @NotNull List<Strategy> getStrategy() {
            return managerMap.values().stream().filter(m -> m instanceof StrategyManager<?,?>).map(m -> (StrategyManager<?,?>) m).map(m -> new Strategy(m.getId(), m.getName(), m.getClass().getSimpleName(), m.getStatus())).toList();
        }

        public Time getTime(){
            return new Time(System.currentTimeMillis(), connector.getTimeSever());
        }

        public List<Position> getPositions() {
            Map<String, Symbol> symbolMap = connector.fGetAllSymbols();
            Map<String, FundingRate> nextFundingMap = connector.fGetFundingRate();
            return connector.fGetPositions().stream().map((futurePosition -> {
                Symbol symbol = symbolMap.get(futurePosition.symbol());
                BigDecimal nextFunding = nextFundingMap.get(futurePosition.symbol()).nextFundingRate();
                return new Position(
                        symbol.getBaseAsset(),
                        symbol.getQuoteAsset(),
                        futurePosition.quantity(),
                        futurePosition.entryPriceAvg(),
                        futurePosition.pnlUnrealize(),
                        nextFunding
                );
            })).toList();
        }

        private static final Set<BinanceConnector.IncomeType> TYPES_COMPUTE = Set.of(
                BinanceConnector.IncomeType.REALIZED_PNL,
                BinanceConnector.IncomeType.FUNDING_FEE,
                BinanceConnector.IncomeType.SPECIAL_FUNDING_FEE,
                BinanceConnector.IncomeType.COMMISSION,
                BinanceConnector.IncomeType.OPTIONS_PREMIUM_FEE,
                BinanceConnector.IncomeType.INSURANCE_CLEAR,
                BinanceConnector.IncomeType.POSITION_LIMIT_INCREASE_FEE,
                BinanceConnector.IncomeType.DELIVERED_SETTELMENT,
                BinanceConnector.IncomeType.OPTIONS_SETTLE_PROFIT
        );

        public Balance getBalance() {
            Map<String, BigDecimal> BalanceSpot = connector.sGetBalance();
            Map<String, BigDecimal> BalanceFuture = connector.fGetBalanceAvailable();
            Map<String, BigDecimal> balanceFutureTotal = connector.fGetBalanceValued();
            long currentTime = System.currentTimeMillis();
            double total = balanceFutureTotal.values().stream().mapToDouble(BigDecimal::doubleValue).sum();
            List<BinanceConnector.Transaction> transactions = connector.fGetTransaction(currentTime - TimeUnit.DAYS.toMillis(7), currentTime);
            double roiAbsolute7D = transactions.stream().filter(transaction -> TYPES_COMPUTE.contains(transaction.incomeType())).mapToDouble(transaction -> transaction.amount().doubleValue()).sum();
            long ago1D = currentTime - TimeUnit.DAYS.toMillis(1);
            double roiAbsolute1D = transactions.stream().filter(transaction -> transaction.date() > ago1D).filter(transaction -> TYPES_COMPUTE.contains(transaction.incomeType())).mapToDouble(transaction -> transaction.amount().doubleValue()).sum();

            double roiPercent7D = roiAbsolute7D / total;
            double roiPercent1D = roiAbsolute1D / total;

            return new Balance(
                    Utils.removeIf(BalanceSpot, (k, v) -> v.signum() == 0),
                    Utils.removeIf(BalanceFuture, (k, v) -> v.signum() == 0),
                    Utils.removeIf(balanceFutureTotal, (k, v) -> v.signum() == 0),
                    new Balance.Roi(
                            roiPercent7D,
                            roiPercent1D,
                            roiAbsolute7D,
                            roiAbsolute1D
                    )
            );
        }

        public List<LogRecord> getLogs(){
            return Log.HISTORY_APPENDER.getHistory().stream().map(i -> new LogRecord(Utils.cleanAnsi(i.getMessage()), i.getThreadName(), i.getLevel().toString(), i.getTimeStamp())).toList();
        }

        public Telemetry getTelemetry() {
            TelemetryCollector.TelemetrySnapshot snapshot = telemetry.getSnapshot();
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            BaseExchangeConnector.RateLimit rateLimit = connector.fGetRateLimit();
            return new Telemetry(
                    new Telemetry.Connector(
                            snapshot.getRequestLastHour(),
                            rateLimit.getUse(),
                            rateLimit.getMax(),
                            connector.wsPing()
                    ),
                    new Telemetry.System(
                            totalMemory,
                            usedMemory,
                            System.currentTimeMillis() - uptime
                    )
            );
        }

        public void transfer(@NotNull Transfer transfer) {
            connector.wTransfer(null, transfer.direction(), transfer.asset(), transfer.amount());
            executor.schedule(() -> webSocketServer.sendMessage(getPort().getBalance()), 2, TimeUnit.SECONDS);
        }

        public void conversion(@NotNull Conversion conversion) {
            connector.cConvert(conversion.fromAsset(), conversion.toAsset(), conversion.amount(), conversion.fromAmount());
        }

        public void subscribe(@NotNull Subscribe subscribes) {
            Subscribes sub = subscribes.subscribe();
            if (subscribesLive.contains(sub)) {
                throw new AlreadySubscribedException();
            }
            subscribesLive.add(sub);
            sub.getSubscribable(EnvironmentManager.this).subscribe();
        }

        public void unsubscribe(@NotNull Subscribe subscribes) {
            Subscribes sub = subscribes.subscribe();
            if (subscribesLive.contains(sub)) {
                sub.getSubscribable(EnvironmentManager.this).revoke();
                subscribesLive.remove(sub);
            }else {
                throw new AlreadyUnsubscribedException();
            }
        }

        public void unsubscribeAll() {
            subscribesLive.forEach(sub -> sub.getSubscribable(EnvironmentManager.this).revoke());
            subscribesLive.clear();
        }

        private final Set<Subscribes> subscribesLive = new HashSet<>();

        @RequiredArgsConstructor
        public enum Subscribes {
            BALANCE(manager -> List.of(
                    Revocable.from(manager.executor.scheduleAtFixedRate(() -> manager.webSocketServer.sendMessage(manager.getPort().getBalance()), 1, 1, TimeUnit.MINUTES)),
                    manager.connector.wuCreateEventAccountUpdate((update) -> manager.webSocketServer.sendMessage(manager.getPort().getBalance()))
            )),
            POSITIONS(manager -> List.of(
                    Revocable.from(manager.executor.scheduleAtFixedRate(() -> manager.webSocketServer.sendMessage(manager.getPort().getPositions()), 15, 15, TimeUnit.SECONDS)),
                    manager.connector.wuCreateEventAccountUpdate((update) -> manager.webSocketServer.sendMessage(manager.getPort().getBalance()))
            )),
            TELEMETRY(manager -> List.of(Revocable.from(manager.executor.scheduleAtFixedRate(() -> manager.webSocketServer.sendMessage(manager.getPort().getTelemetry()), 1, 1, TimeUnit.SECONDS)))),
            STRATEGY(manager -> List.of(manager.getEventManager().registerListener(ChangeStatusEvent.class, (event) -> manager.webSocketServer.sendMessage(manager.getPort().getStrategy()), EventPriority.MONITOR))),
            LOGS(manager -> List.of(Log.CONSUMER_APPENDER.addConsumer((log) -> manager.webSocketServer.sendMessage(List.of(new LogRecord(Utils.cleanAnsi(log.getMessage()), log.getThreadName(), log.getLevel().toString(), log.getTimeStamp()))))));

            public final Function<EnvironmentManager, List<Revocable>> onSubscribe;
            public final Map<UUID, Subscribable> subscribes = new HashMap<>();

            @Contract(value = "_ -> new", pure = true)
            public @NotNull Subscribable getSubscribable(@NotNull EnvironmentManager env) {
                return subscribes.computeIfAbsent(env.getIdOwner(), (uuid) -> new Subscribable() {
                    private final List<Revocable> revocables = new ArrayList<>();

                    @Override
                    public void revoke() {
                        revocables.forEach(Revocable::revoke);
                        revocables.clear();
                    }

                    @Override
                    public void subscribe() {
                        revocables.addAll(onSubscribe.apply(env));
                    }
                });
            }
        }
    }
}
