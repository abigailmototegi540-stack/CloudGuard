package bw.cloudguard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StatusControllerTest {
    @Autowired MockMvc mvc;
    @Test void anonymousRedirects() throws Exception { mvc.perform(get("/")).andExpect(status().is3xxRedirection()); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="CLIENT") void clientCannotAccessAdmin() throws Exception { mvc.perform(get("/admin/status")).andExpect(status().isForbidden()); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="ADMIN") void adminCanAccessAdmin() throws Exception { mvc.perform(get("/admin/status").sessionAttr("adminVerified","user")).andExpect(status().isOk()); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="ADMIN") void unverifiedAdminRedirects() throws Exception { mvc.perform(get("/admin/status")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/verify-admin")); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="ADMIN") void unverifiedAdminCannotAccessOtherProtectedRoutes() throws Exception { mvc.perform(get("/api/status")).andExpect(redirectedUrl("/verify-admin")); }

    @Test @org.springframework.security.test.context.support.WithMockUser(roles="CLIENT") void clientDashboardAvailable() throws Exception { mvc.perform(get("/client/dashboard")).andExpect(status().isOk()).andExpect(view().name("client-dashboard")); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="CLIENT") void clientCannotAccessAdminDashboard() throws Exception { mvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden()); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="ADMIN") void adminCannotAccessClientDashboard() throws Exception { mvc.perform(get("/client/dashboard").sessionAttr("adminVerified","user")).andExpect(status().isForbidden()); }
    @Test @org.springframework.security.test.context.support.WithMockUser(roles="ADMIN") void verifiedAdminDashboardAvailable() throws Exception { mvc.perform(get("/admin/dashboard").sessionAttr("adminVerified","user")).andExpect(status().isOk()).andExpect(view().name("monitoring")); }
    @Test @org.springframework.security.test.context.support.WithMockUser void statusReportsUp() throws Exception {
        mvc.perform(get("/api/status")).andExpect(status().isOk())
           .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test @org.springframework.security.test.context.support.WithMockUser void homepageIsAvailable() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }
}
