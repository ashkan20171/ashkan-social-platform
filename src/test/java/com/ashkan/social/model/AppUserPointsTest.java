package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppUserPointsTest {
    @Test
    void pointsStartAtZeroAndIncreaseOnlyForPositiveAwards() {
        AppUser user = new AppUser("points", "points@example.test", "hashed", "Points");
        assertEquals(0, user.getPoints());
        user.addPoints(5);
        user.addPoints(0);
        user.addPoints(-10);
        assertEquals(5, user.getPoints());
    }

    @Test
    void pointsCannotBeSetToNegativeValue() {
        AppUser user = new AppUser("points2", "points2@example.test", "hashed", "Points");
        user.setPoints(-100);
        assertEquals(0, user.getPoints());
    }
}
