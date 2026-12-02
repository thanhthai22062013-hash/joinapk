package com.robloxjoiner.mobile;

import java.net.URI;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Validates Roblox private-server share links without contacting a server. */
public final class ServerLinkParser {
    private static final Pattern CODE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{8,128}");

    private ServerLinkParser() { }

    public static String toDeepLink(String raw) throws LinkException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new LinkException("Bạn chưa dán link server.");
        }

        String value = raw.trim();
        if ((value.startsWith("<") && value.endsWith(">")) ||
            (value.startsWith("\"") && value.endsWith("\"")) ||
            (value.startsWith("'") && value.endsWith("'"))) {
            value = value.substring(1, value.length() - 1).trim();
        }

        final URI uri;
        try {
            uri = new URI(value);
        } catch (Exception e) {
            throw new LinkException("Link không đúng định dạng.");
        }

        if (uri.getUserInfo() != null || uri.getFragment() != null) {
            throw new LinkException("Link không đúng định dạng.");
        }

        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);

        if ("https".equals(scheme)) {
            if (!(host.equals("roblox.com") || host.equals("www.roblox.com")) || uri.getPort() != -1) {
                throw new LinkException("Chỉ chấp nhận link từ roblox.com.");
            }
            if (!path.equals("/share")) {
                throw new LinkException("Đây không phải link chia sẻ Roblox dạng /share.");
            }
        } else if ("roblox".equals(scheme)) {
            if (!"navigation".equalsIgnoreCase(uri.getHost()) || !path.equals("/share_links")) {
                throw new LinkException("Link Roblox nội bộ không đúng định dạng.");
            }
        } else {
            throw new LinkException("Link phải bắt đầu bằng https://www.roblox.com/share.");
        }

        Map<String, String> query = parseQuery(uri.getRawQuery());
        String code = query.get("code");
        String type = query.get("type");
        if (code == null || !CODE_PATTERN.matcher(code).matches()) {
            throw new LinkException("Không tìm thấy mã server hợp lệ trong link.");
        }
        if (type == null || !"server".equalsIgnoreCase(type.trim())) {
            throw new LinkException("Link này không phải Private Server (type=Server).");
        }

        // The allow-list above means code contains only URL-safe characters.
        return "roblox://navigation/share_links?code=" + code + "&type=Server";
    }

    private static Map<String, String> parseQuery(String rawQuery) throws LinkException {
        if (rawQuery == null || rawQuery.isEmpty()) {
            throw new LinkException("Link không có mã Private Server.");
        }
        Map<String, String> values = new HashMap<>();
        try {
            for (String part : rawQuery.split("&")) {
                int split = part.indexOf('=');
                String key = split >= 0 ? part.substring(0, split) : part;
                String value = split >= 0 ? part.substring(split + 1) : "";
                key = URLDecoder.decode(key, StandardCharsets.UTF_8.name()).toLowerCase(Locale.ROOT);
                value = URLDecoder.decode(value, StandardCharsets.UTF_8.name());
                if (values.containsKey(key)) {
                    throw new LinkException("Link có tham số bị lặp, vui lòng kiểm tra lại.");
                }
                values.put(key, value);
            }
        } catch (IllegalArgumentException | UnsupportedEncodingException e) {
            throw new LinkException("Link có ký tự mã hóa không hợp lệ.");
        }
        return values;
    }

    public static final class LinkException extends Exception {
        private static final long serialVersionUID = 1L;
        public LinkException(String message) { super(message); }
    }
}
