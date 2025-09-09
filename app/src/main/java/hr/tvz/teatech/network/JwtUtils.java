package hr.tvz.teatech.network;

import android.util.Base64;

import org.json.JSONObject;

public class JwtUtils {

    public static boolean isTokenValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            String payloadJson = new String(Base64.decode(parts[1], Base64.URL_SAFE));
            JSONObject payload = new JSONObject(payloadJson);
            long exp = payload.getLong("exp");

            long currentTime = System.currentTimeMillis() / 1000;
            return exp > currentTime;
        } catch (Exception e) {
            return false;
        }
    }
}