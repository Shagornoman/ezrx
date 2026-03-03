package com.example.ezrx.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.example.ezrx.repositories.sales",
        entityManagerFactoryRef = "salesEntityManagerFactory",
        transactionManagerRef = "salesTransactionManager"
)
public class SalesDatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(SalesDatabaseConfig.class);

    @Value("${spring.datasource.sales.url}")
    private String dbUrl;

    @Value("${spring.datasource.sales.username}")
    private String dbUser;

    @Value("${spring.datasource.sales.password}")
    private String dbPassword;

    @Value("${spring.datasource.sales.hikari.maximum-pool-size:20}")
    private int maxPoolSize;

    @Value("${spring.datasource.sales.hikari.minimum-idle:5}")
    private int minIdle;

    @Value("${spring.datasource.sales.hikari.connection-timeout:20000}")
    private long connectionTimeout;

    @Value("${spring.datasource.sales.hikari.idle-timeout:300000}")
    private long idleTimeout;

    @Value("${spring.datasource.sales.hikari.max-lifetime:1500000}")
    private long maxLifetime;

    @Value("${spring.jpa.show-sql:false}")
    private boolean showSql;

    @Value("${spring.jpa.hibernate.ddl-auto:none}")
    private String ddlAuto;

    @Bean(name = "salesDataSource")
    public DataSource salesDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(dbUrl);
        ds.setUsername(dbUser);
        ds.setPassword(dbPassword);
        ds.setDriverClassName("org.postgresql.Driver");

        ds.setMaximumPoolSize(maxPoolSize);
        ds.setMinimumIdle(minIdle);
        ds.setConnectionTimeout(connectionTimeout);
        ds.setIdleTimeout(idleTimeout);
        ds.setMaxLifetime(maxLifetime);

        ds.setReadOnly(true);
        ds.setAutoCommit(true);
        ds.setPoolName("Sales-Hikari-Pool");

        ds.addDataSourceProperty("reWriteBatchedInserts", "true");
        ds.addDataSourceProperty("cachePrepStmts", "true");
        ds.addDataSourceProperty("prepStmtCacheSize", "250");
        ds.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        log.info("Sales DataSource initialized → {}", dbUrl.replaceAll("://.*@", "://***:***@"));
        return ds;
    }

    @Bean(name = "salesEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean salesEntityManagerFactory(
            @Qualifier("salesDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("com.example.ezrx.model.sales");

        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        emf.setJpaVendorAdapter(vendorAdapter);

        Properties jpaProperties = new Properties();
        jpaProperties.setProperty("hibernate.hbm2ddl.auto", ddlAuto);
        jpaProperties.setProperty("hibernate.show_sql", String.valueOf(showSql));
        jpaProperties.setProperty("hibernate.format_sql", "true");
        jpaProperties.setProperty("hibernate.use_sql_comments", "true");
        jpaProperties.setProperty("hibernate.jdbc.batch_size", "50");
        jpaProperties.setProperty("hibernate.order_inserts", "true");
        jpaProperties.setProperty("hibernate.order_updates", "true");
        jpaProperties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

        emf.setJpaProperties(jpaProperties);
        return emf;
    }
    @Bean(name = "salesTransactionManager")
    public PlatformTransactionManager salesTransactionManager(
            @Qualifier("salesEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    @Bean(name = "salesJdbcTemplate")
    public JdbcTemplate salesJdbcTemplate(@Qualifier("salesDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
