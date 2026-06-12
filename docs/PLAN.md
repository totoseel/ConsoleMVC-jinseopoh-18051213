# PoC 개발 계획서

## 개요

4개의 PoC를 각각 완전히 독립적인 Gradle 단일 프로젝트(single-project)로 구현한다.  
프로젝트 간 의존성은 없으며, 공통 라이브러리·공유 모듈을 두지 않는다.  
빌드 도구: **Gradle 9.x**, 언어: **Java 17**, 테스트: **JUnit 5**, 커버리지: **JaCoCo 100%**.

---

## PoC 1 — MVC 스켈레톤 코드 (`consolemvc`)

### 목표
Model / Controller / View 레이어의 패키지 구조와 역할 분리를 시연한다.

### 베이스 패키지
`org.example.consolemvc`

### 디렉토리 구조
```
ConsoleMVC/
├── build.gradle
├── settings.gradle
└── src/
    ├── main/java/org/example/consolemvc/
    │   ├── Main.java                     # 진입점 — 메뉴 루프
    │   ├── model/
    │   │   ├── Order.java                # 주문 도메인 객체 (orderId, sampleId, status, quantity, createdAt)
    │   │   └── OrderStatus.java          # enum: PENDING / IN_PROGRESS / COMPLETED / CANCELLED
    │   ├── repository/
    │   │   ├── OrderRepository.java      # CRUD 인터페이스
    │   │   └── InMemoryOrderRepository.java
    │   ├── view/
    │   │   ├── ConsoleView.java          # 출력 인터페이스 (showMenu/showOrders/showMessage/showError)
    │   │   └── OrderConsoleView.java     # 표준 출력 구현체
    │   └── controller/
    │       └── OrderController.java      # createOrder / listOrders / updateStatus / deleteOrder / showOrder
    └── test/java/org/example/consolemvc/
        ├── model/
        │   ├── OrderTest.java
        │   └── OrderStatusTest.java
        ├── repository/
        │   └── InMemoryOrderRepositoryTest.java
        ├── view/
        │   └── OrderConsoleViewTest.java
        ├── controller/
        │   └── OrderControllerTest.java
        └── app/
            └── AppTest.java
```

### 구현 명세

| 클래스 | 책임 |
|--------|------|
| `Order` | 불변 생성, `setStatus` / `setQuantity` 변경, null·범위 검증 |
| `OrderStatus` | `fromString(String)` — 대소문자 무관 파싱, 없으면 `IllegalArgumentException` |
| `OrderRepository` | `save`, `findById`, `findAll`, `delete` |
| `InMemoryOrderRepository` | `HashMap` 기반 메모리 저장소 |
| `ConsoleView` | `showMenu`, `showOrders`, `showOrder`, `showMessage`, `showError` |
| `OrderConsoleView` | `System.out` 출력 구현 |
| `OrderController` | 입력 검증 → Repository 호출 → View 통지 |
| `Main` | Scanner 기반 숫자 메뉴, `OrderController` 위임 |

### 구현 순서
1. `OrderStatus` enum + `fromString`
2. `Order` (검증 포함)
3. `OrderRepository` 인터페이스 + `InMemoryOrderRepository`
4. `ConsoleView` 인터페이스 + `OrderConsoleView`
5. `OrderController`
6. `Main` (메뉴 루프)
7. 테스트 작성 → JaCoCo 100% 확인

---

## PoC 2 — 데이터 영속성 처리 (`datapersistence`)

### 목표
애플리케이션 재실행 후에도 데이터가 유지되도록 JSON 파일 기반 CRUD 영속성을 시연한다.  
PoC 1의 InMemory 저장소를 파일 저장소로 교체하여 영속성 유무를 비교 시연한다.

### 베이스 패키지
`org.example.datapersistence`

