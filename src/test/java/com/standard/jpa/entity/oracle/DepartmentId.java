package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 회사 코드와 부서 코드로 구성한 복합키 */
@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentId implements Serializable {
  private static final long serialVersionUID = 1L;

  @Column(name = "COMPANY_CD")
  private String companyCd;

  @Column(name = "DEPT_CD")
  private String deptCd;
}
