package dev.vishesh.multi_threading.locks;

public interface ExchangeRateCache {
    Double getRate(String currencyPair);
    void updateRate(String currencyPair, Double rate);
}
