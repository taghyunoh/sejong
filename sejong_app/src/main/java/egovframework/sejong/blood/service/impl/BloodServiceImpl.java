package egovframework.sejong.blood.service.impl;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.sejong.blood.mapper.BloodMapper;
import egovframework.sejong.blood.model.BloodDTO;
import egovframework.sejong.blood.service.BloodService;


@Service("BloodService")
public class BloodServiceImpl implements BloodService {
	@Resource(name = "BloodMapper")
	private BloodMapper bloodMapper;

	@Override
	public int insertToken(Map<String, Object> map) {
		return bloodMapper.insertToken(map);
	}

	@Override
	public int insertBloodData(List<BloodDTO> bloodDataList) {
		System.out.println("blood IMPL");
		System.out.println(bloodDataList.toString());
		// [2026-12-11] 미래 시각 측정값은 저장하지 않는다 — 빈 목록이면 INSERT 를 만들지 않는다(foreach 가 비면 SQL 문법 오류)
		List<BloodDTO> ok = dropFuture(bloodDataList);
		if (ok.isEmpty()) return 0;
		return bloodMapper.insertBloodData(ok);
	}

	/* ★[2026-12-11] 측정 시각이 「지금 + 10분」보다 늦은 자료는 버린다.
	 *  사례 : 김동근(e42e9c82) — 케어센스 앱 재설치 직후 측정 1건(센서 순번 559)이 i-SENS 에서 +9시간(11:52 → 20:52)으로 한 번 더 내려와
	 *         홈 「현재혈당」이 미래 값(오후 08:52)을 보여 줬다. 측정은 미래에 있을 수 없으므로 시각이 틀린 자료다.
	 *  기준 시계 = 한국시간. 저장 SQL(insertBloodData)이 event_at 의 '+' 앞 벽시계 시각을 그대로 CGM_DTM 에 넣으므로 같은 방식으로 읽어 비교한다.
	 *  10분 여유 = 폰·센서·서버 시계 차이(측정 간격 5분). 시각을 못 읽는 자료는 종전대로 둔다(버리지 않는다). */
	private static final long FUTURE_SLACK_MIN = 10;

	static List<BloodDTO> dropFuture(List<BloodDTO> list) {
		List<BloodDTO> out = new java.util.ArrayList<>();
		if (list == null) return out;
		java.time.LocalDateTime limit = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Seoul")).plusMinutes(FUTURE_SLACK_MIN);
		int dropped = 0;
		for (BloodDTO d : list) {
			java.time.LocalDateTime t = eventLocal(d.getEventAt());
			if (t != null && t.isAfter(limit)) { dropped++; System.out.println("[blood] 미래 시각 측정값 제외: " + d.getEventAt() + " seq=" + d.getSeqNumber()); continue; }
			out.add(d);
		}
		if (dropped > 0) System.out.println("[blood] 미래 시각 " + dropped + "건 제외 / " + list.size() + "건 중");
		return out;
	}

	/** "2026-12-11T11:52:36+09:00" → 2026-12-11T11:52:36 (저장 SQL 과 같은 규칙 : '+' 앞, 끝의 Z 제거). 못 읽으면 null. */
	static java.time.LocalDateTime eventLocal(String s) {
		if (s == null) return null;
		String v = s.trim();
		int p = v.indexOf('+');
		if (p > 0) v = v.substring(0, p);
		if (v.endsWith("Z")) v = v.substring(0, v.length() - 1);
		if (v.length() > 19) v = v.substring(0, 19);
		try { return java.time.LocalDateTime.parse(v); } catch (Exception e) { return null; }
	}

	@Override
	public List<Map<String, Object>> getBloodUserData(String userId) {
		return bloodMapper.getBloodUserData(userId);
	}

	@Override
	public List<Map<String, Object>> showBloodData(Map<String, Object> map) {
		return bloodMapper.showBloodData(map);
	}

