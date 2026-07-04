# Spring AI 항공편 조회 서비스

Spring AI를 활용하여 국내 항공편을 조회하는 실습 프로젝트입니다.  
자연어로 항공편을 검색하는 **Tool Calling** 방식과 **A2A(Agent-to-Agent) 오케스트레이션** 방식을 모두 구현합니다.

---

## 기술 스택

| 항목 | 내용 |
|------|------|
| Java | 21 |
| Spring Boot | 4.0.6 |
| Spring AI | 1.1.7 |
| LLM (로컬) | Ollama — qwen2.5:latest |
| LLM (클라우드) | Google Gemini 2.5 Flash |
| 외부 API | 공공데이터포털 국내항공운항정보 API |
| 빌드 도구 | Maven (Maven Wrapper 포함) |
| 프론트엔드 | Thymeleaf + Vanilla JS |
| 모니터링 | JaCoCo, SonarQube |

---

## 프로젝트 구조

```
src/main/java/com/nhnacademy/springaiflyschedulepractice/
├── agent/                      # A2A 에이전트 (단일 책임 컴포넌트)
│   ├── AirlineIdAgent          # 항공사명 -> 항공사 ID 변환 (인메모리 캐싱)
│   ├── AirportCodeAgent        # 공항명 -> 공항 코드 변환 (인메모리 캐싱)
│   ├── DateParserAgent         # 날짜 표현 -> API 요청 형식(yyyyMMdd) 변환
│   ├── FlightSearchAgent       # 에이전트들을 조합해 항공편 검색 후 항공사별 그룹핑
│   ├── GroupingAgent           # 항공편 목록 -> 항공사별 / 시간대별 그룹핑
│   ├── PriceFilterAgent        # 가격 조건(최소/최대/범위) 필터링
│   └── TimeFilterAgent         # 시간 조건(이후/이전) 필터링
├── aspect/                     # AOP 관점
│   ├── ElapsedTimeAspect       # ChatService 메서드 전체 실행 시간 측정
│   └── ToolCallMonitoringAspect# @Tool 메서드 호출 전후 전체 흐름 제어
├── callback/                   # Tool Calling 단계별 콜백
│   ├── CachingCallback         # Tool 결과 TTL 캐싱 (1시간 기본값)
│   ├── ErrorHandlingCallback   # Tool 실행 예외 처리 및 LLM 친화적 에러 반환
│   ├── LoggingCallback         # Tool 호출 전후 상세 로깅
│   └── ResultFilteringCallback # Tool 결과 크기 제한 (100개 초과 시 50개로 자름)
├── config/                     # Spring 설정
│   ├── CacheProperties         # 캐시 TTL 설정값 바인딩
│   ├── ChatClientConfig        # ChatClient Bean 구성 (Tool/Memory/Advisor 등록)
│   ├── DataGoKrApiProperties   # 공공데이터 API 설정값 바인딩
│   └── RestClientConfig        # RestClient Bean 구성
├── controller/
│   ├── ChatController          # GET /api/chat/ollama, /api/chat/gemini (Tool Calling)
│   ├── FlightSearchController  # POST /api/flight-search/search (폼 기반 직접 검색)
│   ├── IndexController         # GET / (메인 페이지)
│   └── NaturalLanguageSearchController # POST /api/nl-search/search (자연어 오케스트레이션)
├── dto/                        # 요청/응답 DTO (Java Record)
├── exception/                  # 커스텀 예외
├── handler/
│   └── GlobalExceptionHandler  # @RestControllerAdvice 전역 예외 처리
├── monitor/
│   └── PerformanceMonitor      # Tool 별 호출 횟수/실행 시간 통계
├── orchestration/
│   ├── MultiAgentOrchestrator  # 에이전트 조율 (검색 → 시간 필터 → 가격 필터)
│   └── NaturalLanguageOrchestrationService # 자연어 파싱 후 오케스트레이터에 위임
├── service/
│   ├── ApiClientService        # 공공데이터 API RestClient 호출
│   ├── ChatService             # ChatClient 래핑 (Ollama / Gemini)
│   └── LlmAnalysisService      # LLM을 파라미터 추출기로만 사용 (순수 ChatClient)
└── tool/                       # Spring AI @Tool (LLM이 직접 호출)
    ├── AirlineInfoTool         # 항공사 목록 조회, 항공사 ID 조회
    ├── AirportInfoTool         # 공항 목록 조회, 공항 코드 조회
    ├── CalculatorTool          # 덧셈/곱셈 계산 (Tool Calling 예제)
    ├── DateTimeTool            # 상대적 날짜 변환 (Tool Calling 예제)
    └── FlightSearchTool        # 항공편 검색 + 시간/가격 필터 (Tool Calling 핵심)
```

