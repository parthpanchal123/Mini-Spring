package org.learn.service;

import org.learn.annotations.MyService;

// 2. A Prototype bean (new instance every time)
@MyService(scope = "prototype")
public class SmartBulb {
    public SmartBulb() {
        System.out.println("[SmartBulb] New bulb manufactured!");
    }
}