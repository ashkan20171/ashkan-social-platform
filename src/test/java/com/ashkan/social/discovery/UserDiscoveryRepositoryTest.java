package com.ashkan.social.discovery;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserDiscoveryRepositoryTest {
    @Autowired private UserRepository users;

    @Test
    void searchFindsUsersByUsernameDisplayNameAndBioWithoutCaseSensitivity() {
        AppUser user = new AppUser("discover_test", "discover-test@example.local", "encoded", "Creative Explorer");
        user.setBio("Photography and thoughtful design");
        users.saveAndFlush(user);

        List<AppUser> byUsername = users.search("DISCOVER_TEST");
        List<AppUser> byDisplayName = users.search("creative explorer");
        List<AppUser> byBio = users.search("PHOTOGRAPHY");

        assertThat(byUsername).extracting(AppUser::getUsername).contains("discover_test");
        assertThat(byDisplayName).extracting(AppUser::getUsername).contains("discover_test");
        assertThat(byBio).extracting(AppUser::getUsername).contains("discover_test");
    }

    @Test
    void profileFieldsArePersisted() {
        AppUser user = new AppUser("profile_test", "profile-test@example.local", "encoded", "Profile Tester");
        user.setBio("A short bio");
        user.setCoverUrl("/uploads/cover.webp");
        user.setWebsite("https://example.com");
        user.setLocation("Amsterdam");
        AppUser saved = users.saveAndFlush(user);

        AppUser reloaded = users.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getBio()).isEqualTo("A short bio");
        assertThat(reloaded.getCoverUrl()).isEqualTo("/uploads/cover.webp");
        assertThat(reloaded.getWebsite()).isEqualTo("https://example.com");
        assertThat(reloaded.getLocation()).isEqualTo("Amsterdam");
    }
}
