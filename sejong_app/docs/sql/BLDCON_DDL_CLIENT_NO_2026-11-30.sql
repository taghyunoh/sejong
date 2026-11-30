-- 2026-11-30 i-SENS 클라이언트 구분 칸 — T_BLDCON_MST.CLIENT_NO
--   · 옛 Client ID(6e40317a…)는 등록 계정을 알 수 없어 Callback 주소를 고칠 수 없다 → 신규 연동·재연동이 INVALID_REDIRECT_URI 로 막힘.
--   · 새 애플리케이션(allCare, Client ID 2bec9028…)을 등록해 「새로 연동하는 사람」만 그쪽으로 받는다.
--   · 토큰 갱신은 그 토큰을 발급한 클라이언트로만 된다 → 사용자마다 어느 쪽인지 이 칸에 적는다.
--       NULL · '1' = 옛 Client ID (기존 109명 — 아무것도 바꾸지 않는다)
--       '2'        = 새 Client ID (배포 뒤 새로 연동·재연동한 사용자. 앱이 연동 직후 적는다)
--   · sejong_app · sejong-web 이 같은 표를 쓴다. ★WAR 배포보다 이 DDL 을 먼저 돌릴 것.
--     (칸이 없어도 앱은 죽지 않고 옛 클라이언트로 동작하지만, 새로 연동한 사람의 토큰이 6시간 뒤 갱신되지 않는다.)
--   · 다시 돌려도 안전(없을 때만 ADD). 기존 행의 값은 건드리지 않는다.
SET @db = DATABASE();
SET @s = (SELECT IF(COUNT(*)=0,
            'ALTER TABLE T_BLDCON_MST ADD COLUMN CLIENT_NO CHAR(1) NULL COMMENT ''i-SENS 클라이언트 구분 (NULL·1=옛 Client ID, 2=새 Client ID)'' AFTER TOKEN_YN',
            'SELECT 1')
            FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='T_BLDCON_MST' AND COLUMN_NAME='CLIENT_NO');
PREPARE p FROM @s; EXECUTE p; DEALLOCATE PREPARE p;

-- 확인 : 칸이 생겼는지 + 지금은 전원 옛 클라이언트(NULL)
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='T_BLDCON_MST' AND COLUMN_NAME='CLIENT_NO';
SELECT IFNULL(CLIENT_NO,'(옛 것)') client_no, COUNT(*) users FROM T_BLDCON_MST GROUP BY CLIENT_NO;