---

## 핵심 아키텍처: 두 가지 검색 방식

### 1. Tool Calling 방식 (`GET /api/chat/{model}`)

LLM이 자연어 질문을 이해하고 **직접** `@Tool` 어노테이션이 붙은 Java 메서드를 호출합니다.

```
사용자 질문
    │
    ▼
ChatController
    │
    ▼
ChatService (ollamaChatClient / geminiChatClient)
    │   └─ Tool + Memory + Advisor 등록됨
    ▼
LLM (Ollama / Gemini)
    │   LLM이 질문을 분석해서 스스로 Tool 호출 결정
    ▼
@Tool 메서드 실행 (FlightSearchTool, AirportInfoTool 등)
    │   └─ ToolCallMonitoringAspect가 자동으로 감싸줌
    │       ├─ CachingCallback: 캐시 히트 시 재실행 생략
    │       ├─ LoggingCallback: 호출 전후 로깅
    │       ├─ ResultFilteringCallback: 결과 크기 제한
    │       └─ ErrorHandlingCallback: 예외 → LLM 친화적 메시지 변환
    ▼
LLM이 Tool 결과를 바탕으로 자연어 응답 생성
    │
    ▼
ChatResponse (conversationId + answer)
```

대화 기억(`MessageChatMemoryAdvisor`)이 활성화되어 있어, 같은 `conversationId`로 요청하면 이전 맥락을 유지합니다.

---

### 2. A2A 오케스트레이션 방식 (`POST /api/nl-search/search`)

LLM은 **파라미터 추출기**로만 쓰이고, Java 코드가 에이전트들을 직접 조율합니다.

```
사용자 자연어 메시지
    │
    ▼
NaturalLanguageSearchController
    │
    ▼
NaturalLanguageOrchestrationService
    │
    ├─► LlmAnalysisService (순수 ChatClient — Tool 없음)
    │       LLM에게 "이 문장에서 JSON으로 파라미터만 추출해줘" 요청
    │       → FlightSearchRequest { departure, arrival, date, ... }
    │
    └─► MultiAgentOrchestrator
            │
            ├─► FlightSearchAgent
            │       ├─ DateParserAgent: "내일" → "20260705"
            │       ├─ AirportCodeAgent: "광주" → "NAARKJJ"
            │       └─ ApiClientService → 공공데이터 API 호출
            │           └─ GroupingAgent: 항공사별 그룹핑
            │
            ├─► TimeFilterAgent (afterTime / beforeTime 있을 때만)
            │
            └─► PriceFilterAgent (minPrice / maxPrice 있을 때만)
                    │
                    ▼
            FlightSearchResponse (항공사별 그룹핑된 항공편 목록)
```

---

### 3. 폼 기반 직접 검색 (`POST /api/flight-search/search`)

LLM 없이 사용자가 직접 파라미터를 입력하여 검색합니다. `MultiAgentOrchestrator`를 동일하게 사용합니다.

---

## 환경 변수 설정

프로젝트 루트에 `.env` 파일을 생성하고 아래 키를 설정합니다.  
(`me.paulschwarz:springboot4-dotenv` 라이브러리가 자동으로 읽어 Spring 환경에 주입합니다.)

```
GEMINI_API_KEY=<Google AI Studio에서 발급받은 키>
DATA_GO_KR_SERVICE_KEY=<공공데이터포털에서 발급받은 키>
```

