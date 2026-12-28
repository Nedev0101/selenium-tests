package Components;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Wait;

public class AjaxTracker {
    private final JavascriptExecutor javascript;
    private final Wait<WebDriver> wait;

    public AjaxTracker(WebDriver driver, Wait<WebDriver> wait) {
        this.javascript = (JavascriptExecutor) driver;
        this.wait = wait;
    }

    public void install() {
        javascript.executeScript("""
                window.__ajaxTracker = window.__ajaxTracker || {
                    pending: 0,
                    xhrPatched: false,
                    fetchPatched: false
                };

                if (!window.__ajaxTracker.fetchPatched && window.fetch) {
                    window.__ajaxTracker.fetchPatched = true;
                    const originalFetch = window.fetch.bind(window);

                    window.fetch = (...args) => {
                        window.__ajaxTracker.pending++;

                        return originalFetch(...args)
                                .finally(() => {
                                    window.__ajaxTracker.pending--;
                                });
                    };
                }

                if (!window.__ajaxTracker.xhrPatched &&
                        window.XMLHttpRequest) {
                    window.__ajaxTracker.xhrPatched = true;

                    const originalSend =
                            XMLHttpRequest.prototype.send;

                    XMLHttpRequest.prototype.send = function(...args) {
                        window.__ajaxTracker.pending++;

                        const decrease = () => {
                            if (window.__ajaxTracker.pending > 0) {
                                window.__ajaxTracker.pending--;
                            }
                        };

                        this.addEventListener("load", decrease, {once: true});
                        this.addEventListener("error", decrease, {once: true});
                        this.addEventListener("abort", decrease, {once: true});

                        return originalSend.apply(this, args);
                    };
                }
                """);
    }

    public void waitUntilIdle() {
        wait.until(driver -> (Boolean) javascript.executeScript("""
                return document.readyState === "complete"
                        && window.__ajaxTracker
                        && window.__ajaxTracker.pending === 0;
                """));
    }
}