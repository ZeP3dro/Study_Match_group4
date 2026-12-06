package pt.studymatch.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.config.DemoDataInitializer;
import pt.studymatch.domain.AcademicAdministrator;
import pt.studymatch.repository.UserAccountRepository;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "studymatch.demo-enabled=false", "studymatch.demo-data=true",
        "studymatch.demo-passwords.administrator=", "studymatch.demo-passwords.teacher=",
        "studymatch.demo-passwords.student=",
        "spring.datasource.url=jdbc:h2:mem:demooff;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"})
@ActiveProfiles("test")
@Transactional
class DemoAccountsDisabledTest {
    @Autowired private UserAccountRepository accounts;
    @Autowired private DefaultAccountService defaults;
    @Autowired private DemoDataInitializer demo;

    @Test
    void disabledDemoShouldNotCreateAccountsEvenWhenDatasetFlagIsTrue() {
        defaults.createMissingAccounts();
        demo.createDemoData();
        assertThat(accounts.count()).isZero();
    }

    @Test
    void disablingDemoShouldPreserveExistingAccounts() {
        accounts.save(new AcademicAdministrator("12345", "Existing admin", "existing-hash"));
        defaults.createMissingAccounts();
        demo.createDemoData();
        assertThat(accounts.count()).isEqualTo(1);
        assertThat(accounts.findByNumber("12345").orElseThrow().getPassword()).isEqualTo("existing-hash");
    }
}
