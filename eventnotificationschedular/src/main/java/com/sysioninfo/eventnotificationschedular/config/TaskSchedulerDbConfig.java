package com.sysioninfo.eventnotificationschedular.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.sysioninfo.eventnotificationschedular.repository.taskschedulerdb",
        entityManagerFactoryRef = "taskSchedulerEntityManager",
        transactionManagerRef = "taskSchedulerTransactionManager"
)
public class TaskSchedulerDbConfig {

    // 1️⃣ Bind the properties
    @Bean(name = "taskSchedulerDataSourceProperties")
    @ConfigurationProperties("spring.datasource.dbfortaskschedulerdb")
    public DataSourceProperties taskSchedulerDataSourceProperties() {
        return new DataSourceProperties();
    }

    // 2️⃣ Create HikariDataSource
    @Bean(name = "taskSchedulerDataSource")
    public DataSource taskSchedulerDataSource(
            @Qualifier("taskSchedulerDataSourceProperties") DataSourceProperties properties) {
        return properties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    // 3️⃣ EntityManagerFactory
    @Bean(name = "taskSchedulerEntityManager")
    public LocalContainerEntityManagerFactoryBean taskSchedulerEntityManager(
            @Qualifier("taskSchedulerDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.sysioninfo.eventnotificationschedular.entity");
        em.setPersistenceUnitName("taskSchedulerEvent");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        em.setJpaPropertyMap(Map.of(
                "hibernate.hbm2ddl.auto", "update",
                "hibernate.show_sql", "true"
                // optional: remove dialect, Spring Boot auto-detects MySQL8
        ));

        return em;
    }

    // 4️⃣ Transaction Manager
    @Bean(name = "taskSchedulerTransactionManager")
    public PlatformTransactionManager taskSchedulerTransactionManager(
            @Qualifier("taskSchedulerEntityManager") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