### 디렉토리 구조
```
DataPersistence/
├── build.gradle
├── settings.gradle
└── src/
    ├── main/java/org/example/datapersistence/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── Order.java
    │   │   └── OrderStatus.java
    │   ├── repository/
    │   │   ├── OrderRepository.java
    │   │   ├── InMemoryOrderRepository.java   # 비교용 — 재시작 시 데이터 소멸
    │   │   └── JsonFileOrderRepository.java   # 핵심 — JSON 파일로 영속
    │   ├── view/
    │   │   ├── ConsoleView.java
    │   │   └── OrderConsoleView.java
    │   └── controller/
    │       └── OrderController.java
    └── test/java/org/example/datapersistence/
        ├── model/ ...
        ├── repository/
        │   ├── InMemoryOrderRepositoryTest.java
        │   └── JsonFileOrderRepositoryTest.java   # 임시 파일(@TempDir) 사용
        └── controller/ ...
```

### 핵심 구현: `JsonFileOrderRepository`

- **직렬화**: `Jackson ObjectMapper` (또는 표준 `javax.json`) 사용
- **저장 경로**: 생성자 파라미터로 주입 (`Path dataFilePath`)
- **원자적 쓰기**: 임시 파일 작성 후 `Files.move(ATOMIC_MOVE)` — 충돌 방지
- **CRUD 흐름**:
  ```
  load()  → List<Order> (파일 없으면 빈 리스트)
  save()  → 전체 리스트 직렬화 후 파일 덮어쓰기
  findById / findAll / delete → 메모리에서 조작 후 save()
  ```

### build.gradle 추가 의존성
```groovy
implementation 'com.fasterxml.jackson.core:jackson-databind:2.17.1'
implementation 'com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.1'
```

### 구현 순서
1. PoC 1과 동일한 모델·뷰·컨트롤러 레이어 작성 (`org.example.datapersistence` 패키지)
2. `JsonFileOrderRepository` 구현
3. `Main`에서 `JsonFileOrderRepository` 활용, 시작 시 기존 데이터 로드
4. 테스트: `@TempDir`로 격리된 파일 경로 주입, CRUD 후 파일 내용 검증

---

## PoC 3 — 데이터 모니터링 Tool (`datamonitor`)

### 목표
콘솔에서 저장된 데이터 상태를 실시간으로 조회하는 독립 CLI 도구를 구현한다.  
PoC 2가 생성한 JSON 파일을 직접 읽어 모니터링한다 (런타임 의존 없음, 파일 경로만 공유).

### 베이스 패키지
`org.example.datamonitor`

### 디렉토리 구조
```
DataMonitor/
├── build.gradle
├── settings.gradle
└── src/
    ├── main/java/org/example/datamonitor/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── OrderSnapshot.java   # 모니터링 전용 읽기 전용 레코드
    │   │   └── OrderStatus.java
    │   ├── reader/
    │   │   ├── DataReader.java              # 인터페이스: List<OrderSnapshot> read()
    │   │   └── JsonFileDataReader.java      # JSON 파일 파싱 구현체
    │   ├── stats/
    │   │   └── OrderStatistics.java         # 상태별 건수, 총 수량 집계
    │   ├── view/
    │   │   ├── MonitorView.java
    │   │   └── ConsoleMonitorView.java      # 표 형식 출력
    │   └── monitor/
    │       └── DataMonitor.java             # 폴링 루프 (WatchService 또는 sleep 간격)
    └── test/java/org/example/datamonitor/
        ├── model/ ...
        ├── reader/
        │   └── JsonFileDataReaderTest.java
        ├── stats/
        │   └── OrderStatisticsTest.java
        └── monitor/
            └── DataMonitorTest.java
```

### 핵심 기능

| 기능 | 설명 |
|------|------|
| 실시간 폴링 | `java.nio.file.WatchService`로 파일 변경 감지, 변경 시 즉시 화면 갱신 |
| 통계 출력 | 상태별(PENDING/IN_PROGRESS/COMPLETED/CANCELLED) 건수 및 총 수량 |
| 전체 목록 | orderId, sampleId, status, quantity, createdAt 테이블 출력 |
| CLI 인수 | `--file <path>` 로 모니터링할 JSON 파일 경로 지정 (기본값: `./orders.json`) |
| 종료 | `Ctrl+C` 또는 `q` 입력 |

