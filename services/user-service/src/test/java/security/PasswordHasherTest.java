package security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test
    void hashIsNotThePasswordAndVerifies() {
        String hash = PasswordHasher.hash("correct horse");
        assertNotEquals("correct horse", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(PasswordHasher.matches("correct horse", hash));
    }

    @Test
    void wrongPasswordFails() {
        assertFalse(PasswordHasher.matches("wrong", PasswordHasher.hash("correct horse")));
    }

    @Test
    void samePasswordGetsDifferentHashes() {
        // A random salt per user means equal passwords can't be spotted in the database.
        assertNotEquals(PasswordHasher.hash("correct horse"), PasswordHasher.hash("correct horse"));
    }

    @Test
    void plainTextOrMissingStoredValueNeverMatches() {
        assertFalse(PasswordHasher.matches("correct horse", "correct horse"));
        assertFalse(PasswordHasher.matches("correct horse", null));
        assertFalse(PasswordHasher.matches(null, PasswordHasher.hash("x")));
    }
}