> 공공데이터 API: [국내항공운항정보서비스](https://www.data.go.kr/data/15043414/openapi.do)

---

## 실행 방법

```bash
# Ollama 서버가 http://ollama.java21.net 에서 실행 중이어야 합니다 (application.yaml 참고)
./mvnw spring-boot:run
```

서버 기동 후 http://localhost:8080 에서 UI를 사용할 수 있습니다.

---

## API 엔드포인트

### Tool Calling 채팅

```
GET /api/chat/ollama?question={질문}&conversationId={선택}
GET /api/chat/gemini?question={질문}&conversationId={선택}
```

응답:
```json
{
  "conversationId": "uuid",
  "answer": "내일 광주→제주 항공편은 다음과 같습니다..."
}
```

---

### 자연어 오케스트레이션 검색

```
POST /api/nl-search/search
Content-Type: application/json

{
  "message": "내일 오후 2시 이후 광주에서 제주로 가는 5만원 이하 항공편 알려줘",
  "model": "ollama"
}
```

`model` 필드는 `"ollama"` 또는 `"gemini"` (기본값: `"ollama"`)

---

### 폼 기반 직접 검색

```
POST /api/flight-search/search
Content-Type: application/json

{
  "departure": "광주",
  "arrival": "제주",
  "date": "내일",
  "afterTime": "14:00",
  "beforeTime": null,
  "minPrice": null,
  "maxPrice": 50000
}
```

공통 응답 형식:
```json
{
  "success": true,
  "message": "검색완료",
  "data": {
    "아시아나항공": [ { "flightId": "OZ8141", "economyCharge": 45000, ... } ],
    "제주항공":     [ { "flightId": "7C101",  "economyCharge": 38000, ... } ]
  }
}
```

---

## AOP 구조

| Aspect | 포인트컷 | 역할 |
|--------|----------|------|
| `ToolCallMonitoringAspect` | `@Tool` 어노테이션 메서드 | 캐싱 → 로깅 → 실행 → 필터링 → 에러처리 → 성능통계 |
| `ElapsedTimeAspect` | `ChatService.*` | LLM 전체 호출 시간 측정 (StopWatch) |

---

## Tool Calling 콜백 파이프라인

`ToolCallMonitoringAspect`가 `@Tool` 메서드를 감싸며 아래 순서로 콜백을 호출합니다.

```
@Tool 메서드 호출 시
    1. CachingCallback.getCacheResult()  → 캐시 히트 시 즉시 반환
    2. LoggingCallback.beforeToolCall()  → 호출 파라미터 로깅
    3. 실제 메서드 실행 (joinPoint.proceed())
    4. ResultFilteringCallback.afterToolCall()  → 결과 100개 초과 시 50개로 자름
    [예외 발생 시] ErrorHandlingCallback.handleToolError()
    finally:
    5. LoggingCallback.afterToolCall()   → 실행 시간/결과 로깅
    6. CachingCallback.afterToolCall()   → 결과를 TTL 캐시에 저장
    7. PerformanceMonitor.recordToolCall()  → 호출 횟수/시간 통계 누적
```

---

## 설정 값 (application.yaml)

| 키 | 기본값 | 설명 |
|----|--------|------|
| `spring.ai.ollama.chat.options.model` | `qwen2.5:latest` | Ollama 모델 |
| `spring.ai.ollama.chat.options.temperature` | `0.0` | 응답 일관성 (결정적) |
| `spring.ai.google.genai.chat.options.model` | `gemini-2.5-flash` | Gemini 모델 |
| `cache.ttl-ms` | `3600000` | Tool 결과 캐시 TTL (1시간) |
| `server.port` | `8080` | 서버 포트 |

---

## 테스트

```bash
./mvnw test
```

JaCoCo를 통한 커버리지 리포트는 `mvn package` 후 `target/site/jacoco/index.html` 에서 확인할 수 있습니다.

테스트 대상: Controller, Service, Agent, Callback, Aspect, Orchestration, Monitor 전 레이어 포함