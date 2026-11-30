package pt.studymatch.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Helpers shared by the Sprint 3 API tests: sign in and read the JSON of a response.
 */
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected ObjectMapper json;

    protected MockHttpSession signIn(String number, String password) throws Exception {
        String credentials = "{\"email\":\"" + number + "\",\"password\":\"" + password + "\"}";
        MvcResult result = mvc.perform(post("/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    protected MockHttpSession signInAsAdministrator() throws Exception {
        return signIn("12345", "admin");
    }

    protected MockHttpSession signInAsTeacher() throws Exception {
        return signIn("23456", "teacher");
    }

    protected MockHttpSession signInAsStudent() throws Exception {
        return signIn("34567", "students");
    }

    protected JsonNode bodyOf(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }
}
