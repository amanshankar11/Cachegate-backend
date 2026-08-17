package com.cachegate.cache;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import org.springframework.stereotype.Service;

@Service
public class CallbackUrlValidator {
  public String validateOrNull(String rawUrl) {
    if (rawUrl == null || rawUrl.isBlank()) return null;
    String url = rawUrl.trim();
    URI uri;
    try {
      uri = URI.create(url);
    } catch (IllegalArgumentException ex) {
      throw new UnsafeCallbackUrlException("Cache callback URL is not valid");
    }
    if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
        || uri.getHost() == null || uri.getHost().isBlank() || uri.getUserInfo() != null) {
      throw new UnsafeCallbackUrlException("Cache callback URL must be a public HTTP(S) URL without credentials");
    }
    if (uri.getPort() > 65535) throw new UnsafeCallbackUrlException("Cache callback URL has an invalid port");
    assertPublicHost(uri.getHost());
    return uri.toString();
  }

  private void assertPublicHost(String host) {
    if ("localhost".equalsIgnoreCase(host) || host.toLowerCase().endsWith(".localhost")) {
      throw new UnsafeCallbackUrlException("Cache callback URL must not target localhost");
    }
    try {
      InetAddress[] addresses = InetAddress.getAllByName(host);
      for (InetAddress address : addresses) if (!isPublic(address)) {
        throw new UnsafeCallbackUrlException("Cache callback URL must not target a private or internal address");
      }
    } catch (UnknownHostException ex) {
      throw new UnsafeCallbackUrlException("Cache callback host could not be resolved");
    }
  }

  private boolean isPublic(InetAddress address) {
    if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
        || address.isSiteLocalAddress() || address.isMulticastAddress()) return false;
    byte[] bytes = address.getAddress();
    if (address instanceof Inet4Address) {
      int first = Byte.toUnsignedInt(bytes[0]), second = Byte.toUnsignedInt(bytes[1]);
      return first != 0 && first < 224 && !(first == 100 && second >= 64 && second <= 127)
          && !(first == 192 && second == 0) && !(first == 198 && (second == 18 || second == 19));
    }
    return !(Byte.toUnsignedInt(bytes[0]) == 0xfc || Byte.toUnsignedInt(bytes[0]) == 0xfd);
  }
}
