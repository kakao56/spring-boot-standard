package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 같은 부서 코드도 회사별로 구분하는 부서 엔티티 */
@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SAMPLE_DEPARTMENT")
public class Department {
  @EmbeddedId private DepartmentId id;

  @Column(name = "DEPARTMENT_NM")
  private String name;
}
