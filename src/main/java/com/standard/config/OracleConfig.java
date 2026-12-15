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

/** Oracle 전용 Mapper와 Repository 연결 */
@Configuration
@MapperScan(
    basePackages = "com.standard.mybatis.mapper.oracle",
    sqlSessionFactoryRef = "oracleSession")
@EnableJpaRepositories(
    basePackages = "com.standard.jpa.repository.oracle",
    entityManagerFactoryRef = "oracleEntities",
    transactionManagerRef = Standard.ORACLE_TX)
public class OracleConfig {
  @Bean
  @ConfigurationProperties("db.oracle")
  DataSourceProperties oracleProperties() {
    return new DataSourceProperties();
  }

  @Bean
  DataSource oracleSource(
      @Value("${app.sql-log:false}") boolean trace, @Value("${app.ddl:validate}") String ddl) {
    return Database.source(oracleProperties(), trace, ddl);
  }

  @Bean
  SqlSessionFactory oracleSession(@Qualifier("oracleSource") DataSource source) throws Exception {
    return Database.session(source, "oracle");
  }

  @Bean
  LocalContainerEntityManagerFactoryBean oracleEntities(
      @Qualifier("oracleSource") DataSource source, @Value("${app.ddl:validate}") String ddl) {
    return Database.entities(source, "oracle", ddl);
  }

  @Bean
  JpaTransactionManager oracleTx(@Qualifier("oracleEntities") EntityManagerFactory factory) {
    return new JpaTransactionManager(factory);
  }
}
