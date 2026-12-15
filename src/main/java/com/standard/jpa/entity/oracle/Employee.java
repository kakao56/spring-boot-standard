package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Oracle 사원 테이블. 사번은 DB에서 생성한다. */
@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "EMPLOYEE")
public class Employee {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "EMP_NO")
  private Long empNo;

  @Column(name = "COMPANY_CD", nullable = false, length = 30)
  private String companyCd;

  @Column(name = "EMP_NM", nullable = false, length = 100)
  private String empNm;

  public void rename(String name) {
    empNm = name;
  }
}
