# spring-boot-standard

Java 21 · Spring Boot 3.5 · Gradle. 사원 API 한 세트로 MyBatis XML 조회와 JPA 편집을 실습합니다. 화면과 인증은 포함하지 않습니다.

## 시작하기

JDK 21에서 아래 명령을 실행합니다. Windows에서는 gradlew.bat을 사용합니다.

```sh
./gradlew clean build
java -jar build/libs/spring-boot-standard.jar
```

[Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html)에서 사원 등록 후 목록을 조회합니다. 기본 local 프로필은 별도 H2 메모리 DB 두 개를 사용합니다. 시작할 때 비어 있고 종료하면 사라집니다. 사원 API는 Oracle 전용 Mapper와 편집 서비스를 사용합니다. DB는 URL이나 본문으로 선택하지 않습니다. PostgreSQL은 전용 설정과 빈 패키지만 제공합니다. 사원 테이블이 필요하지 않습니다.

## 첫 요청

```sh
base=http://127.0.0.1:8080/api/employee
curl "$base/insertEmployee" -H 'Content-Type: application/json' -d '{"pCompanyCd":"1000","pEmpNm":"홍길동"}'
curl "$base/selectEmployeeList" -H 'Content-Type: application/json' -d '{"pCompanyCd":"1000","pPageNo":"1","pPageSize":"20"}'
curl "$base/selectEmployeeList" -H 'Content-Type: application/json' -d '{"pCompanyCd":"1000","pType":"EXCEL","pFileName":"사원목록","pColumns":[{"key":"empNo","label":"사번","type":"NUMBER"},{"key":"companyCd","label":"Code","type":"STRING"},{"key":"empNm","label":"이름","type":"STRING"}]}' -o employees.xlsx
```

모든 업무 API는 POST /api/employee 아래에 있습니다. 요청 JSON은 `Map<String, Object> pMap`으로 받습니다. 입력 키에만 p 접두어를 붙입니다. 필수값 누락, null, 공백은 HTTP 400과 필수 키 전체 목록을 반환합니다.

| 경로 | 필수 키 | 동작 |
|---|---|---|
| /insertEmployee | pCompanyCd, pEmpNm | 자동 발급된 empNo 반환 |
| /selectEmployeeList | pCompanyCd | pEmpNm 정확히 일치 검색, pPageNo 기본 1, pPageSize 기본 20 및 최대 1000 |
| /selectEmployeeDetail | pCompanyCd, pEmpNo | 없으면 빈 객체 |
| /updateEmployee | pCompanyCd, pEmpNo, pEmpNm | 사원명 변경 |
| /deleteEmployee | pCompanyCd, pEmpNo | 사원 삭제 |

목록은 첫 페이지에만 totalCount를 반환하며 0건이면 목록 SQL을 생략합니다. 두 번째 페이지부터는 목록만 조회합니다. 조회에 별도 트랜잭션이 없어 동시 편집 시 건수와 목록이 달라질 수 있습니다. pType이 EXCEL인 경우에만 (대소문자 무관) 페이징 없이 전체 검색 결과를 XLSX로 받습니다. 0건도 헤더를 반환합니다. 샘플은 전체 목록과 파일을 메모리에 담으므로 대량 처리에는 스트리밍이 필요합니다.

## 소스를 읽는 순서

1. controller/EmployeeController에서 Swagger 예시, checkNull, 페이징과 응답을 확인합니다.
2. mybatis/service/EmployeeQueryService와 resources/mybatis/mapper/oracle/OracleEmployeeMapper.xml에서 Oracle 전용 조회 SQL을 확인합니다. 각 SQL은 독립적으로 작성하며, 페이징은 OFFSET FETCH를 사용합니다. DBeaver에서 실행할 때는 조건에 맞게 if 태그를 제거하고 바인딩 값을 지정합니다.
3. jpa/service의 EmployeeCommandService가 트랜잭션 안에서 JPA 편집을 처리합니다. 두 DB를 한 번에 커밋하지 않습니다.
4. config에서 MapperScan과 JPA Repository 패키지 연결을 확인합니다. common/aop/LoggingAspect가 Controller 시작과 종료를 기록합니다. 로컬에서는 테스트 데이터만 사용하세요. 파라미터와 바인딩된 SQL이 Log4j2 로그에 보입니다.

