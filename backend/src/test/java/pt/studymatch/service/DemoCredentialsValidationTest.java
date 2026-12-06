package pt.studymatch.service;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import pt.studymatch.domain.AcademicYear;
import pt.studymatch.repository.UserAccountRepository;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DemoCredentialsValidationTest {
    private final UserAccountRepository accounts = mock(UserAccountRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AcademicYearService years = mock(AcademicYearService.class);

    @Test
    void shouldEncodeTheConfiguredCredentialsForEachRole() {
        when(accounts.findByNumber(anyString())).thenReturn(Optional.empty());
        when(encoder.encode(anyString())).thenReturn("encoded-fixture");
        when(years.current()).thenReturn(AcademicYear.startingIn(2026));

        new DefaultAccountService(accounts, encoder, years, true,
                "admin-fixture-value", "teacher-fixture-value", "student-fixture-value").createMissingAccounts();

        verify(encoder).encode("admin-fixture-value");
        verify(encoder).encode("teacher-fixture-value");
        verify(encoder).encode("student-fixture-value");
    }

    @Test
    void missingCredentialShouldFailInsteadOfCreatingAnEmptyPasswordAccount() {
        when(accounts.findByNumber("12345")).thenReturn(Optional.empty());
        DefaultAccountService defaults = new DefaultAccountService(accounts, encoder, years, true,
                " ", "teacher-fixture-value", "student-fixture-value");

        assertThatThrownBy(defaults::createMissingAccounts)
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("DEMO_ADMIN_PASSWORD");
        verifyNoInteractions(encoder);
    }
}
