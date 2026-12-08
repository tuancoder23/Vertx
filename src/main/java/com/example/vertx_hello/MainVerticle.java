package com.example.vertx_hello;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.core.json.JsonObject;

public class MainVerticle extends VerticleBase {

  // private void handleHello(RoutingContext ctx) {
  // System.out.println("[HANDLE] " + Thread.currentThread().getName());
  // JsonObject json = new JsonObject().put("message", "Hi");
  // ctx.response().putHeader("content-type",
  // "application/json").end(json.encode());
  // }

  private void handleHello(RoutingContext ctx) {
    long startTime = System.currentTimeMillis();
    System.out.println("[HANDLE NON-BLOCKING] " + Thread.currentThread().getName());
    vertx.setTimer(10000, id -> {
      JsonObject json = new JsonObject().put("message", "Tuan");
      ctx.response().putHeader("content-type", "application/json").end(json.encode());
      long endTime = System.currentTimeMillis();
      System.out.println("[NON-BLOCKING END] Time taken: " + (endTime - startTime) + " ms");
    });
  }

  private void handleBlocking(RoutingContext ctx) {
    long startTime = System.currentTimeMillis();
    System.out.println("[HANDLE BLOCKING]" + Thread.currentThread().getName());
    try {
      Thread.sleep(20000);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    JsonObject json = new JsonObject().put("message", "Hiiiii");
    ctx.response().putHeader("content-type", "application/json").end(json.encode());
    long endTime = System.currentTimeMillis();
    System.out.println("[BLOCKING END] Time taken: " + (endTime - startTime) + " ms");
  }

  private void handleNonBlocking(RoutingContext ctx) {
    long startTime = System.currentTimeMillis();
    System.out.println("[HANDLE NON-BLOCKING] " + Thread.currentThread().getName());
    vertx.setTimer(20000, id -> {
      JsonObject json = new JsonObject().put("message", "Hiiiiiiiiiiiiiiii");
      ctx.response().putHeader("content-type", "application/json").end(json.encode());
      long endTime = System.currentTimeMillis();
      System.out.println("[NON-BLOCKING END] Time taken: " + (endTime - startTime) + " ms");
    });
  }

  @Override
  public Future<?> start() {
    Router router = Router.router(vertx);

    router.get("/hello").handler(ctx -> handleHello(ctx));

    router.get("/hello/blocking").handler(ctx -> handleBlocking(ctx));

    // .blockingHandler() yêu cầu Vert.x thực thi handler trên Worker Thread thay vì
    // Event Loop Thread.
    // router.get("/hello/blocking").blockingHandler(ctx -> handleBlocking(ctx));

    router.get("/hello/non-blocking").handler(ctx -> handleNonBlocking(ctx));

    System.out.println("[START] " + Thread.currentThread().getName());
    return vertx.createHttpServer().requestHandler(router).listen(8081).onSuccess(http -> {
      System.out.println("[SERVER READY] " + Thread.currentThread().getName());
      System.out.println("HTTP server started on port 8081");
    });
  }
}
