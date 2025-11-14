package com.crossplay.webdriver.adapters;

import com.crossplay.webdriver.PlaywrightEngine;
import java.util.Set;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriver.Timeouts;
import org.openqa.selenium.WebDriver.Window;
import org.openqa.selenium.logging.Logs;

public class PlaywrightOptions implements WebDriver.Options {

  private final PlaywrightEngine engine;

  public PlaywrightOptions(PlaywrightEngine e) {
    this.engine = e;
  }

  @Override
  public void addCookie(Cookie cookie) {
    engine.addCookie(cookie);
  }

  @Override
  public void deleteCookieNamed(String name) {
    engine.deleteCookieNamed(name);
  }

  @Override
  public void deleteCookie(Cookie cookie) {
    engine.deleteCookie(cookie);
  }

  @Override
  public void deleteAllCookies() {
    engine.deleteAllCookies();
  }

  @Override
  public Set<Cookie> getCookies() {
    return engine.getCookies();
  }

  @Override
  public Cookie getCookieNamed(String name) {
    return engine.getCookieNamed(name);
  }


  @Override
  public Timeouts timeouts() {
    return new PlaywrightTimeouts(engine);
  }

  @Override
  public Window window() {
    return new PlaywrightWindow(engine);
  }

  @Override
  public Logs logs() {
    return null;
  }


}
