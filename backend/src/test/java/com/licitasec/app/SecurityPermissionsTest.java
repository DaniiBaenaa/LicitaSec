package com.licitasec.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityPermissionsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(
        username = "empresa@licitasec.local",
        roles = "CLIENTE"
    )
    void clienteNoPuedeCambiarEstadoDeExpediente() throws Exception {
        mockMvc.perform(
                patch("/api/expedientes/1/estado")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"estado\":\"ADJUDICADO\"}")
            )
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(
        username = "tecnico@licitasec.local",
        roles = "GESTOR"
    )
    void gestorNoPuedeVerLogsDeAuditoria() throws Exception {
        mockMvc.perform(
                get("/api/audit/logs")
            )
            .andExpect(status().isForbidden());
    }

    @Test
    void usuarioNoAutenticadoNoPuedeCerrarSesion() throws Exception {
        mockMvc.perform(
                post("/api/auth/logout")
            )
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(
        username = "empresa@licitasec.local",
        roles = "CLIENTE"
    )
    void usuarioAutenticadoPuedeCerrarSesion() throws Exception {
        mockMvc.perform(
                post("/api/auth/logout")
            )
            .andExpect(status().isOk());
    }
}