package com.licitasec.app;

import com.licitasec.app.security.JwtService;
import com.licitasec.app.service.AuditService;
import com.licitasec.app.service.DocumentoService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentoPermissionsTest {

    private static final String LISTA = "/api/expedientes/2/documentos";
    private static final String DESCARGA = "/api/documentos/1/descarga";
    private static final String NOMBRE = "oferta.pdf";
    private static final String INTERNO = "11111111-2222-4333-8444-555555555555.pdf";
    private static final byte[] PDF = "%PDF-1.4\nPrueba AA1.2".getBytes(StandardCharsets.UTF_8);

    @Autowired private MockMvc mvc;
    @Autowired private JwtService jwt;

    @MockBean(name = "appJdbcTemplate") private JdbcTemplate db;
    @MockBean private DocumentoService documentos;
    @MockBean private AuditService auditoria;

    @BeforeEach
    void prepararDatos() {
        // El expediente simulado pertenece al cliente 1 y está asignado al gestor 2.
        Map<String, Object> expediente = Map.of("empresa_id", 1, "gestor_id", 2);
        Map<String, Object> documento = Map.of(
            "expediente_id", 2, "nombre_original", NOMBRE,
            "nombre_almacenado", INTERNO, "tipo_mime", "application/pdf"
        );
        when(db.queryForList(contains("FROM expedientes"), eq(2)))
            .thenReturn(List.of(expediente));
        when(db.queryForList(contains("FROM documentos"), eq(1)))
            .thenReturn(List.of(documento));
    }

    private String sesion(int id, String rol) {
        return "Bearer " + jwt.generarToken(id, "prueba" + id + "@licitasec.local", rol);
    }

    private MockMultipartFile archivo() {
        return new MockMultipartFile("archivo", NOMBRE, "application/pdf", PDF);
    }

    @Test
    void sinSesionNoPuedeSubirListarNiDescargar() throws Exception {
        mvc.perform(multipart(LISTA).file(archivo())).andExpect(status().isUnauthorized());
        mvc.perform(get(LISTA)).andExpect(status().isUnauthorized());
        mvc.perform(get(DESCARGA)).andExpect(status().isUnauthorized());
        verifyNoInteractions(documentos);
    }

    @Test
    void propietarioPuedeSubir() throws Exception {
        when(documentos.guardar(any(MultipartFile.class))).thenReturn(
            new DocumentoService.DocumentoGuardado(NOMBRE, INTERNO, "application/pdf", PDF.length)
        );
        when(db.queryForObject(contains("INSERT INTO documentos"), eq(Integer.class),
            eq(2), eq(1), eq(NOMBRE), eq(INTERNO), eq("application/pdf"), eq((long) PDF.length)))
            .thenReturn(1);

        mvc.perform(multipart(LISTA).file(archivo()).header("Authorization", sesion(1, "CLIENTE")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nombre").value(NOMBRE));
        verify(documentos).guardar(any(MultipartFile.class));
    }

    @ParameterizedTest
    @CsvSource({"2,GESTOR", "3,ADMIN", "4,CLIENTE"})
    void soloElPropietarioPuedeSubir(int id, String rol) throws Exception {
        mvc.perform(multipart(LISTA).file(archivo()).header("Authorization", sesion(id, rol)))
            .andExpect(status().isForbidden());
        verifyNoInteractions(documentos);
    }

    @ParameterizedTest
    @CsvSource({"1,CLIENTE", "2,GESTOR", "3,ADMIN"})
    void usuarioAutorizadoPuedeDescargar(int id, String rol) throws Exception {
        when(documentos.cargar(INTERNO)).thenReturn(new ByteArrayResource(PDF));
        mvc.perform(get(DESCARGA).header("Authorization", sesion(id, rol)))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/pdf"))
            .andExpect(content().bytes(PDF));
        verify(documentos).cargar(INTERNO);
    }

    @ParameterizedTest
    @CsvSource({"4,CLIENTE", "5,GESTOR"})
    void usuarioAjenoNoPuedeListarNiDescargar(int id, String rol) throws Exception {
        String token = sesion(id, rol);
        mvc.perform(get(LISTA).header("Authorization", token))
            .andExpect(status().isForbidden());
        mvc.perform(get(DESCARGA).header("Authorization", token))
            .andExpect(status().isNotFound());
        verifyNoInteractions(documentos);
        verify(auditoria).registrar("DESCARGAR_DOCUMENTO", "DENIED", String.valueOf(id), "1");
    }

    @Test
    void falloDeIntegridadDevuelveErrorControlado() throws Exception {
        when(documentos.cargar(INTERNO)).thenThrow(new SecurityException("Fallo de integridad"));
        mvc.perform(get(DESCARGA).header("Authorization", sesion(1, "CLIENTE")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("El documento no está disponible."));
        verify(documentos).cargar(INTERNO);
        verify(auditoria).registrar("DESCARGAR_DOCUMENTO", "ERROR", "1", "1");
    }
}
