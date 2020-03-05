package com.maoyan.movie.taskcenter;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;

/**
 * 应用启动类
 *
 * @author liyebing created on  15/9/14.
 * @version $Id$
 */
@SpringBootApplication
@PropertySource({
        "classpath:config/mafka-producer-config.properties",
        "classpath:config/mafka-consumer-config.properties",
        "classpath:config/oceanus-config.properties",
        "classpath:config/squirrel-config.properties",
        "classpath:config/common.properties"
})
@ImportResource(locations = {
        "classpath:applicationContext.xml"
})
@MapperScan("com.maoyan.movie.taskcenter.dao")
public class AppBootstrap {

    public static void main(String[] args) {
        SpringApplication.run(AppBootstrap.class, args);
    }

}



