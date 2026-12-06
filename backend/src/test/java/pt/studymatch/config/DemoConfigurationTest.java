package pt.studymatch.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import pt.studymatch.repository.UserAccountRepository;
import static org.assertj.core.api.Assertions.assertThat;

/** Uses the production configuration and the public demo example, without the test profile. */
@SpringBootTest(properties = {
        "spring.config.import=file:./demo-local.properties.example[.properties]",
        "spring.datasource.url=jdbc:h2:mem:democonfig;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop"})
class DemoConfigurationTest {
    @Autowired private Environment environment;
    @Autowired private UserAccountRepository accounts;
    @Autowired private PasswordEncoder encoder;

    @Test
    void defaultDemoShouldLoadCredentialsFromExternalConfigurationAndHashThem() {
        assertThat(environment.getProperty("studymatch.demo-enabled", Boolean.class)).isTrue();
        assertThat(accounts.count()).isEqualTo(26);
        assertCredential("12345", "studymatch.demo-passwords.administrator");
        assertCredential("23456", "studymatch.demo-passwords.teacher");
        assertCredential("34567", "studymatch.demo-passwords.student");
        assertCredential("40001", "studymatch.demo-passwords.student");
    }

    private void assertCredential(String number, String property) {
        String hash = accounts.findByNumber(number).orElseThrow().getPassword();
        String configured = environment.getRequiredProperty(property);
        assertThat(hash).isNotEqualTo(configured);
        assertThat(encoder.matches(configured, hash)).isTrue();
    }
}
