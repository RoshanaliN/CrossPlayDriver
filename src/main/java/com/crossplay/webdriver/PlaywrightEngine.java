package com.crossplay.webdriver;

import com.crossplay.webdriver.adapters.PlaywrightTargetLocator;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Frame;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.ViewportSize;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver.TargetLocator;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

/**
 * PlaywrightEngine
 * <p>
 * - Single primary BrowserContext - Multiple Pages (tabs) inside the primary context - New WINDOW
 * -> new BrowserContext + Page (isolation) - New TAB -> new Page inside the primary context
 * <p>
 * Designed for Playwright Java 1.49.0 and Selenium 4.23.0 adapter use.
 * <p>
 * Frame-awareness: all find/evaluate/click/type operations use the active frame.
 */
public class PlaywrightEngine {

  private final Playwright playwright;
  private final Browser browser;
  // if new windows (WindowType.WINDOW) are created we keep separate contexts
  private final Map<String, BrowserContext> contexts = new LinkedHashMap<>();
  // pages map: handle -> Page (tabs and pages from any context)
  private final Map<String, Page> pages = new LinkedHashMap<>();
  // primary context (used for default pages/tabs and shared cookies)
  private BrowserContext primaryContext;
  // currently-active page handle and page
  private String activeHandle = null;
  private Page page;

  // active frame within the current page. null => use main frame.
  private Frame activeFrame = null;

  // implicit wait stored (Playwright doesn't support natively)
  private Duration implicitTimeout = Duration.ZERO;

  public PlaywrightEngine(Capabilities capabilities) {
    playwright = Playwright.create();

    // ---------------------------------------------------------------------
    // 1. Select browser based on capabilities
    // ---------------------------------------------------------------------
    String browserName = "chromium"; // default
    if (capabilities != null) {
      Object bn = capabilities.getCapability("browserName");
      if (bn instanceof String && !((String) bn).isBlank()) {
        browserName = ((String) bn).toLowerCase();
      } else if (capabilities.getBrowserName() != null) {
        browserName = capabilities.getBrowserName().toLowerCase();
      }
    }

    BrowserType.LaunchOptions options = new BrowserType.LaunchOptions();

    // Selenium capability: headless = false
    if (capabilities != null &&
        Boolean.FALSE.equals(capabilities.getCapability("headless"))) {
      options.setHeadless(false);
    }

    // Launch the correct browser
    switch (browserName) {
      case "firefox":
        browser = playwright.firefox().launch(options);
        break;
      case "webkit":
        browser = playwright.webkit().launch(options);
        break;
      default:
        browser = playwright.chromium().launch(options);
        break;
    }

    // ---------------------------------------------------------------------
    // 2. Create main browser context
    // ---------------------------------------------------------------------
    primaryContext = browser.newContext();
    contexts.put("context-default", primaryContext);

    // ---------------------------------------------------------------------
    // 3. Create default page inside the primary context
    // ---------------------------------------------------------------------
    page = primaryContext.newPage();

    // generate unique handle, store it
    activeHandle = generatePageHandle(page);
    pages.put(activeHandle, page);

    // start at main frame
    activeFrame = null;
  }

  // -----------------------
  // Helpers: active frame / locator mapping
  // -----------------------

  private static String cssEscape(String v) {
    return v.replace("\"", "\\\"");
  }

  private Frame getActiveFrame() {
    if (page == null) {
      return null;
    }
    return (activeFrame != null) ? activeFrame : page.mainFrame();
  }

  /**
   * Map a Selenium By to a Playwright locator on the active frame. This keeps locator mapping
   * frame-aware.
   */
  private Locator frameLocator(By by) {
    Frame f = getActiveFrame();
    if (f == null) {
      throw new WebDriverException("No active page/frame");
    }

    String s = by.toString(); // e.g. "By.id: foo" or "By.xpath: //div"
    if (s.startsWith("By.id:")) {
      String id = s.substring("By.id:".length()).trim();
      return f.locator("#" + cssEscape(id));
    }
    if (s.startsWith("By.cssSelector:")) {
      String css = s.substring("By.cssSelector:".length()).trim();
      return f.locator(css);
    }
    if (s.startsWith("By.xpath:")) {
      String xpath = s.substring("By.xpath:".length()).trim();
      return f.locator("xpath=" + xpath);
    }
    if (s.startsWith("By.className:")) {
      String cls = s.substring("By.className:".length()).trim();
      return f.locator("." + cls);
    }
    if (s.startsWith("By.tagName:")) {
      String tag = s.substring("By.tagName:".length()).trim();
      return f.locator(tag);
    }
    if (s.startsWith("By.name:")) {
      String name = s.substring("By.name:".length()).trim();
      return f.locator("[name=\"" + name + "\"]");
    }
    if (s.startsWith("By.linkText:") || s.startsWith("By.partialLinkText:")) {
      String text = s.substring(s.indexOf(':') + 1).trim();
      return f.locator("a:has-text(\"" + text + "\")");
    }
    // Fallback: try to use the raw content after the colon as CSS
    String raw = s.contains(":") ? s.substring(s.indexOf(":") + 1).trim() : s;
    return f.locator(raw);
  }

