package com.energy.config;

import com.energy.service.DeviceService;
import com.energy.service.impl.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            System.out.println("Initializing system data...");
            
            // Init Users
            userDetailsService.createDefaultUsers();
            
            // Init Devices
            deviceService.initDevices();
            
            System.out.println("System data initialization completed.");
        };
    }
}
