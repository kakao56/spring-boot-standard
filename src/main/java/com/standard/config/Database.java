package com.standard.config;

import com.p6spy.engine.spy.P6DataSource;
import com.standard.common.util.CamelMap;
import com.zaxxer.hikari.HikariDataSource;
import java.util.Map;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

/** 같은 DataSource로 MyBatis 조회와 JPA 편집을 구성한다. */
class Database {
  static DataSource source(DataSourceProperties properties, boolean trace, String ddl) {
    if ((trace || !"validate".equals(ddl))
        && !properties.determineUrl().startsWith("jdbc:h2:mem:")) {
      throw new IllegalStateException("로컬 SQL 로그와 자동 DDL은 메모리 DB에서만 사용하세요.");
    }
    var pool = properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    return trace ? new P6DataSource(pool) : pool;
  }

  static SqlSessionFactory session(DataSource source) throws Exception {
    var factory = new SqlSessionFactoryBean();
    factory.setDataSource(source);
    factory.setTypeAliases(CamelMap.class);
    factory.setMapperLocations(new ClassPathResource("mybatis/mapper/EmployeeMapper.xml"));
    return factory.getObject();
  }

  static LocalContainerEntityManagerFactoryBean entities(
      DataSource source, String unit, String ddl) {
    var factory = new LocalContainerEntityManagerFactoryBean();
    factory.setPersistenceUnitName(unit);
    factory.setDataSource(source);
    factory.setPackagesToScan("com.standard.jpa.entity");
    factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
    factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", ddl));
    return factory;
  }
}