  // -----------------------
  // Navigation & basic API (frame-aware where appropriate)
  // -----------------------

  public void navigate(String url) {
    page.navigate(url);
    // after navigation reset to main frame
    activeFrame = null;
  }

  public String getCurrentUrl() {
    return page.url();
  }

  public String getTitle() {
    return page.title();
  }

  public String getPageSource() {
    return page.content();
  }

  public byte[] screenshot() {
    return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
  }

  // -----------------------
  // Finders (frame-aware)
  // -----------------------

  public List<WebElement> findElements(By by) {
    Locator locator = frameLocator(by);
    List<ElementHandle> handles = locator.elementHandles();
    List<WebElement> out = new ArrayList<>();
    for (ElementHandle h : handles) {
      out.add(new CrossPlayWebElement(h,
          null)); // NOTE: CrossPlayWebElement should expose element handle if needed
    }
    return out;
  }

  public WebElement findElement(By by) {
    Locator locator = frameLocator(by);
    ElementHandle h = locator.elementHandle();
    if (h == null) {
      throw new NoSuchElementException("No element found: " + by.toString());
    }
    return new CrossPlayWebElement(h, null);
  }

  // Convenience frame-aware helpers (operate on selector string)
  public void click(String selector) {
    getActiveFrame().locator(selector).click();
  }

  public void fill(String selector, String text) {
    getActiveFrame().locator(selector).fill(text);
  }

  public String innerText(String selector) {
    return getActiveFrame().locator(selector).innerText();
  }

  public String getAttribute(String selector, String attr) {
    return getActiveFrame().locator(selector).getAttribute(attr);
  }

  // -----------------------
  // Window / Page handles
  // -----------------------

  public Set<String> getWindowHandles() {
    return new LinkedHashSet<>(pages.keySet());
  }

  public String getWindowHandle() {
    return activeHandle;
  }

  public TargetLocator switchTo() {
    return new PlaywrightTargetLocator(this);
  }

  /**
   * Create a new window based on WindowType - TAB -> new Page in primaryContext - WINDOW -> new
   * BrowserContext + new Page
   * <p>
   * Returns the new handle.
   */
  public String createNewWindow(org.openqa.selenium.WindowType typeHint) {
    if (typeHint == org.openqa.selenium.WindowType.TAB) {
      Page newPage = primaryContext.newPage();
      String handle = generatePageHandle(newPage);
      pages.put(handle, newPage);
      return handle;
    } else { // WINDOW
      BrowserContext ctx = browser.newContext();
      String ctxHandle = "context-" + UUID.randomUUID();
      contexts.put(ctxHandle, ctx);

      Page newPage = ctx.newPage();
      String pageHandle = generatePageHandle(newPage);
      pages.put(pageHandle, newPage);
      return pageHandle;
    }
  }

  /**
   * Switch to a page by handle. Throws NoSuchWindowException if not found.
   */
  public void switchToWindow(String handle) {
    Page p = pages.get(handle);
    if (p == null) {
      throw new NoSuchWindowException("No such window: " + handle);
    }
    this.page = p;
    this.activeHandle = handle;
    // reset active frame to main frame of that page
    this.activeFrame = null;
  }

  /**
   * Switch to default page (the first created).
   */
  public void switchToDefaultContent() {
    if (!pages.isEmpty()) {
      String first = pages.keySet().iterator().next();
      switchToWindow(first);
    }
  }

  // -----------------------
  // Frame switching (full support)
  // -----------------------

  public void switchToFrame(int index) {
    Frame base = getActiveFrame();
    List<Frame> childFrames = base.childFrames();
    if (index < 0 || index >= childFrames.size()) {
      throw new NoSuchFrameException("No frame with index: " + index);
    }
    activeFrame = childFrames.get(index);
  }

