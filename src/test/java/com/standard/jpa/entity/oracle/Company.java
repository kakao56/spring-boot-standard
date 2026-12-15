package com.standard.jpa.entity.oracle;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 단일키를 직접 할당하는 회사 엔티티 */
@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SAMPLE_COMPANY")
public class Company {
  @EmbeddedId private CompanyId id;

  @Column(name = "COMPANY_NM")
  private String name;
}
