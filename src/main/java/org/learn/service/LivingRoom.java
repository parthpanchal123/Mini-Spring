package org.learn.service;

import org.learn.annotations.MyAutowired;
import org.learn.annotations.MyService;

// 3. A Service with dependencies
@MyService(scope = "singleton")
public class LivingRoom {
    @MyAutowired
    private PowerGrid grid;

    @MyAutowired
    private SmartBulb bulb;

    public void turnOnLights() {
        grid.providePower();
        System.out.println("[LivingRoom] Lights are shining via " + bulb);
    }
}