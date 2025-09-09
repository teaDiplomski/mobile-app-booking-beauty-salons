package hr.tvz.teatech.network;

import java.util.List;

public class JwtResponse {
    private String token;
    private List<String> roles;

    public String getToken() {
        return token;
    }

    public List<String> getRoles() {
        return roles;
    }
}
