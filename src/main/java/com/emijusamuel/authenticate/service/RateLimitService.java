package com.emijusamuel.authenticate.service;

public interface RateLimitService {

    boolean tryConsume(String key, long tokens);
    long getNanosToRefill(String key);

}
