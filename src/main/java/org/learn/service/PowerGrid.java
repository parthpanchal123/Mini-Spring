package org.learn.service;

import org.learn.annotations.MyService;

// 1. A Singleton dependency
@MyService(scope = "singleton")
public class PowerGrid {
    public void providePower() {
        System.out.println("[PowerGrid] Supplying electricity...");
    }
}