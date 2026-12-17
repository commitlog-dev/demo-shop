# demo-shop

## 빌드·실행
- Java 17, Maven, MySQL 8
- 테스트: `mvn -B test`
- 실행: MySQL에 `src/main/resources/schema.sql`을 적용하고, 환경 변수 `DB_PASSWORD`를 준 뒤
  `mvn spring-boot:run -Dspring-boot.run.profiles=local`
- 프런트엔드(`frontend/`)는 화면 골격만 있다.

## 계층 규칙
- Controller는 Service만 호출한다. Mapper를 직접 호출하지 않는다.
