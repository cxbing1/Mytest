package com.maoyan.movie.taskcenter.provider.config;

import com.dianping.zebra.shard.jdbc.ShardDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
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
@MapperScan(basePackages = {"com.maoyan.movie.taskcenter.dao"})
public class DataSourceConfig {

    private String jdbcRef;
    private String poolType;
    private String shardRuleName;

    @Bean(destroyMethod = "close", initMethod = "init")
    public ShardDataSource dataSource() {
        ShardDataSource dataSource = new ShardDataSource();
        dataSource.setRuleName(shardRuleName);
        dataSource.setDefaultDatasource(jdbcRef);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory() throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource());
        sessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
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

    public String getShardRuleName() {
        return shardRuleName;
    }

    public void setShardRuleName(String shardRuleName) {
        this.shardRuleName = shardRuleName;
    }
}
