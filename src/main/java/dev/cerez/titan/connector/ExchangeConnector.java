package dev.cerez.titan.connector;

import com.fasterxml.jackson.databind.JsonNode;
import dev.cerez.titan.connector.connectors.BinanceConnector;
import dev.cerez.titan.connector.exception.exchange.*;
import dev.cerez.titan.connector.model.*;
import dev.cerez.titan.connector.model.order.OrderFuture;
import dev.cerez.titan.connector.model.order.OrderSpotResult;
import dev.cerez.titan.connector.model.order.SpotOrder;
import dev.cerez.titan.core.BaseConfig;
import dev.cerez.titan.core.strategy.grid.model.SidePosition;
import dev.cerez.titan.utils.Switch;
import dev.cerez.titan.utils.telemtry.TelemetryConnector;
import dev.cerez.titan.utils.telemtry.Telemetryable;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public interface ExchangeConnector extends Switch, AutoCloseable, Telemetryable<TelemetryConnector> {

    @NotNull Map<String, Symbol> sGetAllSymbols();

    @NotNull Map<String, BookTickDouble> sGetAllBooks();

    @NotNull Map<String, Volume> sGetAllVolume();

    @NotNull Map<String, BigDecimal> sGetBalance();

    OrderSpotResult sSendOrderToMkt(@NotNull String symbol,
                                    @NotNull SideOrder sideOrder,
                                    @NotNull BigDecimal amount,
                                    @Nullable String nameOrder,
                                    boolean amountInBaseAsset
    );


    void wsSubscribeBookTickerLegacy(@NotNull Consumer<BookTickDouble> consumer, @NotNull Collection<String> symbols);

    void wsUnsubscribeBookTickerLegacy(@NotNull Consumer<BookTickDouble> listener);

    void wTransfer(@Nullable String symbol, @NotNull Transfer transfer, @NotNull String asset, @NotNull BigDecimal amount);

    BigDecimal sGetPrice(@NotNull String symbol);

    @Nullable SpotOrder sGetOrder(@NotNull String symbol, @NotNull String nameOrder);

    @Contract("_ -> new")
    @NotNull BookTick sGetBookTick(@NotNull String symbol);

    @Contract(" -> new")
    @NotNull BaseExchangeConnector.RateLimit sGetRateLimit();

    double sPing();

    double wsPing();

    @Contract("_, _ -> new")
    @NotNull BaseExchangeConnector.WebSocketSubscribe wsSubscribeBookTicker(@NotNull Consumer<BookTick> consumer, @NotNull String symbol);

    void wsUnsubscribeBookTicker(@NotNull UUID id);

    String fGetHTTPS();

    String fGetWWS();

    @NotNull String fGetWWStream();

    @NotNull Map<String, BigDecimal> fGetBalanceAvailable();

    @NotNull Map<String, BigDecimal> fGetBalanceValued();

    @Contract(pure = true)
    @NotNull BalanceFuture fGetBalance();

    @NotNull
    @Unmodifiable
    Map<String, BigDecimal> fGetUnPNL();

    void fSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amountBase, @Nullable String nameOrder, boolean reduceOnly) throws ReduceOnlyRejectException;

    void fSendOrderToLimit(@NotNull String symbol,
                           @NotNull SideOrder sideOrder, @NotNull BigDecimal amountBase,
                           @Nullable String nameOrder,
                           @NotNull BigDecimal price,
                           boolean reduceOnly
    ) throws PostOnlyRejectException, ReduceOnlyRejectException, MarginNotSufficienException;

    void fCancelOrderAll(@NotNull String symbol);

    void fCancelOrder(@NotNull String symbol, @NotNull String nameOrder) throws UnknownOrderException;

    @Nullable FuturePosition fGetPosition(@NotNull String symbol);

    @NotNull List<FuturePosition> fGetPositions();

    @SuppressWarnings("DuplicatedCode")
    @NotNull
    @Unmodifiable
    Map<String, Symbol> fGetAllSymbols();

    @NotNull List<OrderFuture> fGetAllOrder(@NotNull String symbol);

    double fPing();

    void fSetLeverage(@NotNull String symbol, int leverage);

    @Contract("_ -> new")
    @NotNull BigDecimal fGetPrice(@NotNull String symbol);

    @Contract("_, _ -> new")
    @NotNull Volume fGetVolumen(@NotNull String symbol, @NotNull TimeUnitMarket timeUnit);

    @Contract("_, _, _ -> new")
    @NotNull List<Candle> fGetCandles(@NotNull String symbol, int limit, @NotNull TimeUnitMarket timeUnit);

    @Contract(" -> new")
    @NotNull Map<String, BigDecimal> fGetAllPrices();
    
    @Contract(" -> new")
    @NotNull BaseExchangeConnector.RateLimit fGetRateLimit();

    @Contract("_ -> new")
    @NotNull BookTick fGetBookTick(@NotNull String symbol);

    @Contract("_, _ -> new")
    @NotNull BookTickMultyLayer fGetBookTick(@NotNull String symbol, int layer);

    @NotNull Map<String, FundingRate> fGetFundingRate();

    @NotNull List<Transaction> fGetTransaction(long start, long end);

    @NotNull Map<String, BigDecimal> fGetAllFundingRateHistory();

    @NotNull Map<String, BigDecimal> fGetAllFundingRateCurrent();

    void fStartUserData();

    void fKeepLiveUserData();

    void fCloseUserData();

    @Contract("_, _ -> new")
    @NotNull BaseExchangeConnector.WebSocketSubscribe wfSubscribeBookTicker(@NotNull Consumer<BookTick> consumer, @NotNull String symbol);

    @Contract("_, _, _ -> new")
    @NotNull BaseExchangeConnector.WebSocketSubscribe wfSubscribeCandle(@NotNull Consumer<Candle> consumer, @NotNull String symbol, @NotNull TimeUnitMarket timeUnitMarket);

    @NotNull CompletableFuture<JsonNode> wfSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amountBase, @Nullable String nameOrder, boolean reduceOnly) throws ReduceOnlyRejectException;

    @NotNull String uGetWWS();

    @NotNull BaseExchangeConnector.WebSocketSubscribe wuSubscribeEventOrderTradeUpdate(Consumer<OrderUpdate> consumer);

    @NotNull BaseExchangeConnector.WebSocketSubscribe wuCreateEventAccountUpdate(Consumer<JsonNode> consumer);

    boolean cPossibleConvert(@NotNull String fromAsset, @NotNull String toAsset);

    @Nullable ConvertConfig cGetMinMaxConvert(@NotNull String fromAsset, @NotNull String toAsset);

    void cConvert(@NotNull String fromAsset, @NotNull String toAsset, BigDecimal amount, boolean fromAmount);

    BigDecimal mGetInterest(@NotNull String asset);

    void mSetEnableInsolated(@NotNull String symbol, boolean enable);

    boolean mIsEnableInsolated(@NotNull String symbol);

    boolean mIsAllowInsolated(@NotNull String symbol);

    BigDecimal mGetMaxLimitBorrowable(@Nullable String symbol, @NotNull String asset);

    @Contract("_, _ -> new")
    @NotNull BigDecimal mGetMaxAmountBorrowable(@Nullable String symbol, @NotNull String asset) throws SystemNotEnoughAssetException;

    BigDecimal mGetBorrowed(@NotNull String symbol);

    void mBorrow(@NotNull String symbol, @NotNull String asset, @NotNull BigDecimal amount);

    void mSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amount, @NotNull String nameOrder, boolean amountInBaseAsset);

    void mRepay(@NotNull String symbol, @NotNull String asset, BigDecimal amount);

    @Contract("_ -> new")
    @NotNull BalanceInsolated miGetBalance(@NotNull String symbol);

    @NotNull AssetMargin mcGetBalance(@NotNull String asset);

    @NotNull Long getTimeSever();

    @NotNull BaseExchangeConnector.ConnectorConfig getConfig();

    @NotNull String getExchangeName();

    default void close(){
        stop();
    }

    @Getter
    @RequiredArgsConstructor
    enum Transfer {
        SPOT_TO_FUTURE("MAIN_UMFUTURE"),
        FUTURE_TO_SPOT("UMFUTURE_MAIN"),
        SPOT_TO_MARGIN("MAIN_MARGIN"),
        MARGIN_TO_SPOT("MARGIN_MAIN"),
        MARGIN_TO_ISOLATED("MARGIN_ISOLATEDMARGIN"),
        ISOLATED_TO_MARGIN("ISOLATEDMARGIN_MARGIN");
        private final String method;
    }

    enum IncomeType{
        TRANSFER,
        WELCOME_BONUS,
        REALIZED_PNL,
        FUNDING_FEE,
        COMMISSION,
        INSURANCE_CLEAR,
        REFERRAL_KICKBACK,
        COMMISSION_REBATE,
        API_REBATE,
        CONTEST_REWARD,
        CROSS_COLLATERAL_TRANSFER,
        OPTIONS_PREMIUM_FEE,
        OPTIONS_SETTLE_PROFIT,
        INTERNAL_TRANSFER,
        AUTO_EXCHANGE,
        DELIVERED_SETTELMENT,
        COIN_SWAP_DEPOSIT,
        COIN_SWAP_WITHDRAW,
        POSITION_LIMIT_INCREASE_FEE,
        STRATEGY_UMFUTURES_TRANSFER,
        FEE_RETURN,
        BFUSD_REWARD,
        SPECIAL_FUNDING_FEE
    }

    record OrderUpdate(String name, String symbol, SideOrder sideOrder, StatusOrder statusOrder) {}

    record FuturePosition(@NotNull String symbol, @NotNull BigDecimal quantity, @NotNull BigDecimal entryPriceAvg, @NotNull BigDecimal pnlUnrealize) {
        @Contract(pure = true)
        public @NotNull SidePosition sidePosition() {
            if (quantity.signum() == 1) return SidePosition.LONG;
            else return SidePosition.SHORT;
        }
    }

    record AssetMargin(String asset, BigDecimal free, BigDecimal borrowed, BigDecimal interest) {
        @Contract(pure = true)
        public @NotNull BigDecimal totalRepay(){
            return borrowed.add(interest);
        }
    }

    record BalanceInsolated(AssetMargin base, AssetMargin quote) {
        @Contract(pure = true)
        public @NotNull String symbol() {
            return base.asset + quote.asset;
        }

        public AssetMargin asset(String asset) {
            if (base.asset.equals(asset)) {
                return base;
            }else return quote;
        }
    }

    record BalanceFuture(@NotNull @Unmodifiable Map<String, BigDecimal> available, @NotNull @Unmodifiable Map<String, BigDecimal> valued) {}

    record Transaction(@NotNull String symbol, @NotNull IncomeType incomeType, BigDecimal amount, String asset, long date) {}

    @Data
    @SuperBuilder
    @EqualsAndHashCode(callSuper = true)
    class ConnectorConfig extends BaseConfig {
        @Builder.Default private int maxStreamsPerSubscribe = 200;
        @Builder.Default private long cooldownMsPerRequest = 1_000;
        @Builder.Default private boolean isTestNet = true;
        @Builder.Default private boolean logsRequest = false;
        @Builder.Default private String key = "";
        @Builder.Default private String secret = "";
    }

}
