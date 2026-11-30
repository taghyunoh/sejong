package egovframework.sejong.blood.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import egovframework.sejong.blood.model.BloodDTO;
import egovframework.sejong.doctor.model.NoticeDTO;

public interface BloodService {
	int insertToken(Map<String, Object> map);

	int insertBloodData(List<BloodDTO> bloodDataList);

	List<Map<String, Object>> getBloodUserData(String userId);

	Map<String, Object> getSyncContext(String userUuid);

	String getLastCgmDtm(String userUuid);

	int updateToken(Map<String, Object> map);

	int tokenYn(String userUuid);
	List<Map<String, Object>> getTodayBlood(String userUuid);
	Map<String, Object> getLastBloodDay(String userId);
	Map<String, Object> getTodayMealBlood(String userId);
	Map<String, Object> getTodayFastBlood(String userId);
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
	
	List<Map<String, Object>> getWeeklyBloodData(Map<String, Object> map);
	List<Map<String, Object>> getDaylyBloodData(Map<String, Object> map);
	List<Map<String, Object>> getActionBloodChart(Map<String, Object> map);
	
	List<Map<String, Object>> getPostBlood(Map<String, Object> map);
	List<Map<String, Object>> getFastingBlood(Map<String, Object> map);
	List<Map<String, Object>> drawDailyChart(Map<String, Object> map);
	List<Map<String, Object>> getWeekHoliAvg(Map<String, Object> map);
	List<Map<String, Object>> drawRangeChart(Map<String, Object> map);

	/** [2026-11-30] 이 사용자의 토큰을 발급한 i-SENS 클라이언트 번호 — '2' = 새 Client ID, 그 밖(NULL·1) = 옛 Client ID */
	String selectTokenClient(String userUuid);
	int updateTokenClient(Map<String, Object> map);
}