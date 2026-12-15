package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 회사 코드로 직접 할당하는 단일키 */
@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class CompanyId implements Serializable {
  private static final long serialVersionUID = 1L;

  @Column(name = "COMPANY_CD")
  private String companyCd;
}
