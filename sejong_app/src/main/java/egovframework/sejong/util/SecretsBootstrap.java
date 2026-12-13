package egovframework.sejong.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;

/**
 * [2026-12-13] 비밀값을 설정 파일에서 빼고 「서버 환경변수」에서 읽게 하면서 생긴 기동 점검기.
 *
 *  배경: 구글 OAuth 비밀번호 등이 공개 저장소에 평문으로 올라가 있었다(Google Cloud 경고 메일 2026-11-30).
 *        → application.properties · globals.properties · context-datasource.xml 은 이제 값 대신
 *          ${환경변수이름:} 만 적는다. 실제 값은 저장소 어디에도 없다.
 *
 *  하는 일 두 가지 (web.xml 의 globalInitializerClasses 로 루트·서블릿 컨텍스트 양쪽에서 불린다)
 *   1) 로컬 개발 PC 용 값 파일을 읽어 스프링 Environment 맨 뒤에 싣는다.
 *        위치 = <내 계정 폴더>/.sejong/secrets.properties   (환경변수·-D 로 SEJONG_SECRETS_FILE 을 주면 그 경로)
 *        ★저장소 밖이라 git 에도 WAR 에도 들어가지 않는다. 운영 서버에는 이 파일이 없는 것이 정상이다.
 *        우선순위 = -D 옵션 > OS 환경변수 > 이 파일   (맨 뒤에 싣기 때문 — 서버 환경변수가 언제나 이긴다)
 *   2) 필요한 이름이 비어 있으면 「어느 환경변수가 비었는지」를 ERROR 로 찍는다. 값은 절대 찍지 않는다.
 *        ${이름:} 은 비어 있어도 기동은 되므로(챗봇 「LLM 미설정」처럼 조용히 죽는다) 여기서 크게 알린다.
 *
 *  ⚠새 비밀값을 추가할 때: 설정 파일엔 ${새이름:} 만 적고, 아래 REQUIRED 에 한 줄 추가할 것.
 *  ⚠sejong-web 에도 같은 이름의 클래스가 있다(목록만 다르다) — 방식을 바꾸면 둘 다 고칠 것.
 */
public class SecretsBootstrap implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	private static final Logger log = LoggerFactory.getLogger(SecretsBootstrap.class);

	/** Environment 에 싣는 이름(중복 등록 방지용) */
	private static final String SOURCE_NAME = "sejongLocalSecrets";

	/** 값 파일 경로를 바꾸고 싶을 때 쓰는 이름(-D 또는 환경변수). 보통은 안 쓴다 */
	private static final String FILE_OVERRIDE = "SEJONG_SECRETS_FILE";

	/** { 환경변수 이름, 비었을 때 생기는 일 } — 이 앱(sejong_app)이 쓰는 것만 */
	private static final String[][] REQUIRED = {
		{ "SEJONG_DB_URL",        "DB 접속 불가 — 로그인·조회·저장 전부 안 됩니다" },
		{ "SEJONG_DB_USERNAME",   "DB 접속 불가 — 로그인·조회·저장 전부 안 됩니다" },
		{ "SEJONG_DB_PASSWORD",   "DB 접속 불가 — 로그인·조회·저장 전부 안 됩니다" },
		{ "ISENS_CLIENT_SECRET",  "i-SENS(케어센스) 혈당 연동·토큰 갱신이 실패합니다" },
		{ "GABIA_SMS_API_KEY",    "가비아 문자(인증번호) 발송이 실패합니다" },
		{ "NCP_ACCESS_KEY",       "NCP 문자 발송이 실패합니다(현재 발송은 가비아 — NCP 를 안 쓰면 무시해도 됩니다)" },
		{ "NCP_SECRET_KEY",       "NCP 문자 발송이 실패합니다(현재 발송은 가비아 — NCP 를 안 쓰면 무시해도 됩니다)" },
		{ "GOOGLE_CLIENT_SECRET", "구글 로그인(callback.do)이 실패합니다" },
		{ "GEMINI_API_KEY",       "AI 챗봇이 「LLM 미설정」으로 안내문구만 냅니다" },
	};

	/** 루트·서블릿 두 번 불리므로 점검 결과는 한 번만 찍는다 */
	private static final AtomicBoolean REPORTED = new AtomicBoolean(false);

	@Override
	public void initialize(ConfigurableApplicationContext ctx) {
		ConfigurableEnvironment env = ctx.getEnvironment();
		File file = localFile(env);
		boolean loaded = false;
		String loadError = null;
		if (env.getPropertySources().contains(SOURCE_NAME)) {
			loaded = true;
		} else if (file.isFile()) {
			Properties p = new Properties();
			try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
				p.load(r);
				env.getPropertySources().addLast(new PropertiesPropertySource(SOURCE_NAME, p));
				loaded = true;
			} catch (Exception e) {
				loadError = e.getClass().getSimpleName() + ": " + e.getMessage();
			}
		}
		if (REPORTED.compareAndSet(false, true)) {
			report(env, file, loaded, loadError);
		}
	}

	private static File localFile(ConfigurableEnvironment env) {
		String over = null;
		try { over = env.getProperty(FILE_OVERRIDE); } catch (Exception ignore) { /* 아래 기본 경로 사용 */ }
		if (over != null && !over.trim().isEmpty()) return new File(over.trim());
		return new File(new File(System.getProperty("user.home", "."), ".sejong"), "secrets.properties");
	}

	private static void report(ConfigurableEnvironment env, File file, boolean loaded, String loadError) {
		List<String> missing = new ArrayList<String>();
		for (String[] r : REQUIRED) {
			String v = null;
			try { v = env.getProperty(r[0]); } catch (Exception ignore) { /* 못 읽으면 빈 것으로 본다 */ }
			if (v == null || v.trim().isEmpty()) {
				missing.add(r[0]);
				log.error("[비밀값 누락] 환경변수 {} 가 비어 있습니다 → {}", r[0], r[1]);
			}
		}
		String where = loaded ? "로컬 값 파일 사용: " + file.getAbsolutePath()
		                      : "로컬 값 파일 없음(" + file.getAbsolutePath() + ") — 서버 환경변수만 사용";
		if (loadError != null) {
			log.error("[비밀값 점검] 로컬 값 파일을 읽지 못했습니다: {} ({})", file.getAbsolutePath(), loadError);
		}
		if (missing.isEmpty()) {
			log.info("[비밀값 점검] 필요한 {}개가 모두 들어 있습니다. ({})", REQUIRED.length, where);
		} else {
			log.error("[비밀값 누락] {}개 중 {}개가 비었습니다: {}  ({})", REQUIRED.length, missing.size(), missing, where);
			log.error("[비밀값 누락] 서버는 톰캣 bin/setenv.sh 에 export 이름=값 을 넣고 톰캣을 재기동, "
					+ "로컬 PC 는 위 값 파일에 이름=값 을 넣고 서버 Restart. (docs/비밀값_환경변수_이관_안내_2026-12-13.md)");
		}
	}
}
