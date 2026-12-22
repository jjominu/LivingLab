# LivingLab · 푸드트럭 지도

**지금 이 근처에서 영업 중인 푸드트럭을 찾는 모바일 앱입니다.** 지도를 옮겨 트럭을 검색하고, 메뉴를 확인한 뒤 관심 있는 트럭을 구독할 수 있습니다. 사업자는 지도에서 영업 구역을 확인하고 영업을 시작하거나 종료합니다.

![React Native](https://img.shields.io/badge/React_Native-0.79-20232A?logo=react&logoColor=61DAFB)
![Expo](https://img.shields.io/badge/Expo_SDK-53-000020?logo=expo&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-437291)
![PostGIS](https://img.shields.io/badge/PostgreSQL-PostGIS-4169E1?logo=postgresql&logoColor=white)

[실행 화면](#실행-화면) · [주요 기여](#주요-기여) · [지도 검색 흐름](#지도-검색-흐름) · [로컬 실행](#로컬-실행) · [검증](#검증) · [원본 저장소](#원본-저장소)

| 항목 | 내용 |
| --- | --- |
| 프로젝트 | 2025년 7~8월, 3인 팀 프로젝트 ‘길맛’ |
| 수상 | 2025 RISE X UIC 경진대회 최우수상, 부산창조경제혁신센터 대표이사상 |
| 담당 | 지도 기반 트럭 검색, 영업 위치와 상태 관리, 구독 |
| 저장소 구성 | [모바일 앱](frontend)과 [서버](backend)를 함께 살펴보고 로컬에서 실행할 수 있도록 정리 |

## 실행 화면

<p align="center">
  <img src="docs/images/truck-search.png" width="32%" alt="지도 위의 푸드트럭 마커 3개와 거리가 표시된 영업 중인 트럭 목록">
  <img src="docs/images/truck-detail.png" width="32%" alt="노을 분식 트럭의 영업 상태, 소개, 메뉴와 가격, 구독하기 버튼">
  <img src="docs/images/business-signup.png" width="32%" alt="기존 사업자와 신규 창업자 중 하나를 고르는 회원가입 첫 단계">
</p>

1. **주변 트럭 검색**: 지도에 보이는 범위에서 영업 중인 트럭을 찾아 마커와 목록으로 보여 줍니다. 목록에는 현재 위치에서의 거리도 표시합니다.
2. **트럭 상세와 메뉴**: 마커에서 상세 화면을 열어 소개와 메뉴를 확인하고 트럭을 구독합니다.
3. **사업자 회원가입**: 기존 사업자와 신규 창업자를 구분해 단계별로 입력합니다.

<sub>iPhone 14 Pro에서 로컬 서버에 연결해 촬영했습니다. 트럭과 메뉴는 가상 데이터이고, 위치는 서울시청 부근으로 설정했습니다. 사업자 회원가입은 시연용 화면입니다.</sub>

## 주요 기여

팀에서 [조민우 (@jjominu)](https://github.com/jjominu)가 맡아 작업한 부분입니다. 아래 코드는 통합본으로, 커밋은 팀 저장소의 작업 기록으로 연결됩니다.

| 기능 | 구현 내용 | 관련 코드와 작업 기록 |
| --- | --- | --- |
| 트럭 찾기 | 지도 범위에 들어오는 영업 중인 트럭을 조회하고 마커와 목록에 표시했습니다. | [검색 화면](frontend/src/screens/SearchTruck.js) · [공간 쿼리](backend/src/main/java/livinglab/cse_back/food_truck/repository/FoodTruckRepository.java) · [커밋](https://github.com/wolyoung0/LivingLab_CSE_Back/commit/6c071342c1ef097304504d6a12dc79aec3b555a2) |
| 영업 위치 | 영업 구역을 지도에 표시하고 영업 시작과 종료에 맞춰 트럭의 위치와 상태를 갱신했습니다. | [영업 구역 화면](frontend/src/screens/ZoneScreen.js) · [영업 처리](backend/src/main/java/livinglab/cse_back/food_truck/service/FoodTruckService.java) · [커밋](https://github.com/wolyoung0/LivingLab_CSE_Back/commit/0058197d0b01fe2ea2f132959979312ee68fe72f) |
| 구독 | 트럭 상세 화면에서 사용자의 구독 여부를 확인하고 구독과 해지 요청을 연결했습니다. | [앱 요청 코드](frontend/src/services/subscriptionService.js) · [구독 구현](https://github.com/wolyoung0/LivingLab_CSE_Back/commit/df6ab9c7aaa7fb653a5b82eeebfbbbf63e086a52) · [해지 처리 수정](https://github.com/wolyoung0/LivingLab_CSE_Back/commit/69ec53d2e1ff32ea0ecf88df3bb4d47f5bbf5f84) |

## 지도 검색 흐름

트럭은 영업 장소가 바뀔 수 있습니다. 사업자가 영업을 시작하면 서버가 현재 위치를 저장하고, 종료하면 위치를 비우고 상태를 `CLOSED`로 변경합니다. 사용자가 **트럭 검색**을 누르면 지도에 보이는 범위와 영업 상태를 함께 확인합니다.

```mermaid
sequenceDiagram
    participant App as 모바일 앱
    participant API as Spring Boot
    participant DB as PostgreSQL + PostGIS
    App->>API: GET /api/food-trucks/operating + 지도 경계
    API->>DB: 영업 중이고 경계 안에 있는 트럭 조회
    DB-->>API: 트럭 ID, 이름, 위도, 경도, 메뉴 한 개
    API-->>App: 마커와 목록에 사용할 검색 결과
    App->>API: 선택한 트럭의 상세 정보와 메뉴 조회
```

위치는 WGS84(`SRID 4326`)의 점으로 저장합니다. [좌표 변환 코드](backend/src/main/java/livinglab/cse_back/food_truck/util/GeometryUtil.java)는 경도를 X, 위도를 Y로 넣습니다. 조회할 때는 `ST_MakeEnvelope`로 검색 영역을 만들고 `&&` 연산자로 그 안의 점을 찾습니다.

| 구성 | 기술 |
| --- | --- |
| [모바일](frontend) | React Native 0.79, Expo SDK 53, Zustand, react-native-maps, expo-location |
| [서버](backend) | Java 17, Spring Boot 3.5.4, Spring Data JPA, Hibernate Spatial, Gradle |
| 데이터베이스 | PostgreSQL, PostGIS |

## 로컬 실행

JDK 17, Node.js와 npm, PostGIS가 설치된 PostgreSQL이 필요합니다. 아래 명령은 저장소 루트에서 시작합니다. 실제 개인정보와 운영 DB는 사용하지 마세요.

### 1. 데이터베이스와 서버

새 로컬 DB에서 진행합니다. 아래 세 명령은 역할과 DB를 만들고 확장을 활성화할 수 있는 PostgreSQL 관리자 계정으로 실행합니다.

```bash
createuser --pwprompt livinglab
createdb --owner=livinglab livinglab
psql -d livinglab -c 'CREATE EXTENSION IF NOT EXISTS postgis;'
```

```bash
cd backend
# 위에서 설정한 비밀번호를 터미널에서 입력합니다. Bash 또는 zsh 기준입니다.
read -rs DB_PASSWORD
export DB_PASSWORD
DDL_AUTO=update ./gradlew bootRun
```

기본 접속 주소는 `jdbc:postgresql://localhost:5432/livinglab`, 계정은 `livinglab`입니다. 필요하면 `DB_URL`과 `DB_USER`를 지정하세요. 첫 실행에서 테이블이 만들어지면 이후에는 같은 환경에서 `./gradlew bootRun`으로 실행합니다. 기본 `DDL_AUTO` 값은 `validate`입니다.

### 2. 예시 데이터

서버가 시작되면 다른 터미널에서 다음 명령을 실행합니다. [예제 SQL](examples/demo.sql)은 서울시청 부근에 **가상의 영업 구역과 트럭, 메뉴**를 추가합니다. 계정은 생성하지 않습니다.

```bash
psql -h localhost -U livinglab -d livinglab -v ON_ERROR_STOP=1 -f examples/demo.sql
```

### 3. 모바일 앱

```bash
cd frontend
npm ci
cp .env.example .env
```

`frontend/.env`에 실행할 플랫폼의 Google Maps SDK 키를 넣고 아래에서 한 가지를 실행합니다. Android는 Android Studio와 에뮬레이터, iOS는 macOS와 Xcode가 필요합니다.

```bash
npm run android
# 또는
npm run ios
```

| 변수 | 설정 방법 |
| --- | --- |
| `GOOGLE_MAPS_ANDROID_API_KEY` · `GOOGLE_MAPS_IOS_API_KEY` | 각 플랫폼의 앱 식별자와 SDK로 사용 범위를 제한한 키를 사용합니다. 키가 네이티브 앱에 포함되므로 변경 시 네이티브 프로젝트를 다시 생성하고 빌드합니다. |
| `EXPO_PUBLIC_API_URL` | 기본값은 Android 에뮬레이터에서 `http://10.0.2.2:8080`, iOS 시뮬레이터에서 `http://localhost:8080`입니다. 실기기는 같은 네트워크에서 접근 가능한 서버 주소를 지정합니다. |
| `EXPO_PUBLIC_RECOMMENDATION_URL` | 선택 사항입니다. 별도 장소 추천 서버의 전체 요청 주소가 없으면 호출을 건너뜁니다. |

일반 사용자로 가입하고 위치 권한을 허용한 뒤 **서울시청 부근으로 지도 이동 → 트럭 검색 → 리빙랩 예시 트럭 → 구독** 순서로 확인합니다. 구독 탭에서 목록을 확인하고 해지할 수 있습니다.

## 검증

| 확인 대상 | 실행 방법 |
| --- | --- |
| 서버 빌드, Spring 컨텍스트, 가입·로그인과 비밀번호 처리 | `cd backend && ./gradlew clean build`. 테스트는 별도 H2 메모리 DB를 사용합니다. |
| Android 및 iOS 번들 | `frontend`에서 `npx expo export --platform android`와 `npx expo export --platform ios`를 각각 실행합니다. |
| 로컬 API와 공간 쿼리 | 예시 데이터와 서버를 준비한 뒤 아래 [Postman 컬렉션](examples/LivingLab.postman_collection.json)을 실행합니다. |

```bash
postman collection run examples/LivingLab.postman_collection.json --no-report-events
```

컬렉션은 `127.0.0.1:8080`에서 지도 안팎의 검색 결과, 영업 구역, 메뉴, 가입·로그인, 구독·해지를 확인합니다. 실행할 때마다 로컬 DB에 임의의 테스트 계정 한 개가 남습니다.

### 실행 범위

- 사업자 가입·승인 화면은 시연용입니다. 사업자 영업 기능은 트럭이 연결된 계정이 필요합니다. 예제 SQL은 처음 실행할 때 사업자가 한 명이면 해당 계정에 트럭을 연결합니다.
- 트럭 상세 화면의 주문 버튼은 화면만 있으며 주문 기능과 연결되어 있지 않습니다.
- 장소 추천 서버와 실제 영업 데이터는 이 저장소에 포함되지 않습니다. 일부 화면에 예시 데이터가 남아 있습니다.
- 로컬 학습용 프로젝트입니다. 사용자별 요청 권한 검증과 매출 집계 범위는 운영 환경에 맞게 보완해야 합니다.

## 원본 저장소

[LivingLab_CSE_Front](https://github.com/wolyoung0/LivingLab_CSE_Front) (`a6d4950`)와 [LivingLab_CSE_Back](https://github.com/wolyoung0/LivingLab_CSE_Back) (`69ec53d`)의 `main`을 기준으로 정리했습니다. 팀원별 개발 이력은 두 원본에 남아 있습니다.

이 통합본은 새 Git 이력으로 시작합니다. 서버 주소와 지도 키를 환경변수로 옮기고, 고정 계정을 제거하고, 새 계정의 비밀번호에 BCrypt를 적용했습니다. 앱과 서버의 요청 경로를 맞추고 로그인한 사용자 기준으로 구독 목록을 처리하도록 수정했습니다. 네이티브 프로젝트는 Expo 설정에서 생성합니다.
