package com.maoyan.movie.taskcenter.provider.config;

import com.dianping.zebra.dao.mybatis.ZebraMapperScannerConfigurer;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.io.IOException;

/**
 * 这里采用内部类是因为配置ZebraMapperScannerConfigurer后，导致zebra配置参数无法注入，改为两层类的配置，可以解决这个问题
 *
 * 参考：
 * Q: 使用基于注解的配置zebra-dao，发生Configuration类的属性注入不进去的情况
 * 摘要：
 * "就是因为ZebraMapperScannerConfigurer实现了BeanDefinitionRegistryPostProcessor这个接口造成后续spring容器的执行的一些顺序问题
 * 引起了上述@Value属性不能注入"
 * https://wiki.maoyan.com/pages/viewpage.action?pageId=72054724
 */
@Configuration
public class DataSourceConfig {

    @Configuration
    @ConfigurationProperties(prefix = "zebra")
    @EnableTransactionManagement(order = 1, proxyTargetClass = true)
    static class DataSourceInner {

        private String poolType;
        private String shardRuleName;
        private String jdbcRefDataCenter;

        private String myShardMigrateKey;
        private String myJdbcRefDataCenter;
        private String myShardRuleName;

        private static final String FILTER_NAME = "cat";

        @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource")
        public javax.sql.DataSource userProgressDataSource() {
            // 初始化源数据源
            com.dianping.zebra.shard.jdbc.ShardDataSource originDataSource = new com.dianping.zebra.shard.jdbc.ShardDataSource();
            originDataSource.setRuleName(shardRuleName);
            originDataSource.setDefaultDatasource(jdbcRefDataCenter);
            originDataSource.setPoolType(poolType);
            originDataSource.setInitialPoolSize(1);
            originDataSource.setMinPoolSize(10);
            originDataSource.setMaxPoolSize(100);
            originDataSource.setCheckoutTimeout(3000);
            originDataSource.setConnectionInitSql("set names utf8mb4");
            originDataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
            //dataSource.setForbidNoShardKeyQuery(true); // 这个配置项，3.1.8版本有，2.11.1版本没有
            originDataSource.setForbidNoShardKeyWrite(true);
            // 设置客户端监控
            com.dianping.zebra.filter.FilterManager filterManager = com.dianping.zebra.filter.FilterManagerFactory.getFilterManager();
            filterManager.addFilter(FILTER_NAME, new com.dianping.zebra.monitor.filter.CatFilter());
            originDataSource.setFilter(FILTER_NAME);
            originDataSource.init();

            // 初始化目标数据源
            com.maoyan.zebra.shard.jdbc.ShardDataSource targetDataSource = new com.maoyan.zebra.shard.jdbc.ShardDataSource();
            targetDataSource.setRuleName(myShardRuleName);
            targetDataSource.setDefaultDatasource(myJdbcRefDataCenter);
            targetDataSource.setPoolType(poolType);
            targetDataSource.setInitialPoolSize(1);
            targetDataSource.setMinPoolSize(10);
            targetDataSource.setMaxPoolSize(100);
            targetDataSource.setCheckoutTimeout(3000);
            targetDataSource.setConnectionInitSql("set names utf8mb4");
            targetDataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
            targetDataSource.setForbidNoShardKeyWrite(true);
            // 设置客户端监控
            com.maoyan.zebra.filter.FilterManager myFilterManager = com.maoyan.zebra.filter.FilterManagerFactory.getFilterManager();
            myFilterManager.addFilter(FILTER_NAME, new com.maoyan.zebra.monitor.filter.CatFilter());
            targetDataSource.setFilter(FILTER_NAME);
            targetDataSource.init();

            // MigrateKey值需要替换！！！！下方值仅供参考
            com.maoyan.zebra.migrate.jdbc.MigrateDataSource migrateDataSource = new com.maoyan.zebra.migrate.jdbc.MigrateDataSource();
            migrateDataSource.setMigrateKey(myShardMigrateKey);
            migrateDataSource.setOrigin(originDataSource);
            migrateDataSource.setTarget(targetDataSource);
            return migrateDataSource;
        }

        // 原美团集群的zebra配置
//        @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource")
//        public ShardDataSource userProgressDataSourceOld() {
//            ShardDataSource dataSource = new ShardDataSource();
//            dataSource.setRuleName(shardRuleName);
//            dataSource.setDefaultDatasource(jdbcRefDataCenter);
//            dataSource.setPoolType(poolType);
//            dataSource.setInitialPoolSize(1);
//            dataSource.setMinPoolSize(10);
//            dataSource.setMaxPoolSize(100);
//            dataSource.setCheckoutTimeout(3000);
//            dataSource.setConnectionInitSql("set names utf8mb4");
//            dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
//            //dataSource.setForbidNoShardKeyQuery(true); // 这个配置项，3.1.8版本有，2.11.1版本没有
//            dataSource.setForbidNoShardKeyWrite(true);
//            return dataSource;
//        }

        @Bean(name = "sqlSessionFactory")
        public SqlSessionFactory sqlSessionFactory() throws Exception {
            SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
            sessionFactory.setDataSource(userProgressDataSource());
            sessionFactory.setConfigLocation(new ClassPathResource("mybatis-config.xml"));
            sessionFactory.setTypeAliasesPackage("com.maoyan.movie.taskcenter.dao");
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

        public String getMyShardMigrateKey() {
            return myShardMigrateKey;
        }

        public void setMyShardMigrateKey(String myShardMigrateKey) {
            this.myShardMigrateKey = myShardMigrateKey;
        }

        public String getMyJdbcRefDataCenter() {
            return myJdbcRefDataCenter;
        }

        public void setMyJdbcRefDataCenter(String myJdbcRefDataCenter) {
            this.myJdbcRefDataCenter = myJdbcRefDataCenter;
        }

        public String getMyShardRuleName() {
            return myShardRuleName;
        }

        public void setMyShardRuleName(String myShardRuleName) {
            this.myShardRuleName = myShardRuleName;
        }
    }


    @Bean
    public ZebraMapperScannerConfigurer mapperScannerConfigurer() throws IOException {
        ZebraMapperScannerConfigurer configurer = new ZebraMapperScannerConfigurer();
        configurer.setSqlSessionFactoryBeanName("sqlSessionFactory");
        configurer.setBasePackage("com.maoyan.movie.taskcenter.dao");
        return configurer;
    }
}
