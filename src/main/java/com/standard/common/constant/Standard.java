package com.standard.common.constant;

/** API와 DB 설정에서 공유하는 상수 */
public interface Standard {
  /** 기본 페이지 크기와 상한 */
  int PAGE_SIZE = 20;

  int MAX_SIZE = 1000;

  /** 조회 유형 */
  String EXCEL = "EXCEL";

  /** 엑셀 생성 중 메모리에 남기는 행 수 */
  int EXCEL_WINDOW = 100;

  /** XLSX 응답 형식 */
  String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

  /** 편집 서비스가 사용할 DB별 트랜잭션 매니저 */
  String ORACLE_TX = "oracleTx";

  String POSTGRES_TX = "postgresTx";
}
