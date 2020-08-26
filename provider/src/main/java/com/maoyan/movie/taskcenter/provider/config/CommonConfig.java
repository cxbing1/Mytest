package com.maoyan.movie.taskcenter.provider.config;

import com.meituan.jmonitor.JMonitorAgent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;

@Configuration
public class CommonConfig {

    @Bean
    public ApplicationListener<ContextRefreshedEvent> jmonitorStartListener(){
        return new ApplicationListener<ContextRefreshedEvent>() {
            @Override
            public void onApplicationEvent(ContextRefreshedEvent event) {
                JMonitorAgent.initJMonitorAgent("jmonitor.properties");
                JMonitorAgent.getJMonitorAgent().start();
            }
        };
    }

    @Bean
    public ApplicationListener<ContextClosedEvent> jmonitorCloseListener(){
        return new ApplicationListener<ContextClosedEvent>() {
            @Override
            public void onApplicationEvent(ContextClosedEvent event) {
                JMonitorAgent.getJMonitorAgent().stop();
            }
        };
    }
}
