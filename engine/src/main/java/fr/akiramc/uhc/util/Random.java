package fr.akiramc.uhc.util;

import java.security.SecureRandom;

public class Random {
    public static final SecureRandom RANDOM = new SecureRandom();

    public static double random() {
        return RANDOM.nextDouble();
    }
}
