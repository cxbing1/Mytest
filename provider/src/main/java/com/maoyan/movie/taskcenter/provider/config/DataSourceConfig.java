package com.maoyan.movie.taskcenter.provider.config;

import com.dianping.zebra.dao.mybatis.ZebraMapperScannerConfigurer;
import com.dianping.zebra.shard.jdbc.ShardDataSource;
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


        @Bean(destroyMethod = "close", initMethod = "init", name = "userProgressDataSource")
        public ShardDataSource userProgressDataSource() {
            ShardDataSource dataSource = new ShardDataSource();
            dataSource.setRuleName(shardRuleName);
            dataSource.setDefaultDatasource(jdbcRefDataCenter);
            dataSource.setPoolType(poolType);
            dataSource.setInitialPoolSize(1);
            dataSource.setMinPoolSize(10);
            dataSource.setMaxPoolSize(100);
            dataSource.setCheckoutTimeout(3000);
            dataSource.setConnectionInitSql("set names utf8mb4");
            dataSource.setExtraJdbcUrlParams("useSSL=false&zeroDateTimeBehavior=convertToNull");
            dataSource.setForbidNoShardKeyQuery(true);
            dataSource.setForbidNoShardKeyWrite(true);
            return dataSource;
        }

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
    }


    @Bean
    public ZebraMapperScannerConfigurer mapperScannerConfigurer() throws IOException {
        ZebraMapperScannerConfigurer configurer = new ZebraMapperScannerConfigurer();
        configurer.setSqlSessionFactoryBeanName("sqlSessionFactory");
        configurer.setBasePackage("com.maoyan.movie.taskcenter.dao");
        return configurer;
    }
}
