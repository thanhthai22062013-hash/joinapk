import com.robloxjoiner.mobile.ServerLinkParser;

public final class ServerLinkParserTest {
    public static void main(String[] args) throws Exception {
        String example = "https://www.roblox.com/share?code=12399f1fb4fe3143966bee8df7cd741b&type=Server";
        String expected = "roblox://navigation/share_links?code=12399f1fb4fe3143966bee8df7cd741b&type=Server";
        check(expected.equals(ServerLinkParser.toDeepLink(example)), "sample share link");
        check(expected.equals(ServerLinkParser.toDeepLink("  <" + example + ">  ")), "trim and angle brackets");
        check(expected.equals(ServerLinkParser.toDeepLink(expected)), "already-converted deep link");
        expectError("", "empty link");
        expectError("https://evil.example/share?code=12399f1fb4fe3143966bee8df7cd741b&type=Server", "foreign host");
        expectError("https://www.roblox.com/games/1?code=12399f1fb4fe3143966bee8df7cd741b&type=Server", "wrong path");
        expectError("https://www.roblox.com/share?code=12399f1fb4fe3143966bee8df7cd741b&type=Experience", "wrong type");
        expectError("https://www.roblox.com/share?code=abc&type=Server", "short code");
        expectError("https://www.roblox.com/share?code=12399f1fb4fe3143966bee8df7cd741b&code=aaaaaaaa&type=Server", "duplicate code");
        expectError("javascript:alert(1)", "unsafe scheme");
        System.out.println("PASS: 10 parser tests");
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("FAILED: " + name);
    }

    private static void expectError(String input, String name) throws Exception {
        try {
            ServerLinkParser.toDeepLink(input);
            throw new AssertionError("FAILED: expected error for " + name);
        } catch (ServerLinkParser.LinkException expected) {
            // Expected rejection.
        }
    }
}
