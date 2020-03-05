package com.maoyan.movie.taskcenter.provider.config;

import com.dianping.zebra.group.jdbc.GroupDataSource;
import com.github.pagehelper.PageInterceptor;
import java.util.Properties;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author liyebing created on 17/10/18.
 * @version $Id$
 */
@Configuration
@ConfigurationProperties(prefix = "zebra")
@EnableTransactionManagement(order = 1, proxyTargetClass = true)
public class DataSourceConfig {

    private String jdbcRef;
    private String poolType;

    @Bean(destroyMethod = "close", initMethod = "init")
    public GroupDataSource dataSource() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRef);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory1() throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource());
        sessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
        //分页插件
        Properties properties = new Properties();
        properties.setProperty("helperDialect", "mysql");
        Interceptor interceptor = new PageInterceptor();
        interceptor.setProperties(properties);
        sessionFactory.setPlugins(new Interceptor[]{interceptor});

        return sessionFactory.getObject();
    }

    @Bean
    public PlatformTransactionManager txManager() {
        return new DataSourceTransactionManager(dataSource());
    }

    public String getJdbcRef() {
        return jdbcRef;
    }

    public void setJdbcRef(String jdbcRef) {
        this.jdbcRef = jdbcRef;
    }

    public String getPoolType() {
        return poolType;
    }

    public void setPoolType(String poolType) {
        this.poolType = poolType;
    }
}