  public void switchToFrame(String nameOrId) {
    Frame base = getActiveFrame();

    // Try by frame.name()
    for (Frame f : base.childFrames()) {
      if (nameOrId.equals(f.name())) {
        activeFrame = f;
        return;
      }
    }

    // Try by element id of the frame element
    for (Frame f : base.childFrames()) {
      ElementHandle el = f.frameElement();
      if (el != null) {
        try {
          String id = el.getAttribute("id");
          if (nameOrId.equals(id)) {
            activeFrame = f;
            return;
          }
        } catch (Exception ignored) {
        }
      }
    }

    throw new NoSuchFrameException("Frame not found with name or id: " + nameOrId);
  }

  public void switchToFrame(org.openqa.selenium.WebElement frameElement) {
    // NOTE: CrossPlayWebElement must expose a method to retrieve the underlying ElementHandle.
    // If it doesn't yet, add: public ElementHandle getElementHandle() { return this.handle; }
    if (!(frameElement instanceof CrossPlayWebElement)) {
      throw new IllegalArgumentException("Element is not a CrossPlayWebElement");
    }
    CrossPlayWebElement pwEl = (CrossPlayWebElement) frameElement;
    ElementHandle handle = pwEl.getElementHandle(); // <- please add this getter if missing
    if (handle == null) {
      throw new NoSuchFrameException("Provided element is not a frame/iframe");
    }
    Frame f = handle.contentFrame();
    if (f == null) {
      throw new NoSuchFrameException("Provided element is not a frame/iframe");
    }
    activeFrame = f;
  }

  public void switchToParentFrame() {
    if (activeFrame == null) {
      return; // already at main frame
    }
    Frame parent = activeFrame.parentFrame();
    activeFrame = parent;
  }

  // -----------------------
  // Script execution (frame-aware)
  // -----------------------

  public Object executeScript(String script, Object... args) {
    Frame f = getActiveFrame();
    try {
      return f.evaluate(script);
    } catch (PlaywrightException e) {
      String wrapped = "(function() { " + script + " })()";
      return f.evaluate(wrapped);
    }
  }

  public Object executeAsyncScript(String script, Object... args) {
    // Not a full async implementation
    return executeScript(script, args);
  }

  // -----------------------
  // Lifecycle
  // -----------------------

  public void closePage() {
    if (page != null) {
      page.close();
      pages.values().removeIf(Page::isClosed);
      if (!pages.containsKey(activeHandle)) {
        if (!pages.isEmpty()) {
          activeHandle = pages.keySet().iterator().next();
          page = pages.get(activeHandle);
        } else {
          page = null;
          activeHandle = null;
        }
      }
      // reset frame tracking when page changes
      activeFrame = null;
    }
  }

  public void closeBrowser() {
    try {
      browser.close();
    } finally {
      playwright.close();
    }
  }

  void setActivePage(Page p, String handle) {
    this.page = p;
    this.activeHandle = handle;
    pages.put(handle, p);
    this.activeFrame = null;
  }

  public void waitForSelector(String selector, long timeoutMs) {
    getActiveFrame().waitForSelector(selector,
        new Frame.WaitForSelectorOptions().setTimeout((double) timeoutMs));
  }

  // -----------------------
  // Wait helpers & timeouts
  // -----------------------

  /**
   * Implicit wait is not natively supported by Playwright -- here we store value for potential use
   * in wrappers.
   */
  public void setImplicitTimeout(Duration duration) {
    this.implicitTimeout = duration != null ? duration : Duration.ZERO;
  }

  public void setPageLoadTimeout(Duration duration) {
    if (duration == null) {
      return;
    }
    page.setDefaultNavigationTimeout(duration.toMillis());
  }

  public void setScriptTimeout(Duration duration) {
    if (duration == null) {
      return;
    }
    page.setDefaultTimeout(duration.toMillis());
  }

  public void maximizeWindow() {
    try {
      page.evaluate("() => { window.moveTo(0,0); window.resizeTo(screen.width, screen.height); }");
    } catch (PlaywrightException ignored) {
    }
  }

  // -----------------------
  // Window helpers
  // -----------------------

  public void minimizeWindow() {
    // Not reliably supported; no-op
  }

  public void fullscreenWindow() {
    try {
      page.evaluate("() => document.documentElement.requestFullscreen()");
    } catch (PlaywrightException ignored) {
    }
  }

