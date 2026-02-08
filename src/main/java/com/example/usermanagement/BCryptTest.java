package com.example.usermanagement;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptTest {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "password12345";
        String encoded = encoder.encode(rawPassword);

        System.out.println("Mot de passe brut  : " + rawPassword);
        System.out.println("Hash généré       : " + encoded);

        // TEST DE COMPARAISON
        System.out.println(
                "Match ? " + encoder.matches(rawPassword, encoded)
        );
    }
}
