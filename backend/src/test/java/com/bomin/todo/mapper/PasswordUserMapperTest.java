package com.bomin.todo.mapper;

import com.bomin.todo.model.PasswordUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:passwordUserMapperTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class PasswordUserMapperTest {
    @Autowired
    private PasswordUserMapper passwordUserMapper;

    @Test
    void incrementsStarsWithoutLevelUpWhenBelowThreshold() {
        PasswordUser user = createUser("mapper-test-a", 3, 2);

        passwordUserMapper.incrementStars(user.getId());

        PasswordUser updated = passwordUserMapper.findById(user.getId());
        assertNotNull(updated);
        assertEquals(4, updated.getStars());
        assertEquals(2, updated.getLevel());
    }

    @Test
    void rollsStarsToZeroAndIncrementsLevelAtFive() {
        PasswordUser user = createUser("mapper-test-b", 4, 2);

        passwordUserMapper.incrementStars(user.getId());

        PasswordUser updated = passwordUserMapper.findById(user.getId());
        assertNotNull(updated);
        assertEquals(0, updated.getStars());
        assertEquals(3, updated.getLevel());
    }

    @Test
    void normalizesLegacyStarsAboveThreshold() {
        PasswordUser user = createUser("mapper-test-c", 11, 2);

        passwordUserMapper.normalizeProgress(user.getId());

        PasswordUser updated = passwordUserMapper.findById(user.getId());
        assertNotNull(updated);
        assertEquals(1, updated.getStars());
        assertEquals(4, updated.getLevel());
    }

    private PasswordUser createUser(String username, int stars, int level) {
        PasswordUser user = new PasswordUser();
        user.setUsername(username);
        user.setPasswordHash("hash");
        user.setStars(stars);
        user.setLevel(level);
        passwordUserMapper.insert(user);
        return user;
    }
}
