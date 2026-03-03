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
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableJpaRepositories(
    basePackages = {
        "com.example.ezrx.repositories.erp"
    },
    entityManagerFactoryRef = "erpEntityManagerFactory",
    transactionManagerRef = "erpTransactionManager"
)
public class ERPDatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(ERPDatabaseConfig.class);

    @Value("${spring.datasource.erp.url}")
    private String dbUrl;
    @Value("${spring.datasource.erp.username}")
    private String dbUser;
    @Value("${spring.datasource.erp.password}")
    private String dbPassword;
    @Value("${spring.datasource.erp.hikari.maximum-pool-size:10}")
    private int maxPoolSize;
    @Value("${spring.datasource.erp.hikari.minimum-idle:2}")
    private int minIdle;
    @Value("${spring.datasource.erp.hikari.connection-timeout:30000}")
    private long connectionTimeout;
    @Value("${spring.datasource.erp.hikari.idle-timeout:600000}")
    private long idleTimeout;
    @Value("${spring.datasource.erp.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${spring.jpa.hibernate.ddl-auto:none}")
    private String ddlAuto;
    @Value("${spring.jpa.show-sql:false}")
    private boolean showSql;

    @Bean(name = "erpDataSource")
    public DataSource erpDataSource() {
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

        log.info("ERP DataSource initialized → {}", dbUrl.replaceAll("://.*@", "://***:***@"));
        return ds;
    }

    @Bean(name = "erpEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            @Qualifier("erpDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("com.example.ezrx.model.erp");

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

    @Bean(name = "erpTransactionManager")
    public PlatformTransactionManager transactionManager(
            @Qualifier("erpEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
