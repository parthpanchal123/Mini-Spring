package org.learn;

import org.learn.config.MiniSpring;
import org.learn.service.LivingRoom;
import org.learn.service.PowerGrid;
import org.learn.service.SmartBulb;

public class Main {
    public static void main(String[] args) throws Exception {
        // Initialize the container and scan for services
        MiniSpring context = new MiniSpring();
        context.start("org.learn.service");

        System.out.println("\n--- Testing Dependency Injection ---");
        // LivingRoom depends on SmartBulb and PowerGrid, they should be injected
        // automatically
        LivingRoom room = context.getBean(LivingRoom.class);
        room.turnOnLights();

        System.out.println("\n--- Testing Prototype Scope ---");
        // SmartBulb is defined as "prototype", so every getBean call should return a
        // new instance
        SmartBulb bulb1 = context.getBean(SmartBulb.class);
        SmartBulb bulb2 = context.getBean(SmartBulb.class);
        System.out.println("Bulb 1: " + bulb1);
        System.out.println("Bulb 2: " + bulb2);

        if (bulb1 != bulb2) {
            System.out.println("SUCCESS: Prototype scope verified!");
        }

        System.out.println("\n--- Testing Singleton Scope ---");
        // PowerGrid is defined as "singleton" (default), so every getBean call should
        // return the same instance
        PowerGrid grid1 = context.getBean(PowerGrid.class);
        PowerGrid grid2 = context.getBean(PowerGrid.class);
        if (grid1 == grid2) {
            System.out.println("SUCCESS: Singleton scope verified!");
        }

    }
}