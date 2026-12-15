package com.standard.entity;

import jakarta.persistence.*;
import lombok.*;

/** 두 DB의 동일한 사원 테이블 구조를 공유한다. */
@Entity
@Table(name="employee")
@Getter
@NoArgsConstructor(access=AccessLevel.PROTECTED)
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="emp_no")
    private Long empNo;

    @Column(name="company_cd", nullable=false, length=30)
    private String companyCd;

    @Column(name="emp_nm", nullable=false, length=100)
    private String empNm;

    public Employee(String companyCd, String empNm) {
        this.companyCd = companyCd;
        this.empNm = empNm;
    }

    public void rename(String name) { empNm = name; }
}
