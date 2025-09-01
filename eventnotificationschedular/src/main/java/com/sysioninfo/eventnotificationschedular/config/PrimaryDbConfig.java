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
        basePackages = "com.sysioninfo.eventnotificationschedular.repository.primarydb",
        entityManagerFactoryRef = "userEventsEntityManager",
        transactionManagerRef = "userEventsTransactionManager"
)
public class PrimaryDbConfig {

    // 1️⃣ Bind the properties
    @Bean(name = "userEventsDataSourceProperties")
    @ConfigurationProperties("spring.datasource.dbforusersevent")
    public DataSourceProperties userEventsDataSourceProperties() {
        return new DataSourceProperties();
    }

    // 2️⃣ Create HikariDataSource using bound properties
    @Bean(name = "userEventsDataSource")
    public DataSource userEventsDataSource(
            @Qualifier("userEventsDataSourceProperties") DataSourceProperties properties) {
        return properties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    // 3️⃣ EntityManagerFactory
    @Bean(name = "userEventsEntityManager")
    public LocalContainerEntityManagerFactoryBean userEventsEntityManager(
            @Qualifier("userEventsDataSource") DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.sysioninfo.eventnotificationschedular.entity");
        em.setPersistenceUnitName("userevents");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        em.setJpaPropertyMap(Map.of(
                "hibernate.hbm2ddl.auto", "update",
                "hibernate.show_sql", "true"
                // optional: remove dialect because Spring Boot auto-detects MySQL8
        ));

        return em;
    }

    // 4️⃣ Transaction Manager
    @Bean(name = "userEventsTransactionManager")
    public PlatformTransactionManager userEventsTransactionManager(
            @Qualifier("userEventsEntityManager") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
