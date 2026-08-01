
package com.meshPay.security;

import org.springframework.stereotype.Component;

import java.util.Map;

// A minimal, hardcoded credential store standing in for a real device/user
// registry -- appropriate for a capstone's scope, since the focus here is
// payment security, not identity management. A real deployment would
// replace this with a proper users table + password hashing lookup.
@Component
public class DemoUserStore {

    private static final Map<String, String> CREDENTIALS = Map.of(
            "bridge-device-1", "meshpay-demo-pass-1",
            "bridge-device-2", "meshpay-demo-pass-2"
    );

    public boolean isValid(String username, String password) {
        return CREDENTIALS.containsKey(username) && CREDENTIALS.get(username).equals(password);
    }
}