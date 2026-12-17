
package com.ashkan.social.security;

import com.ashkan.social.service.UserSessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationGateTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserSessionService sessions;

    @BeforeEach
    void configureActiveTestSessions() {
        when(sessions.isActive(anyString())).thenReturn(true);
    }

    @Test
    void visitorIsSentToLoginPage() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login.html"));
    }

    @Test
    void visitorSeesDedicatedLoginPage() throws Exception {
        mvc.perform(get("/login.html"))
                .andExpect(status().isOk());
    }

    @Test
    void visitorCannotOpenSocialWorkspace() throws Exception {
        mvc.perform(get("/app.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void visitorCannotReadPrivateFeedApi() throws Exception {
        mvc.perform(get("/api/feed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedVisitorIsRedirectedAwayFromLoginPage() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 1L);

        mvc.perform(get("/login.html").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app.html"));
    }

    @Test
    void authenticatedRootRouteOpensWorkspace() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 1L);

        mvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app.html"));
    }

    @Test
    void authenticatedSessionCanOpenWorkspace() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", 1L);

        mvc.perform(get("/app.html").session(session))
                .andExpect(status().isOk());
    }
}
