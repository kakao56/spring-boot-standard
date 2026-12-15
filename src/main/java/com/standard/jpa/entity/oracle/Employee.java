package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Oracle 사원 테이블. 사번은 DB에서 생성한다. */
@Entity
@Table(name = "employee")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "emp_no")
  private Long empNo;

  @Column(name = "company_cd", nullable = false, length = 30)
  private String companyCd;

  @Column(name = "emp_nm", nullable = false, length = 100)
  private String empNm;

  /** 자동 채번 키는 빌더에서 입력받지 않는다. */
  @Builder
  private Employee(String companyCd, String empNm) {
    this.companyCd = companyCd;
    this.empNm = empNm;
  }

  public void rename(String name) {
    empNm = name;
  }
}
