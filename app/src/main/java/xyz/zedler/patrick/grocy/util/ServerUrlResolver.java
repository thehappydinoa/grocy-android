/*
 * This file is part of Grocy Android.
 *
 * Grocy Android is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Grocy Android is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Grocy Android. If not, see http://www.gnu.org/licenses/.
 *
 * Copyright (c) 2020-2024 by Patrick Zedler and Dominic Zedler
 * Copyright (c) 2024-2026 by Patrick Zedler
 */

package xyz.zedler.patrick.grocy.util;

import android.util.Log;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import xyz.zedler.patrick.grocy.model.ServerEndpoint;

// TODO: Consider adding Wi-Fi SSID-based endpoint selection (requires ACCESS_FINE_LOCATION
//  or NEARBY_WIFI_DEVICES on API 33+) for instant switching without health checks.
public class ServerUrlResolver {

  private static final String TAG = ServerUrlResolver.class.getSimpleName();
  private static final int CONNECT_TIMEOUT_MS = 3000;

  public interface ResolveCallback {
    void onResolved(String url);
    void onFailed();
  }

  public static void resolve(
      String primaryUrl,
      List<ServerEndpoint> endpoints,
      String apiKey,
      ResolveCallback callback
  ) {
    new Thread(() -> {
      if (isReachable(primaryUrl, apiKey)) {
        callback.onResolved(primaryUrl);
        return;
      }
      for (ServerEndpoint endpoint : endpoints) {
        if (isReachable(endpoint.getUrl(), apiKey)) {
          callback.onResolved(endpoint.getUrl());
          return;
        }
      }
      callback.onFailed();
    }).start();
  }

  public static boolean isReachable(String baseUrl, String apiKey) {
    try {
      URL url = new URL(baseUrl + "/api/system/info");
      HttpURLConnection conn = (HttpURLConnection) url.openConnection();
      conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
      conn.setReadTimeout(CONNECT_TIMEOUT_MS);
      conn.setRequestMethod("GET");
      if (apiKey != null && !apiKey.isEmpty()) {
        conn.setRequestProperty("GROCY-API-KEY", apiKey);
      }
      conn.setInstanceFollowRedirects(true);
      int code = conn.getResponseCode();
      conn.disconnect();
      return code >= 200 && code < 400;
    } catch (IOException e) {
      Log.d(TAG, "isReachable: " + baseUrl + " -> " + e.getMessage());
      return false;
    }
  }
}
