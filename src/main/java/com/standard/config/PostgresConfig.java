package com.standard.config;

import com.standard.common.constant.Standard;
import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

/** Postgres 전용 Mapper와 Repository 연결 */
@Configuration
@MapperScan(
    basePackages = "com.standard.mybatis.mapper.postgresql",
    sqlSessionFactoryRef = "postgresSession")
@EnableJpaRepositories(
    basePackages = "com.standard.jpa.repository.postgresql",
    entityManagerFactoryRef = "postgresEntities",
    transactionManagerRef = Standard.POSTGRES_TX)
public class PostgresConfig {
  @Bean
  @ConfigurationProperties("db.postgres")
  DataSourceProperties postgresProperties() {
    return new DataSourceProperties();
  }

  @Bean
  DataSource postgresSource(
      @Value("${app.sql-log:false}") boolean trace, @Value("${app.ddl:validate}") String ddl) {
    return Database.source(postgresProperties(), trace, ddl);
  }

  @Bean
  SqlSessionFactory postgresSession(@Qualifier("postgresSource") DataSource source)
      throws Exception {
    return Database.session(source, "postgresql");
  }

  @Bean
  LocalContainerEntityManagerFactoryBean postgresEntities(
      @Qualifier("postgresSource") DataSource source, @Value("${app.ddl:validate}") String ddl) {
    return Database.entities(source, "postgresql", ddl);
  }

  @Bean
  JpaTransactionManager postgresTx(@Qualifier("postgresEntities") EntityManagerFactory factory) {
    return new JpaTransactionManager(factory);
  }
}