## 실제 DB 연결

Oracle 전용 빈 스키마에 sql/oracle.sql을 적용합니다. PostgreSQL은 연결만 설정합니다. JDBC URL과 계정은 환경변수 ORACLE_URL, ORACLE_USER, ORACLE_PASSWORD, POSTGRES_URL, POSTGRES_USER, POSTGRES_PASSWORD로 설정합니다. 두 DB 모두 필요합니다.

```sh
java -jar build/libs/spring-boot-standard.jar --spring.profiles.active=real
```

real에서는 테이블 구조만 검증하고 SQL 전문 출력은 끄며 요청값은 가립니다. 인증과 회사별 접근 제어가 없으므로 로컬 전용으로 사용하세요. pCompanyCd는 검색 조건입니다. 실제 권한 검증은 별도로 필요합니다.

## 검증

./gradlew test로 PostgreSQL 데이터 분리와 Oracle 호환 모드의 등록, 목록, DB 분리, 수정, 상세, 엑셀 내용, 삭제, 입력 오류와 OpenAPI 문서 생성을 검사합니다. 실제 Oracle 및 PostgreSQL에서의 호환성은 별도로 검증해야 합니다.

## 코드 스타일

Java 소스와 테스트에는 google-java-format 1.25.2 기본 스타일을 사용합니다. 들여쓰기는 공백 두 칸이며 와일드카드 import를 사용하지 않습니다.

## 응답 규칙

업무 API의 JSON 본문은 Map 또는 List로 반환합니다. DTO는 백엔드에서 외부 API를 호출할 때만 사용합니다. MyBatis XML의 행 타입은 `resultType="map"`으로 통일합니다. 행 순서는 ORDER BY로 지정하고 JSON 객체 키 순서는 보장하지 않습니다.

- 목록은 `List<Map<String, Object>>`이며 페이징 응답 Map의 `list`에 담습니다. 첫 페이지에는 `totalCount`를 포함합니다.
- 상세는 `Map<String, Object>`이며 결과가 없으면 `{}`를 반환합니다. 목록이 비면 `list`는 `[]`입니다.
- COUNT 결과의 `total_count`는 `totalCount`로 변환합니다. 편집 응답은 사번을 담은 Map입니다.


## 조회 이름 규칙

POST 경로의 마지막 부분과 Controller, Service, Mapper, MyBatis SQL ID에 같은 이름을 씁니다. 목록은 `selectEmployeeList`, 상세는 `selectEmployeeDetail`입니다. 목록 요청에서 첫 페이지 건수는 `selectEmployeeCount`, `pType=EXCEL` 다운로드는 `selectEmployeeExcelList`를 내부 호출합니다.

## 패키지와 기본키 기준

- `com.standard.jpa` 아래에 편집 서비스, 엔티티, DB별 Repository를 둡니다.
- `com.standard.mybatis` 아래에 조회 서비스와 DB별 Mapper를 둡니다. SQL은 `src/main/resources/mybatis/mapper`에 둡니다.
- Controller, 공통 유틸리티, 데이터 소스 설정은 두 기술이 공유합니다.

| 키 생성 시점 | 엔티티 매핑 | 등록 방법 |
| --- | --- | --- |
| INSERT 시 DB 자동 채번 | `@Id`와 `@GeneratedValue(IDENTITY)` | 사원처럼 빌더에서 키를 생략하고 저장한 객체에서 읽습니다. |
| 등록 전 직접 할당한 단일키 또는 복합키 | `@EmbeddedId` | 키 컬럼만 가진 `@Embeddable` 클래스의 생성자에 값을 전달합니다. |
| 별도 시퀀스로 미리 발급한 키 | `@EmbeddedId` | 먼저 발급한 값을 키 생성자에 넣습니다. 기존 IDENTITY 컬럼에 시퀀스를 추가하지 않습니다. |

