package com.maoyan.movie.taskcenter.provider.config;

import com.dianping.zebra.dao.datasource.ZebraRoutingDataSource;
import com.dianping.zebra.group.jdbc.GroupDataSource;
import com.dianping.zebra.shard.jdbc.ShardDataSource;
import com.google.common.collect.ImmutableMap;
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

import javax.sql.DataSource;

/**
 * @author liyebing created on 17/10/18.
 * @version $Id$
 */
@Configuration
@ConfigurationProperties(prefix = "zebra")
@EnableTransactionManagement(order = 1, proxyTargetClass = true)
@MapperScan(basePackages = {"com.maoyan.movie.taskcenter.dao"})
public class DataSourceConfig {

    private String poolType;
    private String shardRuleName;
    private String jdbcRefDataCenter;


    @Bean(destroyMethod = "close", initMethod = "init", name = "dataCenterDataSource")
    public GroupDataSource dataCenterDataSource() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRefDataCenter);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource")
    public ShardDataSource userProgressDataSource() {
        ShardDataSource dataSource = new ShardDataSource();
        dataSource.setRuleName(shardRuleName);
        dataSource.setDefaultDatasource(jdbcRefDataCenter);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean(name = "routeDataSource")
    public ZebraRoutingDataSource routeDataSource() {
        ZebraRoutingDataSource dataSource = new ZebraRoutingDataSource();
        dataSource.setTargetDataSources(ImmutableMap.<String, DataSource>builder()
                .put("dataCenterDataSource", dataCenterDataSource())
                .put("userProgressDataSource", userProgressDataSource())
                .build());
        dataSource.setDefaultTargetDataSource(dataCenterDataSource());
        return dataSource;
    }

    @Bean
    public SqlSessionFactory sqlSessionFactory() throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(routeDataSource());
        sessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
        return sessionFactory.getObject();
    }

    @Bean
    public PlatformTransactionManager txManager() {
        return new DataSourceTransactionManager(routeDataSource());
    }

    public String getJdbcRefDataCenter() {
        return jdbcRefDataCenter;
    }

    public void setJdbcRefDataCenter(String jdbcRefDataCenter) {
        this.jdbcRefDataCenter = jdbcRefDataCenter;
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
