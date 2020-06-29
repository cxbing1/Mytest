package com.maoyan.movie.taskcenter.provider.config;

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
    private String jdbcRefUserProgress0;
    private String jdbcRefUserProgress1;
    private String jdbcRefUserProgress2;
    private String jdbcRefUserProgress3;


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

    @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource0")
    public GroupDataSource userProgressDataSource0() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRefUserProgress0);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource1")
    public GroupDataSource userProgressDataSource1() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRefUserProgress1);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource2")
    public GroupDataSource userProgressDataSource2() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRefUserProgress2);
        dataSource.setPoolType(poolType);
        dataSource.setMinPoolSize(10);
        dataSource.setMaxPoolSize(100);
        dataSource.setConnectionInitSql("set names utf8mb4");
        dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
        return dataSource;
    }

    @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource3")
    public GroupDataSource userProgressDataSource3() {
        GroupDataSource dataSource = new GroupDataSource();
        dataSource.setJdbcRef(jdbcRefUserProgress3);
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
        dataSource.setDataSourcePool(ImmutableMap.<String, DataSource>builder()
                .put(this.jdbcRefDataCenter, dataCenterDataSource())
                .put(this.jdbcRefUserProgress0, userProgressDataSource0())
                .put(this.jdbcRefUserProgress1, userProgressDataSource1())
                .put(this.jdbcRefUserProgress2, userProgressDataSource2())
                .put(this.jdbcRefUserProgress3, userProgressDataSource3())
                .build());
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
        sessionFactory.setDataSource(userProgressDataSource());
        sessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
        return sessionFactory.getObject();
    }

    @Bean
    public PlatformTransactionManager txManager() {
        return new DataSourceTransactionManager(userProgressDataSource());
    }

    public String getJdbcRefDataCenter() {
        return jdbcRefDataCenter;
    }

    public void setJdbcRefDataCenter(String jdbcRefDataCenter) {
        this.jdbcRefDataCenter = jdbcRefDataCenter;
    }

    public String getJdbcRefUserProgress0() {
        return jdbcRefUserProgress0;
    }

    public void setJdbcRefUserProgress0(String jdbcRefUserProgress0) {
        this.jdbcRefUserProgress0 = jdbcRefUserProgress0;
    }

    public String getJdbcRefUserProgress1() {
        return jdbcRefUserProgress1;
    }

    public void setJdbcRefUserProgress1(String jdbcRefUserProgress1) {
        this.jdbcRefUserProgress1 = jdbcRefUserProgress1;
    }

    public String getJdbcRefUserProgress2() {
        return jdbcRefUserProgress2;
    }

    public void setJdbcRefUserProgress2(String jdbcRefUserProgress2) {
        this.jdbcRefUserProgress2 = jdbcRefUserProgress2;
    }

    public String getJdbcRefUserProgress3() {
        return jdbcRefUserProgress3;
    }

    public void setJdbcRefUserProgress3(String jdbcRefUserProgress3) {
        this.jdbcRefUserProgress3 = jdbcRefUserProgress3;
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
