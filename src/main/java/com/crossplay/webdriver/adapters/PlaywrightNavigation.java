package com.crossplay.webdriver.adapters;

import com.crossplay.webdriver.PlaywrightEngine;
import java.net.URL;
import org.openqa.selenium.WebDriver;

public class PlaywrightNavigation implements WebDriver.Navigation {

  private final PlaywrightEngine engine;

  public PlaywrightNavigation(PlaywrightEngine e) {
    this.engine = e;
  }

  @Override
  public void to(String url) {
    engine.navigate(url);
  }

  @Override
  public void to(URL url) {
    engine.navigate(url.toString());
  }

  @Override
  public void back() {
    throw new UnsupportedOperationException("Back navigation not implemented.");
  }

  @Override
  public void forward() {
    throw new UnsupportedOperationException("Forward navigation not implemented.");
  }

  @Override
  public void refresh() {
    engine.navigate(engine.getCurrentUrl());
  }
}
