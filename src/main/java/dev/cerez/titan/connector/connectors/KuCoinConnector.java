package dev.cerez.titan.connector.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import dev.cerez.titan.connector.BaseExchangeConnector;
import dev.cerez.titan.connector.exception.exchange.*;
import dev.cerez.titan.connector.model.*;
import dev.cerez.titan.connector.model.order.OrderFuture;
import dev.cerez.titan.connector.model.order.OrderSpotResult;
import dev.cerez.titan.connector.model.order.SpotOrder;
import dev.cerez.titan.utils.Provider;
import dev.cerez.titan.utils.Revocable;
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

public class KuCoinConnector extends BaseExchangeConnector {
    public KuCoinConnector(@NotNull Provider<ConnectorConfig> config) {
        super(config);
    }

    @Override
    protected void internalStart() {

    }

    @Override
    protected void internalStop() {

    }

    @Override
    protected CompletableFuture<JsonNode> sendSignedWebSocketRequest(@NotNull String url, @NotNull String method, @NotNull Map<String, Object> params) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected CompletableFuture<JsonNode> sendPublicWebSocketRequest(@NotNull String url, @NotNull String method, @NotNull Map<String, Object> params) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected @NotNull JsonNode sendSignedRequest(@NotNull String baseUrl, @NotNull Method method, @NotNull String endpoint, @NotNull Map<String, Object> params) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected @NotNull JsonNode sendPublicRequest(@NotNull String baseUrl, @NotNull Method method, @NotNull String endpoint, @NotNull Map<String, Object> params) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected @NotNull Revocable subscribeStream(String url, Consumer<JsonNode> consumer, String stream) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void unsubscribeStream(@NotNull String url, @NotNull UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void handleStreamRawExpress(@NotNull String wwsURL, @NotNull String contentToParse) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void handleStreamRaw(@NotNull String wwsURL, @NotNull JsonNode node) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull String sGetHTTPS() {
        return "";
    }

    @Override
    public @NotNull String sGetWWSStream() {
        return "";
    }

    @Override
    public @NotNull String sGetWWS() {
        return "";
    }

    @Override
    public @NotNull Map<String, Symbol> sGetAllSymbols() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BookTickDouble> sGetAllBooks() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, Volume> sGetAllVolume() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> sGetBalance() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public OrderSpotResult sSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, @NotNull BigDecimal amount, @Nullable String nameOrder, boolean amountInBaseAsset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void wsSubscribeBookTickerLegacy(@NotNull Consumer<BookTickDouble> consumer, @NotNull Collection<String> symbols) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void wsUnsubscribeBookTickerLegacy(@NotNull Consumer<BookTickDouble> listener) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void wTransfer(@Nullable String symbol, @NotNull Transfer transfer, @NotNull String asset, @NotNull BigDecimal amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public BigDecimal sGetPrice(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable SpotOrder sGetOrder(@NotNull String symbol, @NotNull String nameOrder) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BookTick sGetBookTick(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.RateLimit sGetRateLimit() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double sPing() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double wsPing() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.WebSocketSubscribe wsSubscribeBookTicker(@NotNull Consumer<BookTick> consumer, @NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void wsUnsubscribeBookTicker(@NotNull UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String fGetHTTPS() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String fGetWWS() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull String fGetWWSStream() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> fGetBalanceAvailable() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> fGetBalanceValued() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BalanceFuture fGetBalance() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull @Unmodifiable Map<String, BigDecimal> fGetUnPNL() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amountBase, @Nullable String nameOrder, boolean reduceOnly) throws ReduceOnlyRejectException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fSendOrderToLimit(@NotNull String symbol, @NotNull SideOrder sideOrder, @NotNull BigDecimal amountBase, @Nullable String nameOrder, @NotNull BigDecimal price, boolean reduceOnly) throws PostOnlyRejectException, ReduceOnlyRejectException, MarginNotSufficienException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fCancelOrderAll(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fCancelOrder(@NotNull String symbol, @NotNull String nameOrder) throws UnknownOrderException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable FuturePosition fGetPosition(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<FuturePosition> fGetPositions() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull @Unmodifiable Map<String, Symbol> fGetAllSymbols() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<OrderFuture> fGetAllOrder(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public double fPing() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fSetLeverage(@NotNull String symbol, int leverage) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BigDecimal fGetPrice(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Volume fGetVolumen(@NotNull String symbol, @NotNull TimeUnitMarket timeUnit) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<Candle> fGetCandles(@NotNull String symbol, int limit, @NotNull TimeUnitMarket timeUnit) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> fGetAllPrices() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.RateLimit fGetRateLimit() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BookTick fGetBookTick(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BookTickMultyLayer fGetBookTick(@NotNull String symbol, int layer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, FundingRate> fGetFundingRate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull List<Transaction> fGetTransaction(long start, long end) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> fGetAllFundingRateHistory() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Map<String, BigDecimal> fGetAllFundingRateCurrent() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fStartUserData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fKeepLiveUserData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void fCloseUserData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.WebSocketSubscribe wfSubscribeBookTicker(@NotNull Consumer<BookTick> consumer, @NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.WebSocketSubscribe wfSubscribeCandle(@NotNull Consumer<Candle> consumer, @NotNull String symbol, @NotNull TimeUnitMarket timeUnitMarket) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull CompletableFuture<JsonNode> wfSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amountBase, @Nullable String nameOrder, boolean reduceOnly) throws ReduceOnlyRejectException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull String uGetWWS() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.WebSocketSubscribe wuSubscribeEventOrderTradeUpdate(Consumer<OrderUpdate> consumer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BaseExchangeConnector.WebSocketSubscribe wuCreateEventAccountUpdate(Consumer<JsonNode> consumer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean cPossibleConvert(@NotNull String fromAsset, @NotNull String toAsset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable ConvertConfig cGetMinMaxConvert(@NotNull String fromAsset, @NotNull String toAsset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void cConvert(@NotNull String fromAsset, @NotNull String toAsset, BigDecimal amount, boolean fromAmount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public BigDecimal mGetInterest(@NotNull String asset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mSetEnableInsolated(@NotNull String symbol, boolean enable) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean mIsEnableInsolated(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean mIsAllowInsolated(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public BigDecimal mGetMaxLimitBorrowable(@Nullable String symbol, @NotNull String asset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BigDecimal mGetMaxAmountBorrowable(@Nullable String symbol, @NotNull String asset) throws SystemNotEnoughAssetException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public BigDecimal mGetBorrowed(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mBorrow(@NotNull String symbol, @NotNull String asset, @NotNull BigDecimal amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mSendOrderToMkt(@NotNull String symbol, @NotNull SideOrder sideOrder, BigDecimal amount, @NotNull String nameOrder, boolean amountInBaseAsset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mRepay(@NotNull String symbol, @NotNull String asset, BigDecimal amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull BalanceInsolated miGetBalance(@NotNull String symbol) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull AssetMargin mcGetBalance(@NotNull String asset) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull Long getTimeSever() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @NotNull String getExchangeName() {
        return "KuCoin";
    }
}
