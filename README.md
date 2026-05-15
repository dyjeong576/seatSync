# SeatSync

Spring Boot 3 기반 공간 예약 API 토이프로젝트입니다. 공간을 등록하고, 시간대별 예약을 생성/조회/취소하며, 같은 공간의 중복 예약은 낙관적 락으로 방지합니다.

## 기술 스택

- Java 21
- Spring Boot 3
- Spring Data JPA
- QueryDSL
- PostgreSQL
- SpringDoc Swagger
- JUnit5

## 실행 방법

환경변수 파일을 준비합니다.

```bash
cp .env.example .env
```

`.env`에서 로컬 실행 값을 조정할 수 있습니다.

| 변수 | 설명 | 기본값 |
| --- | --- | --- |
| `SERVER_PORT` | 애플리케이션 실행 포트 | `8080` |
| `POSTGRES_HOST` | PostgreSQL 호스트 | `localhost` |
| `POSTGRES_PORT` | PostgreSQL 포트 | `5432` |
| `POSTGRES_DB` | PostgreSQL 데이터베이스 이름 | `seatsync` |
| `POSTGRES_USER` | PostgreSQL 사용자 | `seatsync` |
| `POSTGRES_PASSWORD` | PostgreSQL 비밀번호 | `seatsync` |
| `JPA_DDL_AUTO` | Hibernate DDL 자동 처리 옵션 | `update` |
| `HIBERNATE_FORMAT_SQL` | Hibernate SQL 포맷 출력 여부 | `true` |

PostgreSQL 컨테이너와 애플리케이션을 실행합니다.

```bash
docker compose up -d
./gradlew bootRun
```

Swagger UI는 다음 주소에서 확인할 수 있습니다.

```text
http://localhost:8080/swagger-ui.html
```

테스트 실행:

```bash
./gradlew test
```

## API

| Method | Path | 설명 |
| --- | --- | --- |
| POST | `/api/spaces` | 공간 등록 |
| GET | `/api/spaces` | 공간 목록 조회 |
| GET | `/api/spaces/{id}` | 공간 상세 조회 |
| POST | `/api/reservations` | 예약 생성 |
| GET | `/api/reservations?spaceId=&from=&to=` | 시간대별 예약 조회 |
| DELETE | `/api/reservations/{id}` | 예약 취소 |

## ERD

```mermaid
erDiagram
    SPACE ||--o{ RESERVATION : has
    SPACE {
        bigint id PK
        varchar name
        varchar location
        int capacity
        bigint version
    }
    RESERVATION {
        bigint id PK
        bigint space_id FK
        timestamp start_at
        timestamp end_at
        varchar reserver_name
        varchar status
    }
```

## 낙관적 락으로 동시성 문제 해결

예약 생성은 하나의 트랜잭션에서 처리합니다. 먼저 `Space`를 `OPTIMISTIC_FORCE_INCREMENT` 락으로 조회해 공간의 `version` 증가를 예약하고, 같은 공간에 대해 `startAt < requestedEndAt AND endAt > requestedStartAt` 조건으로 겹치는 확정 예약이 있는지 확인합니다. 겹치는 예약이 없으면 예약을 저장합니다.

동시에 같은 공간을 예약하는 요청이 들어오면 둘 다 최초 조회 시점에는 빈 시간대로 보일 수 있습니다. 이때 같은 `Space.version`을 기준으로 트랜잭션이 진행되므로 한 요청만 커밋되고, 나머지는 낙관적 락 충돌로 실패합니다. API는 이 상황을 `409 Conflict`로 응답합니다.

## 제외한 범위

JWT 인증, 알림, 결제, 관리자 화면은 v1 범위에서 제외했습니다. 포트폴리오에서는 예약 도메인의 핵심 규칙과 동시성 제어를 작게 완성하는 데 집중했습니다.
