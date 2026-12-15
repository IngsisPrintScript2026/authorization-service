package com.ingsis.permission.authSecurityConfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:security",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
            "AUTH0_ISSUER_URI=https://issuer.test/",
            "AUTH0_AUDIENCE=aud"
        })
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired private MockMvc mvc;

    @MockBean private JwtDecoder jwtDecoder;

    @Test
    void endpointsStillNeedAToken() throws Exception {
        mvc.perform(get("/permissions").param("snippetId", "x"))
                .andExpect(status().isUnauthorized());
    }
}
