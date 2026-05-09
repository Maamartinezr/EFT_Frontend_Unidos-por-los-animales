package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InvoiceControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    //  GET ALL OK
    @Test
    void shouldGetInvoices() throws Exception {
        when(backendService.getInvoices("valid-token"))
                .thenReturn(List.of(Map.of("id", 1)));

        mockMvc.perform(get("/api/invoices")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    //  LISTA VACÍA
    @Test
    void shouldReturnEmptyList() throws Exception {
        when(backendService.getInvoices("valid-token"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/invoices")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    //  ERROR CONTROLADO (HttpStatusCodeException)
    @Test
    void shouldHandleHttpError() throws Exception {
        when(backendService.getInvoices("valid-token"))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/invoices")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isNotFound());
    }

    //  BACKEND CAÍDO
    @Test
    void shouldHandleBackendDown() throws Exception {
        when(backendService.getInvoices("valid-token"))
                .thenThrow(new ResourceAccessException("Backend down"));

        mockMvc.perform(get("/api/invoices")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isServiceUnavailable());
    }

    //  GET BY ID
    @Test
    void shouldGetById() throws Exception {
        when(backendService.getInvoiceById("valid-token", 1L))
                .thenReturn(Map.of("id", 1));

        mockMvc.perform(get("/api/invoices/1")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    //  NULL → el controller devuelve 200 igual
    @Test
    void shouldReturnNullButStill200() throws Exception {
        when(backendService.getInvoiceById("valid-token", 1L))
                .thenReturn(null);

        mockMvc.perform(get("/api/invoices/1")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    //  GET POR APPOINTMENT
    @Test
    void shouldGetByAppointment() throws Exception {
        when(backendService.getInvoiceByAppointmentId("valid-token", 10L))
                .thenReturn(Map.of("id", 1));

        mockMvc.perform(get("/api/invoices/appointment/10")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    //  NULL → sigue siendo 200
    @Test
    void shouldReturnNullAppointment200() throws Exception {
        when(backendService.getInvoiceByAppointmentId("valid-token", 10L))
                .thenReturn(null);

        mockMvc.perform(get("/api/invoices/appointment/10")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    //  CREATE OK
    @Test
    void shouldCreateInvoice() throws Exception {
        when(backendService.createInvoice(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyMap()
        )).thenReturn(Map.of("id", 1));

        mockMvc.perform(post("/api/invoices/appointments/10")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());
    }

    //  ERROR CONTROLADO EN CREATE
    @Test
    void shouldHandleCreateHttpError() throws Exception {
        when(backendService.createInvoice(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyMap()
        )).thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/api/invoices/appointments/10")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    //  BACKEND CAÍDO EN CREATE
    @Test
    void shouldHandleCreateBackendDown() throws Exception {
        when(backendService.createInvoice(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyMap()
        )).thenThrow(new ResourceAccessException("down"));

        mockMvc.perform(post("/api/invoices/appointments/10")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isServiceUnavailable());
    }

    // SIN TOKEN
    @Test
    void shouldRequireToken() throws Exception {
        mockMvc.perform(get("/api/invoices"))
                .andExpect(status().isUnauthorized());
    }
}