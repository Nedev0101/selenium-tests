package Components;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import utills.TestConfig;

import java.util.Map;

public final class BrowserApi {
    private static final String FETCH = """
            const [url, method, token, body, done] = arguments;
            const headers = { 'Content-Type': 'application/json' };
            if (token) headers['Authorization'] = 'Bearer ' + token;
            fetch(url, { method: method, headers: headers, body: body })
              .then(async r => done({ status: r.status, body: await r.text() }))
              .catch(e => done({ status: -1, body: String(e) }));
            """;

    private BrowserApi() {
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> call(WebDriver driver, String method, String path, String token, String jsonBody) {
        return (Map<String, Object>) ((JavascriptExecutor) driver).executeAsyncScript(
                FETCH, TestConfig.apiUrl() + path, method, token, jsonBody);
    }

    public static String login(WebDriver driver, String email, String password) {
        Map<String, Object> response = call(driver, "POST", "/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
        String body = (String) response.get("body");
        if (((Number) response.get("status")).intValue() != 200) {
            throw new IllegalStateException("Login of " + email + " failed: " + body);
        }
        return body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    public static void setFeatureFlag(WebDriver driver, String key, boolean value) {
        String adminToken = login(driver, "admin@city.gov", "password123");
        Map<String, Object> response = call(driver, "PATCH", "/admin/flags/" + key, adminToken, "{\"value\":" + value + "}");
        if (((Number) response.get("status")).intValue() != 200) {
            throw new IllegalStateException("Cannot set the feature flag " + key + ": " + response.get("body"));
        }
    }
}
