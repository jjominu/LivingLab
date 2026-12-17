-- 전용 로컬 DB에서만 실행하세요. 실제 영업 정보가 아닌 가상 데이터입니다.
-- 사업자가 한 명이면 해당 계정에 연결하고, 없거나 여러 명이면 소유자를 비워 둡니다.
BEGIN;

INSERT INTO zones_geojson (name, address, geom, max_capacity)
SELECT '리빙랩 예시 구역', '서울시청 부근 · 가상 구역', ST_SetSRID(ST_MakePoint(126.978, 37.5665), 4326), 5
WHERE NOT EXISTS (SELECT 1 FROM zones_geojson WHERE name = '리빙랩 예시 구역');

WITH demo_truck AS (
    INSERT INTO food_trucks (name, description, owner_id, status, location, created_at)
    SELECT '리빙랩 예시 트럭', '지도와 구독 기능 확인용 가상 트럭입니다.',
           (SELECT min(id) FROM users WHERE role = 'operator' HAVING count(*) = 1),
           'operating', ST_SetSRID(ST_MakePoint(126.978, 37.5665), 4326), CURRENT_TIMESTAMP
    WHERE NOT EXISTS (SELECT 1 FROM food_trucks WHERE name = '리빙랩 예시 트럭')
    RETURNING id
)
INSERT INTO menus (food_truck_id, name, price, category, available)
SELECT id, '버섯 타코', 5000, '타코', true FROM demo_truck;

COMMIT;
