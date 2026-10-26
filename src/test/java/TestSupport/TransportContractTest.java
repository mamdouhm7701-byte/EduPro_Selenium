package TestSupport;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TransportContractTest {
  @Test(groups = "local")
  public void retriesOnlyGetServerErrorsAndStopsAtBound() throws Exception {
    var calls = new AtomicInteger();
    var status = new AtomicInteger(503);
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/test",
        exchange -> {
          calls.incrementAndGet();
          exchange.sendResponseHeaders(status.get(), -1);
          exchange.close();
        });
    server.start();
    try {
      var uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/test");
      var client = HttpClient.newHttpClient();
      Assert.assertEquals(
          ReadRetry.send(client, HttpRequest.newBuilder(uri).GET().build()).statusCode(), 503);
      Assert.assertEquals(calls.getAndSet(0), 3);
      ReadRetry.send(client, HttpRequest.newBuilder(uri).DELETE().build());
      Assert.assertEquals(calls.getAndSet(0), 1);
      ReadRetry.send(
          client, HttpRequest.newBuilder(uri).POST(HttpRequest.BodyPublishers.noBody()).build());
      Assert.assertEquals(calls.getAndSet(0), 1);
      status.set(403);
      ReadRetry.send(client, HttpRequest.newBuilder(uri).GET().build());
      Assert.assertEquals(calls.get(), 1);
    } finally {
      server.stop(0);
    }
  }
}
