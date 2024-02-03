package fr.akiramc.uhc.utils;

import java.security.SecureRandom;

public class Random {
    public static final SecureRandom RANDOM = new SecureRandom();

    public static double random() {
        return RANDOM.nextDouble();
    }
}
