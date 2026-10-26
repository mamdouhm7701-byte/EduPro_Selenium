package TestSupport;

import java.io.IOException;
import java.net.http.*;

/** Bound server-error retries to idempotent GETs; never retry writes or authorization errors. */
final class ReadRetry {
  private ReadRetry() {}

  static HttpResponse<String> send(HttpClient client, HttpRequest request)
      throws IOException, InterruptedException {
    for (int attempt = 0; ; attempt++) {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (!request.method().equals("GET")
          || response.statusCode() < 500
          || response.statusCode() > 599
          || attempt >= 2) return response;
      io.qameta.allure.Allure.addAttachment(
          "API GET retry",
          request.uri().getPath() + " HTTP " + response.statusCode() + "; retry=" + (attempt + 1));
      Thread.sleep(250L * (attempt + 1));
    }
  }
}
