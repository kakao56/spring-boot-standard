package com.standard.jpa.entity.oracle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.standard.common.constant.Standard;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** 직접 할당하는 키 매핑 예제. 테스트가 끝나면 롤백한다. */
@SpringBootTest
@ActiveProfiles("local")
@Transactional(Standard.ORACLE_TX)
class EmbeddedIdTest {
  @PersistenceContext(unitName = "oracle")
  private EntityManager em;

  @Data
  @Embeddable
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CompanyId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "COMPANY_CD")
    private String companyCd;
  }

  @Data
  @Builder
  @Entity(name = "SampleCompany")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Company {
    @EmbeddedId private CompanyId id;
    private String name;
  }

  @Data
  @Embeddable
  @NoArgsConstructor
  @AllArgsConstructor
  public static class DepartmentId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "COMPANY_CD")
    private String companyCd;

    @Column(name = "DEPT_CD")
    private String deptCd;
  }

  @Data
  @Builder
  @Entity(name = "SampleDepartment")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Department {
    @EmbeddedId private DepartmentId id;
    private String name;
  }

  @Test
  void singleKey() {
    em.persist(Company.builder().id(new CompanyId("1000")).name("본사").build());
    em.flush();
    em.clear();
    assertEquals("본사", em.find(Company.class, new CompanyId("1000")).getName());
  }

  @Test
  void compositeKey() {
    em.persist(Department.builder().id(new DepartmentId("1000", "01")).name("개발").build());
    em.persist(Department.builder().id(new DepartmentId("2000", "01")).name("영업").build());
    em.flush();
    em.clear();
    assertEquals("개발", em.find(Department.class, new DepartmentId("1000", "01")).getName());
    assertEquals("영업", em.find(Department.class, new DepartmentId("2000", "01")).getName());
  }
}
