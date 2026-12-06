package pt.studymatch.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.domain.AcademicAdministrator;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.Teacher;
import pt.studymatch.domain.UserAccount;
import pt.studymatch.enums.Role;
import pt.studymatch.repository.UserAccountRepository;

@Service
public class DefaultAccountService {

    private final UserAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AcademicYearService academicYearService;
    private final boolean demoEnabled;
    private final String administratorPassword;
    private final String teacherPassword;
    private final String studentPassword;

    public DefaultAccountService(UserAccountRepository accountRepository, PasswordEncoder passwordEncoder,
            AcademicYearService academicYearService,
            @Value("${studymatch.demo-enabled:true}") boolean demoEnabled,
            @Value("${studymatch.demo-passwords.administrator:}") String administratorPassword,
            @Value("${studymatch.demo-passwords.teacher:}") String teacherPassword,
            @Value("${studymatch.demo-passwords.student:}") String studentPassword) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.academicYearService = academicYearService;
        this.demoEnabled = demoEnabled;
        this.administratorPassword = administratorPassword;
        this.teacherPassword = teacherPassword;
        this.studentPassword = studentPassword;
    }

    @Transactional
    public void createMissingAccounts() {
        if (!demoEnabled) {
            return;
        }
        // Cria apenas as contas iniciais que ainda não existem.
        createAdministrator();
        createTeacher();
        createStudent();
    }

    private void createAdministrator() {
        if (accountExists("12345", Role.ACADEMIC_ADMINISTRATOR)) {
            return;
        }
        String password = encodeDemoPassword(administratorPassword);
        AcademicAdministrator administrator = new AcademicAdministrator("12345", "Administrador", password);
        accountRepository.save(administrator);
    }

    private void createTeacher() {
        if (accountExists("23456", Role.TEACHER)) {
            return;
        }
        String password = encodeDemoPassword(teacherPassword);
        Teacher teacher = new Teacher("23456", "Docente", password, "Departamento de Informática");
        accountRepository.save(teacher);
    }

    private void createStudent() {
        if (accountExists("34567", Role.STUDENT)) {
            return;
        }
        String password = encodeDemoPassword(studentPassword);
        int year = academicYearService.current().getStartYear();
        Student student = new Student("34567", "Estudante", password, year, 152);
        accountRepository.save(student);
    }

    private String encodeDemoPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Configura as passwords de demonstração em demo-local.properties "
                    + "ou nas variáveis DEMO_ADMIN_PASSWORD, DEMO_TEACHER_PASSWORD e DEMO_STUDENT_PASSWORD.");
        }
        return passwordEncoder.encode(password);
    }

    private boolean accountExists(String number, Role expectedRole) {
        // Preserva os dados e a palavra-passe das contas existentes.
        Optional<UserAccount> account = accountRepository.findByNumber(number);
        if (account.isEmpty()) {
            return false;
        }
        if (account.get().getRole() != expectedRole) {
            throw new IllegalStateException("O número " + number + " já pertence a outro perfil.");
        }
        return true;
    }
}
