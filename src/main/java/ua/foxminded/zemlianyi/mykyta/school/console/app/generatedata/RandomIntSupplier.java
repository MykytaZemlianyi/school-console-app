package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.Random;

import org.springframework.stereotype.Component;

@Component
public class RandomIntSupplier {
    Random random;

    public RandomIntSupplier() {
        this.random = new Random();
    }

    public int getRandomValue(int maxInt) {
        return random.nextInt(maxInt);
    }

    public int getRandomValue(int minInt, int maxInt) {
        return random.nextInt(minInt, maxInt);
    }

}
