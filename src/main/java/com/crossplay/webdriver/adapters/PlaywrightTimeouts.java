package com.crossplay.webdriver.adapters;

import com.crossplay.webdriver.PlaywrightEngine;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriver.Timeouts;

public class PlaywrightTimeouts implements WebDriver.Timeouts {

  private final PlaywrightEngine engine;

  public PlaywrightTimeouts(PlaywrightEngine engine) {
    this.engine = engine;
  }

  // ----------- NEW SELENIUM 4 METHODS (Duration API) -----------

  @Override
  public Timeouts implicitlyWait(Duration duration) {
    engine.setImplicitTimeout(duration);
    return this;
  }

  @Override
  public Timeouts pageLoadTimeout(Duration duration) {
    engine.setPageLoadTimeout(duration);
    return this;
  }

  @Override
  public Timeouts setScriptTimeout(Duration duration) {
    engine.setScriptTimeout(duration);
    return this;
  }

  // ----------- OLD METHODS (Required for compatibility) -----------

  @Override
  public Timeouts implicitlyWait(long time, TimeUnit unit) {
    return implicitlyWait(Duration.ofMillis(unit.toMillis(time)));
  }

  @Override
  public Timeouts pageLoadTimeout(long time, TimeUnit unit) {
    return pageLoadTimeout(Duration.ofMillis(unit.toMillis(time)));
  }

  @Override
  public Timeouts setScriptTimeout(long time, TimeUnit unit) {
    return setScriptTimeout(Duration.ofMillis(unit.toMillis(time)));
  }
}
