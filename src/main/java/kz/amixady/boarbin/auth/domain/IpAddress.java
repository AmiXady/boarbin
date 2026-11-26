package kz.amixady.boarbin.auth.domain;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Locale;

public record IpAddress(String value) {

    public IpAddress {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("IP address must not be blank");
        }
        value = value.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 45 || !isValidIp(value)) {
            throw new IllegalArgumentException("Invalid IP address: " + value);
        }
    }

    public static IpAddress ofNullable(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new IpAddress(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }


    private static boolean isValidIp(String ip) {
        try {
            if (!ip.matches("^[0-9a-fA-F.:]+$")) {
                return false;
            }
            InetAddress.getByName(ip);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
