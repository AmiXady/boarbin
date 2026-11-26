package kz.amixady.boarbin.note.infrastructure.impl;

import kz.amixady.boarbin.note.infrastructure.SlugGenerator;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class RandomSlugGenerator implements SlugGenerator {

    private static final String BASE62_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int DEFAULT_LENGTH = 8;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder(DEFAULT_LENGTH);
        for (int i = 0; i < DEFAULT_LENGTH; i++) {
            int index = secureRandom.nextInt(BASE62_ALPHABET.length());
            sb.append(BASE62_ALPHABET.charAt(index));
        }
        return sb.toString();
    }
}
