package com.crossplay.webdriver;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.openqa.selenium.By;

public class LocatorMapper {

  public static Locator mapToLocator(By by, Page page) {
    String s = by.toString();
    if (s.startsWith("By.id:")) {
      String id = s.substring("By.id:".length()).trim();
      return page.locator("#" + cssEscape(id));
    }
    if (s.startsWith("By.cssSelector:")) {
      String css = s.substring("By.cssSelector:".length()).trim();
      return page.locator(css);
    }
    if (s.startsWith("By.xpath:")) {
      String xpath = s.substring("By.xpath:".length()).trim();
      return page.locator("xpath=" + xpath);
    }
    if (s.startsWith("By.className:")) {
      String cls = s.substring("By.className:".length()).trim();
      return page.locator("." + cls);
    }
    if (s.startsWith("By.tagName:")) {
      String tag = s.substring("By.tagName:".length()).trim();
      return page.locator(tag);
    }
    if (s.startsWith("By.name:")) {
      String name = s.substring("By.name:".length()).trim();
      return page.locator("[name=\"" + name + "\"]");
    }
    if (s.startsWith("By.linkText:")) {
      String text = s.substring("By.linkText:".length()).trim();
      return page.locator("a:has-text(\"" + text + "\")");
    }
    if (s.startsWith("By.partialLinkText:")) {
      String text = s.substring("By.partialLinkText:".length()).trim();
      return page.locator("a:has-text(\"" + text + "\")");
    }
// Fallback: try CSS
    String raw = s.contains(":") ? s.substring(s.indexOf(":") + 1).trim() : s;
    return page.locator(raw);
  }


  private static String cssEscape(String v) {
    return v.replace("\"", "\"");
  }
}