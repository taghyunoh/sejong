package egovframework.sejong.blood.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.sejong.blood.model.BloodDTO;
import egovframework.sejong.doctor.model.NoticeDTO;


@Mapper("BloodMapper")
public interface BloodMapper {
	int insertToken(Map<String, Object> map);

	int insertBloodData(List<BloodDTO> bloodDataList);

	List<Map<String, Object>> getBloodUserData(String userId);
	
	/** 환자별 i-Sens 토큰 + 마지막 CGM_DTM 조회 (동기화 시 사용) */
	Map<String, Object> getSyncContext(String userUuid);

	/** 환자별 마지막 CGM_DTM 조회 (없으면 NULL) */
	String getLastCgmDtm(String userUuid);

	/** refresh_token 만 갱신 (insertToken 의 ON DUPLICATE KEY UPDATE 와 동일 효과) */
	int updateToken(Map<String, Object> map);

	/** 환자별 i-Sens 토큰 존재 여부 */
	int tokenYn(String userUuid);

	/** 오늘 최근 혈당 2건 */
	List<Map<String, Object>> getTodayBlood(String userUuid);

	/** 가장 최근 측정일 1건(일평균) — 최근 1주일에 데이터가 없을 때 좌측 표시용 */
	Map<String, Object> getLastBloodDay(String userId);

	/** 오늘 식후 평균 혈당 */
	Map<String, Object> getTodayMealBlood(String userId);

	/** 오늘 공복 평균 혈당 (새벽 03:00~06:00) */
	Map<String, Object> getTodayFastBlood(String userId);

	/** 오늘 전체 평균 혈당 (식사 없을 때 식후평균 대체용) */
	Map<String, Object> getTodayAvgBlood(String userId);

	List<Map<String, Object>> showBloodData(Map<String, Object> map);

	String getAvgFastingBlood(Map<String, Object> map);

	List<Map<String, Object>> getBloodChartData(Map<String, Object> map);
	List<Map<String, Object>> drawOneMealChart(Map<String, Object> map);

	Map<String, Object> drawBloodBarChart(Map<String, Object> map);

	Map<String, Object> calcBlood(Map<String, Object> map);

	Map<String, Object> mealAvg(Map<String, Object> map);
	
	Map<String, Object> foodAvg(Map<String, Object> map);
	
	List<Map<String, Object>> getBloodChartDataMulti(Map<String, Object> map);
	List<Map<String, Object>> getActionBloodChart(Map<String, Object> map);
	List<Map<String, Object>> getWeeklyBloodData(Map<String, Object> map);
	List<Map<String, Object>> getDaylyBloodData(Map<String, Object> map);
	List<Map<String, Object>> getPostBlood(Map<String, Object> map);
	List<Map<String, Object>> getFastingBlood(Map<String, Object> map);
	List<Map<String, Object>> drawDailyChart(Map<String, Object> map);
	List<Map<String, Object>> getWeekHoliAvg(Map<String, Object> map);
	List<Map<String, Object>> drawRangeChart(Map<String, Object> map);

	/** [2026-11-30] 이 사용자의 토큰을 발급한 i-SENS 클라이언트 번호 — '2' = 새 Client ID, 그 밖(NULL·1) = 옛 Client ID */
	String selectTokenClient(String userUuid);
	int updateTokenClient(Map<String, Object> map);
}