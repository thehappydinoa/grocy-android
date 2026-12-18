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

import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.Locale;

public class ServerUrlUtil {

  @NonNull
  public static String normalizeUrl(@Nullable String url) {
    if (url == null || url.trim().isEmpty()) {
      return "";
    }

    String normalized = url.trim();

    // Strip trailing slashes
    normalized = normalized.replaceAll("/+$", "");

    // Ensure scheme exists
    if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
      normalized = "https://" + normalized;
    }

    // Parse and rebuild to normalize
    Uri uri = Uri.parse(normalized);
    String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "https";
    String host = uri.getHost();
    if (host == null) {
      return normalized;
    }
    host = host.toLowerCase(Locale.ROOT);

    int port = uri.getPort();
    String path = uri.getPath();
    if (path == null) {
      path = "";
    }
    // Remove trailing slashes from path
    path = path.replaceAll("/+$", "");

    // Remove default ports
    boolean isDefaultPort = (port == 80 && "http".equals(scheme))
        || (port == 443 && "https".equals(scheme));

    StringBuilder result = new StringBuilder();
    result.append(scheme).append("://");
    String userInfo = uri.getUserInfo();
    if (userInfo != null && !userInfo.isEmpty()) {
      result.append(userInfo).append("@");
    }
    result.append(host);
    if (port > 0 && !isDefaultPort) {
      result.append(":").append(port);
    }
    result.append(path);

    String query = uri.getQuery();
    if (query != null && !query.isEmpty()) {
      result.append("?").append(query);
    }
    String fragment = uri.getFragment();
    if (fragment != null && !fragment.isEmpty()) {
      result.append("#").append(fragment);
    }

    return result.toString();
  }
}
