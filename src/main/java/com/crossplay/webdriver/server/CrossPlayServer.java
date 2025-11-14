package com.crossplay.webdriver.server;

import com.crossplay.webdriver.PlaywrightEngine;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;


/**
 * A very small server that accepts POST /session and POST /session/{id}/... commands and maps to
 * PlaywrightEngine. This is useful to accept Selenium RemoteWebDriver JSON commands. NOTE: This is
 * a minimal example — it does NOT implement the full WebDriver wire protocol.
 */
public class CrossPlayServer {

  private final HttpServer server;
  private final PlaywrightEngine engine;


  public CrossPlayServer(int port) throws IOException {
    server = HttpServer.create(new InetSocketAddress(port), 0);
    engine = new PlaywrightEngine(null);
    server.createContext("/session", this::handleSession);
    server.start();
  }


  private void handleSession(HttpExchange exchange) throws IOException {
    String method = exchange.getRequestMethod();
    String path = exchange.getRequestURI().getPath();
    String response = "{\"value\":\"not implemented\"}";
    exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
    exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(response.getBytes(StandardCharsets.UTF_8));
    }
  }


  public void stop() {
    server.stop(0);
  }
}