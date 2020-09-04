package com.maoyan.movie.taskcenter.provider.config;

import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.monitor.config.MonitorConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfig {

    @Bean(destroyMethod = "stop")
    public Monitor getMonitor() {
        MonitorConfig config = MonitorConfig.loadFromFile("config/monitor.properties");
        Monitor monitor = new Monitor(config);
        monitor.start();
        return monitor;
    }
}
