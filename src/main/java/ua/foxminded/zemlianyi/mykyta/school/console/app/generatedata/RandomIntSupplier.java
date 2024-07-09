package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.Random;

public class RandomIntSupplier {
    Random random;

    public RandomIntSupplier() {
        this.random = new Random();
    }

    public int getRandomValue(int maxRandomInt) {
        return random.nextInt(maxRandomInt);
    }

}