키 클래스는 Serializable을 구현하고 값 기반 equals와 hashCode를 제공합니다. 저장 후 키는 변경하지 않습니다. Repository의 두 번째 타입은 해당 키 클래스입니다. 직접 할당한 ID는 Spring Data의 save가 merge를 호출할 수 있어 등록 전용 예제는 persist를 사용합니다.

직접 할당하는 키는 엔티티 클래스에 `@Builder`를 선언하고 `.id(new 키클래스(...))`로 전달합니다. ID 클래스에는 키 컬럼만 둡니다.

- 단일키 예제 [Company](src/test/java/com/standard/jpa/entity/oracle/Company.java) · [CompanyId](src/test/java/com/standard/jpa/entity/oracle/CompanyId.java)
- 복합키 예제 [Department](src/test/java/com/standard/jpa/entity/oracle/Department.java) · [DepartmentId](src/test/java/com/standard/jpa/entity/oracle/DepartmentId.java)

[단일키와 복합키 저장 및 재조회 예제](src/test/java/com/standard/jpa/entity/oracle/EmbeddedIdTest.java)는 테스트 전용입니다. 배포용 JAR과 실제 DB 스키마에는 포함되지 않습니다.

## 업무 추가 기준

| DB | Mapper 패키지 (com.standard 하위) | XML 자동 탐색 (resources 하위) | 변수명 예시 |
| --- | --- | --- | --- |
| Oracle | mybatis.mapper.oracle | mybatis/mapper/oracle/**/*.xml | oracleEmployeeMapper |
| PostgreSQL | mybatis.mapper.postgresql | mybatis/mapper/postgresql/**/*.xml | postgreSqlDepartmentMapper |

DB마다 인터페이스와 XML을 독립적으로 작성하고 XML namespace에 해당 인터페이스의 전체 경로를 지정합니다. JPA도 jpa.entity와 jpa.repository 아래에서 oracle, postgresql로 구분합니다. PostgreSQL 검증용 Mapper는 테스트에만 포함됩니다.

MyBatis 자동 매핑 시 CamelMapWrapperFactory가 EMP_NO를 empNo로 변환합니다. 조회 결과는 일반 HashMap입니다. JDBC의 값과 타입은 변환하지 않으며 이미 camelCase인 별칭은 유지합니다. 서비스에서 EMP_NO를 추가해도 기존 empNo를 덮어쓰지 않습니다. `ExcelUtil.download(pMap, rList)`는 필수 입력인 pFileName에 .xlsx 확장자를 한 번만 붙이고 pColumns 배열 순서대로 열을 만듭니다. key는 조회 결과 키, label은 헤더입니다. type이 NUMBER일 때만 대소문자 구분 없이 숫자로 처리합니다. 그 외에는 type 생략과 null을 포함해 문자열로 처리합니다. 앞자리 0을 보존하거나 유효 숫자가 15자리를 넘으면 STRING을 사용하세요. null은 엑셀에서만 빈칸으로 표시합니다.

## 개발 로그와 오류 응답

실제 개발 DB는 dev 프로필에서 real 접속 환경변수를 그대로 사용합니다. DEV_SQL_LOG와 DEV_PARAM_LOG는 기본 false입니다. DEV_SQL_LOG=true는 바인딩된 값을 그대로 기록하므로 비식별 테스트 데이터에서만 사용하세요. AOP의 키 이름 기반 마스킹은 SQL에는 적용되지 않습니다. 새로운 민감 항목은 LoggingAspect에서 검토하세요. Log4j2 콘솔 설정은 log4j2-spring.xml에 있습니다.

필수값 누락은 기존 키 목록을 반환합니다. 잘못된 JSON 및 숫자 형식은 400, 존재하지 않는 편집 대상은 404, 예상하지 못한 오류는 500과 message를 반환합니다.
