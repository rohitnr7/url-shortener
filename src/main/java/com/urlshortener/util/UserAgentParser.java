package com.urlshortener.util;

import org.springframework.stereotype.Component;

@Component
public class UserAgentParser {

    public DeviceInfo parse(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return new DeviceInfo("Unknown", "Unknown", "Unknown");
        }

        String deviceType = parseDeviceType(userAgent);
        String browser = parseBrowser(userAgent);
        String os = parseOS(userAgent);

        return new DeviceInfo(deviceType, browser, os);
    }

    private String parseDeviceType(String ua) {
        String lowerUa = ua.toLowerCase();
        if (lowerUa.contains("mobile") || lowerUa.contains("android") && !lowerUa.contains("tablet")) {
            return "Mobile";
        } else if (lowerUa.contains("tablet") || lowerUa.contains("ipad")) {
            return "Tablet";
        } else if (lowerUa.contains("bot") || lowerUa.contains("crawler") || lowerUa.contains("spider")) {
            return "Bot";
        }
        return "Desktop";
    }

    private String parseBrowser(String ua) {
        if (ua.contains("Edg/")) return "Edge";
        if (ua.contains("Chrome/") && !ua.contains("Chromium/")) return "Chrome";
        if (ua.contains("Firefox/")) return "Firefox";
        if (ua.contains("Safari/") && !ua.contains("Chrome/")) return "Safari";
        if (ua.contains("Opera/") || ua.contains("OPR/")) return "Opera";
        if (ua.contains("MSIE") || ua.contains("Trident/")) return "IE";
        return "Other";
    }

    private String parseOS(String ua) {
        if (ua.contains("Windows NT 10")) return "Windows 10";
        if (ua.contains("Windows NT")) return "Windows";
        if (ua.contains("Mac OS X")) return "macOS";
        if (ua.contains("Linux") && !ua.contains("Android")) return "Linux";
        if (ua.contains("Android")) return "Android";
        if (ua.contains("iPhone") || ua.contains("iPad")) return "iOS";
        return "Other";
    }

    public record DeviceInfo(String deviceType, String browser, String os) {}
}