### 구현 순서
1. `OrderSnapshot` 레코드 + `OrderStatus` enum
2. `JsonFileDataReader` (Jackson, `@TempDir` 테스트)
3. `OrderStatistics` (집계 로직 단위 테스트)
4. `ConsoleMonitorView` (테이블 출력)
5. `DataMonitor` (WatchService 폴링 루프)
6. `Main` (CLI 인수 파싱)

---

## PoC 4 — Dummy 데이터 생성 Tool (`dummydatagenerator`)

### 목표
테스트용 더미 주문 데이터를 생성하여 PoC 2가 읽는 JSON 파일에 직접 추가한다.  
PoC 2·3과의 연결은 파일 경로만을 통한 느슨한 결합이며, 코드 의존성은 없다.

### 베이스 패키지
`org.example.dummydatagenerator`

### 디렉토리 구조
```
DummyDataGenerator/
├── build.gradle
├── settings.gradle
└── src/
    ├── main/java/org/example/dummydatagenerator/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── Order.java
    │   │   └── OrderStatus.java
    │   ├── generator/
    │   │   ├── DummyDataGenerator.java      # 인터페이스: List<Order> generate(int count)
    │   │   └── RandomOrderGenerator.java    # 랜덤 orderId/sampleId/status/quantity 생성
    │   ├── writer/
    │   │   ├── DataWriter.java              # 인터페이스: void write(List<Order> orders)
    │   │   └── JsonFileDataWriter.java      # 기존 파일에 append 또는 merge 후 저장
    │   └── view/
    │       ├── GeneratorView.java
    │       └── ConsoleGeneratorView.java
    └── test/java/org/example/dummydatagenerator/
        ├── model/ ...
        ├── generator/
        │   └── RandomOrderGeneratorTest.java
        └── writer/
            └── JsonFileDataWriterTest.java
```

### 핵심 기능

| 기능 | 설명 |
|------|------|
| 랜덤 생성 | orderId: `ORD-{UUID 앞 8자리}`, sampleId: `SMP-{A~Z}{1~99}`, status: 랜덤, quantity: 1~1000 |
| 중복 방지 | 기존 파일 로드 후 orderId 중복 체크, 충돌 시 재생성 |
| 파일 병합 저장 | 기존 데이터 + 신규 데이터를 합쳐서 원자적 쓰기 |
| CLI 인수 | `--count <n>` (기본값: 10), `--file <path>` (기본값: `./orders.json`) |
| 시드 고정 | `--seed <long>` 옵션으로 재현 가능한 데이터 생성 |

### 구현 순서
1. `Order` + `OrderStatus` (독립 모델, PoC 2와 동일한 JSON 구조 유지)
2. `RandomOrderGenerator` (단위 테스트: count 수만큼 생성, orderId 고유성)
3. `JsonFileDataWriter` (merge + 원자적 쓰기, `@TempDir` 테스트)
4. `ConsoleGeneratorView`
5. `Main` (CLI 인수 파싱 후 generate → write → view 출력)

---

## 공통 규칙

| 항목 | 결정 |
|------|------|
| Java 버전 | 17 |
| 빌드 도구 | Gradle 9.x (single-project, `settings.gradle`에 `rootProject.name` 명시) |
| 테스트 프레임워크 | JUnit 5 (`junit-bom:5.10.2`) |
| 커버리지 | JaCoCo — `Main` 클래스 제외, 나머지 **100%** |
| JSON 라이브러리 | Jackson 2.17.x (`jackson-databind` + `jackson-datatype-jsr310`) — PoC 2·3·4 |
| 프로젝트 간 의존성 | **없음** — 각 PoC는 독립 실행 가능한 단일 JAR |
| 파일 공유 | PoC 2·3·4는 동일 경로의 `orders.json`을 약속으로 연결 (코드 의존 아님) |
| 패키지 루트 | `org.example.<pocname>` |

---

## 구현 우선순위

```
1. PoC 1 (MVC 스켈레톤)     — 나머지 PoC의 설계 기준
2. PoC 2 (데이터 영속성)    — JSON 파일 구조 확정
3. PoC 4 (더미 데이터 생성) — PoC 3 테스트에 필요한 데이터 공급
4. PoC 3 (데이터 모니터링)  — 완성된 데이터로 모니터링 검증
```
