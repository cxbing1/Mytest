package com.maoyan.movie.taskcenter;

import com.maoyan.movie.mario.config.MarioConfig;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用启动类
 *
 * @author liyebing created on  15/9/14.
 * @version $Id$
 */
@SpringBootApplication( exclude = {DataSourceAutoConfiguration.class, MybatisAutoConfiguration.class})
@PropertySource({
        "classpath:config/oceanus-config.properties",
        "classpath:config/squirrel-config.properties",
        "classpath:config/common.properties"
})
@ImportResource(locations = {
        "classpath:applicationContext.xml"
})
@EnableScheduling
@ComponentScan(basePackageClasses = {AppBootstrap.class, MarioConfig.class})
public class AppBootstrap {

    public static void main(String[] args) {
        SpringApplication.run(AppBootstrap.class, args);
    }

}