  public Dimension getWindowSize() {
    ViewportSize vs = page.viewportSize();
    if (vs == null) {
      return new Dimension(0, 0);
    }
    return new Dimension(vs.width, vs.height);
  }

  public void setWindowSize(int width, int height) {
    page.setViewportSize(width, height);
  }

  public Point getWindowPosition() {
    return new Point(0, 0); // Not supported
  }

  public void setWindowPosition(int x, int y) {
    // Not supported
  }

  /**
   * Add a cookie via context (preferable) or fallback to JS if needed.
   */
  public void addCookie(org.openqa.selenium.Cookie seleniumCookie) {
    try {
      // Try historical typed model (some Playwright builds expose helper classes)
      // If unavailable, fall back to JS (document.cookie)
      // For compatibility we prefer JS fallback (works across versions)
      String js = """
          ([name, value, domain, path, expires, secure]) => {
              let cookieStr = name + \"=\" + value + \"; path=\" + path;
              if (domain) cookieStr += \"; domain=\" + domain;
              if (expires) cookieStr += \"; expires=\" + (new Date(expires)).toUTCString();
              if (secure) cookieStr += \"; secure\";
              document.cookie = cookieStr;
          }
          """;
      page.evaluate(js, new Object[]{
          seleniumCookie.getName(),
          seleniumCookie.getValue(),
          seleniumCookie.getDomain(),
          seleniumCookie.getPath() == null ? "/" : seleniumCookie.getPath(),
          seleniumCookie.getExpiry() == null ? null : seleniumCookie.getExpiry().getTime(),
          seleniumCookie.isSecure()
      });
    } catch (Exception e) {
      // best-effort: ignore or log
    }
  }

  // -----------------------
  // Cookie handling
  // -----------------------

  public void deleteCookieNamed(String name) {
    // use context if available
    try {
      List<Cookie> all = primaryContext.cookies();
      List<Cookie> keep = all.stream()
          .filter(c -> !Objects.equals(c.name, name))
          .collect(Collectors.toList());
      primaryContext.clearCookies();
      if (!keep.isEmpty()) {
        primaryContext.addCookies(keep);
      }
    } catch (Throwable t) {
      // fallback to JS
      page.evaluate("name => document.cookie = name + '=; Max-Age=0; path=/;'", name);
    }
  }

  public void deleteCookie(org.openqa.selenium.Cookie cookie) {
    deleteCookieNamed(cookie.getName());
  }

  public void deleteAllCookies() {
    primaryContext.clearCookies();
  }

  public Set<org.openqa.selenium.Cookie> getCookies() {
    List<Cookie> ck = primaryContext.cookies();
    return ck.stream()
        .map(c -> {
          org.openqa.selenium.Cookie.Builder b = new org.openqa.selenium.Cookie.Builder(c.name,
              c.value);
          if (c.domain != null) {
            b.domain(c.domain);
          }
          if (c.path != null) {
            b.path(c.path);
          }
          if (c.expires != null) {
            long ms = (long) (c.expires * 1000);
            b.expiresOn(new Date(ms));
          }
          if (c.secure != null && c.secure) {
            b.isSecure(true);
          }
          if (c.httpOnly != null && c.httpOnly) {
            b.isHttpOnly(true);
          }
          return b.build();
        })
        .collect(Collectors.toSet());
  }

  public org.openqa.selenium.Cookie getCookieNamed(String name) {
    return getCookies().stream().filter(c -> c.getName().equals(name)).findFirst().orElse(null);
  }

  private String generatePageHandle(Page p) {
    String handle = "page-" + UUID.randomUUID();
    // do not overwrite existing handle mapping
    return handle;
  }

  // -----------------------
  // Utilities
  // -----------------------

  public org.openqa.selenium.WebElement getActiveElement() {
    try {
      Locator loc = getActiveFrame().locator(":focus");
      ElementHandle h = loc.elementHandle();
      if (h == null) {
        return null;
      }
      return new CrossPlayWebElement(h, null);
    } catch (Exception e) {
      return null;
    }
  }

  /* Methods used by PlaywrightTargetLocator and adapters */

  public org.openqa.selenium.Alert getAlert() {
    // Playwright uses dialogs; we don't maintain a blocking alert object here.
    return null;
  }

  public Page getActivePage() {
    return pages.get(activeHandle);
  }

  void setActivePage(Page p) {
    this.page = p;
  }
}
