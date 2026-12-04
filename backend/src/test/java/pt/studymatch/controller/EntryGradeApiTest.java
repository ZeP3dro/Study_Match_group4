package pt.studymatch.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 3 (#69): the entry grade is mandatory and goes from 100 to 200. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EntryGradeApiTest extends ApiTestSupport {

    @ParameterizedTest
    @ValueSource(ints = {100, 200})
    void shouldAcceptEntryGradeOnTheLimits(int entryGrade) throws Exception {
        mvc.perform(post("/students").session(signInAsAdministrator()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(studentWith(entryGrade)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.entryGrade").value(entryGrade));
    }

    @ParameterizedTest
    @ValueSource(ints = {99, 201})
    void shouldRejectEntryGradeOutsideTheLimits(int entryGrade) throws Exception {
        mvc.perform(post("/students").session(signInAsAdministrator()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(studentWith(entryGrade)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.entryGrade").value("A nota de ingresso tem de estar entre 100 e 200."));
    }

    @Test
    void shouldRejectStudentWithoutEntryGrade() throws Exception {
        mvc.perform(post("/students").session(signInAsAdministrator()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sem Nota\",\"firstEnrolmentYear\":2026}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.entryGrade").value("A nota de ingresso é obrigatória."));
    }

    private String studentWith(int entryGrade) {
        return "{\"name\":\"Aluno Teste\",\"firstEnrolmentYear\":2026,\"entryGrade\":" + entryGrade + "}";
    }
}