	@Override
	public Map<String, Object> getAvgFastingBlood(Map<String, Object> map) {
		return bloodMapper.getAvgFastingBlood(map);
	}

	@Override
	public List<Map<String, Object>> getBloodChartData(Map<String, Object> map) {
		return bloodMapper.getBloodChartData(map);
	}

	@Override
	public String getLastBloodDate(Map<String, Object> map) {
		return bloodMapper.getLastBloodDate(map);
	}

	@Override
	public Map<String, Object> drawBloodBarChart(Map<String, Object> map) {
		return bloodMapper.drawBloodBarChart(map);
	}

	@Override
	public Map<String, Object> BloodLowHigh(Map<String, Object> map) {
		return bloodMapper.BloodLowHigh(map);
	}
	
	@Override
	public Map<String, Object> calcBlood(Map<String, Object> map) {
		return bloodMapper.calcBlood(map);
	}

	@Override
	public Map<String, Object> mealAvg(Map<String, Object> map) {
		return bloodMapper.mealAvg(map);
	}

	@Override
	public int tokenYn(String userUuid) {
		return bloodMapper.tokenYn(userUuid);
	}

	@Override
	public String refreshToken(String userUuid) {
		return bloodMapper.refreshToken(userUuid);
	}

	@Override
	public List<Map<String, Object>> getTodayBlood(String userUuid) {
		return bloodMapper.getTodayBlood(userUuid);
	}

	@Override
	public Map<String, Object> getTodayFastingBlood(String userUuid) {
		return bloodMapper.getTodayFastingBlood(userUuid);
	}

	@Override
	public Map<String, Object> getTodayMealBlood(String userUuid) {
		return bloodMapper.getTodayMealBlood(userUuid);
	}

	@Override
	public Map<String, Object> getBMI(String userUuid) {
		return bloodMapper.getBMI(userUuid);
	}

	@Override
	public int deleteToken(String userUuid) {
		return bloodMapper.deleteToken(userUuid);
	}

	@Override
	public Map<String, Object> analysisBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.analysisBlood(map);
	}

	@Override
	public Map<String, Object> analfastingBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.analfastingBlood(map);
	}

	@Override
	public Map<String, Object> analpostBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.analpostBlood(map);
	}

	@Override
	public List<Map<String, Object>> analexerBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.analexerBlood(map);
	}

	@Override
	public List<Map<String, Object>> analfoodBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.analfoodBlood(map);
	}

	@Override
	public List<Map<String, Object>> today_foodBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.today_foodBlood(map);
	}

	@Override
	public List<Map<String, Object>> today_foodBlood_max(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.today_foodBlood_max(map);
	}

	@Override
	public List<Map<String, Object>> today_exerBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.today_exerBlood(map);
	}

	@Override
	public List<Map<String, Object>> today_exerBlood_max(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.today_exerBlood_max(map);
	}

	@Override
	public Map<String, Object> avgBlood(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.avgBlood(map);
	}

	@Override
	public List<Map<String, Object>>  avgBloodlowhight(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.avgBloodlowhight(map);
	}

	@Override
	public Map<String, Object> getAvgFasting(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.getAvgFasting(map);
	}

	@Override
	public List<Map<String, Object>> foodBlood_max(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.foodBlood_max(map);
	}

	@Override
	public List<Map<String, Object>> exerBlood_max(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return bloodMapper.exerBlood_max(map);
	}

	@Override
	public Map<String, Object> showBloodAvgData(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return  bloodMapper.showBloodAvgData(map);
	}

	@Override
	public Map<String, Object> showBloodHighLow(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return  bloodMapper.showBloodHighLow(map);
	}


	

	@Override
	public String selectTokenClient(String userUuid) {
		return bloodMapper.selectTokenClient(userUuid);
	}

	@Override
	public int updateTokenClient(Map<String, Object> map) {
		return bloodMapper.updateTokenClient(map);
	}
}