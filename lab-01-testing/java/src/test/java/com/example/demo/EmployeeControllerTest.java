package com.example.demo;

import com.example.demo.controller.EmployeeController;
import com.example.demo.model.Employee;
import com.example.demo.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;

@WebMvcTest(EmployeeController.class)
@DisplayName("Employee Controller Tests")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        // Arrange: Create test employee
        testEmployee = new Employee();
        testEmployee.setId(1L);
        testEmployee.setName("John");
        testEmployee.setSurname("Doe");
        testEmployee.setEmail("john.doe@example.com");
    }

    // ============ GET /api/employees ============

    @Test
    @DisplayName("Should return all employees with status 200")
    void testGetAllEmployees() throws Exception {
        // Arrange
        Employee employee1 = new Employee();
        employee1.setId(1L);
        employee1.setName("John");
        employee1.setSurname("Doe");
        employee1.setEmail("john.doe@example.com");

        Employee employee2 = new Employee();
        employee2.setId(2L);
        employee2.setName("Jane");
        employee2.setSurname("Smith");
        employee2.setEmail("jane.smith@example.com");

        List<Employee> employees = Arrays.asList(employee1, employee2);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        // Act & Assert
        mockMvc.perform(get("/api/employees")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("John")))
                .andExpect(jsonPath("$[0].surname", is("Doe")))
                .andExpect(jsonPath("$[0].email", is("john.doe@example.com")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Jane")))
                .andExpect(jsonPath("$[1].surname", is("Smith")))
                .andExpect(jsonPath("$[1].email", is("jane.smith@example.com")));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    @DisplayName("Should return empty list when no employees exist")
    void testGetAllEmployeesEmpty() throws Exception {
        // Arrange
        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/employees")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(employeeService, times(1)).getAllEmployees();
    }

    // ============ GET /api/employees/{id} ============

    @Test
    @DisplayName("Should return employee by ID with status 200")
    void testGetEmployeeById() throws Exception {
        // Arrange
        when(employeeService.getEmployeeById(1L)).thenReturn(testEmployee);

        // Act & Assert
        mockMvc.perform(get("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John")))
                .andExpect(jsonPath("$.surname", is("Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("Should return 404 when employee not found by ID")
    void testGetEmployeeByIdNotFound() throws Exception {
        // Arrange
        when(employeeService.getEmployeeById(999L)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/employees/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(employeeService, times(1)).getEmployeeById(999L);
    }

    // ============ POST /api/employees ============

    @Test
    @DisplayName("Should create employee and return status 201")
    void testCreateEmployee() throws Exception {
        // Arrange
        Employee newEmployee = new Employee();
        newEmployee.setName("Alice");
        newEmployee.setSurname("Johnson");
        newEmployee.setEmail("alice.johnson@example.com");

        Employee createdEmployee = new Employee();
        createdEmployee.setId(3L);
        createdEmployee.setName("Alice");
        createdEmployee.setSurname("Johnson");
        createdEmployee.setEmail("alice.johnson@example.com");

        when(employeeService.saveEmployee(any(Employee.class))).thenReturn(createdEmployee);

        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.name", is("Alice")))
                .andExpect(jsonPath("$.surname", is("Johnson")))
                .andExpect(jsonPath("$.email", is("alice.johnson@example.com")));

        verify(employeeService, times(1)).saveEmployee(any(Employee.class));
    }

    @Test
    @DisplayName("Should create employee with valid JSON payload and return status 201")
    void testCreateEmployeeWithValidPayload() throws Exception {
        // Arrange
        String employeeJson = "{\"name\":\"Bob\",\"surname\":\"Williams\",\"email\":\"bob@example.com\"}";

        Employee createdEmployee = new Employee();
        createdEmployee.setId(4L);
        createdEmployee.setName("Bob");
        createdEmployee.setSurname("Williams");
        createdEmployee.setEmail("bob@example.com");

        when(employeeService.saveEmployee(any(Employee.class))).thenReturn(createdEmployee);

        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(4)))
                .andExpect(jsonPath("$.name", is("Bob")))
                .andExpect(jsonPath("$.email", is("bob@example.com")));

        verify(employeeService, times(1)).saveEmployee(any(Employee.class));
    }

    // ============ PUT /api/employees/{id} ============

    @Test
    @DisplayName("Should update employee and return status 200")
    void testUpdateEmployee() throws Exception {
        // Arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setId(1L);
        updatedEmployee.setName("John");
        updatedEmployee.setSurname("Smith");
        updatedEmployee.setEmail("john.smith@example.com");

        when(employeeService.getEmployeeById(1L)).thenReturn(testEmployee);
        when(employeeService.saveEmployee(any(Employee.class))).thenReturn(updatedEmployee);

        // Act & Assert
        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedEmployee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John")))
                .andExpect(jsonPath("$.surname", is("Smith")))
                .andExpect(jsonPath("$.email", is("john.smith@example.com")));

        verify(employeeService, times(1)).getEmployeeById(1L);
        verify(employeeService, times(1)).saveEmployee(any(Employee.class));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent employee")
    void testUpdateEmployeeNotFound() throws Exception {
        // Arrange
        Employee updateData = new Employee();
        updateData.setName("Jane");
        updateData.setSurname("Doe");
        updateData.setEmail("jane.doe@example.com");

        when(employeeService.getEmployeeById(999L)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(put("/api/employees/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isNotFound());

        verify(employeeService, times(1)).getEmployeeById(999L);
    }

    // ============ DELETE /api/employees/{id} ============

    @Test
    @DisplayName("Should delete employee and return status 200")
    void testDeleteEmployee() throws Exception {
        // Arrange
        doNothing().when(employeeService).deleteEmployee(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    @DisplayName("Should handle content type application/json")
    void testContentTypeIsApplicationJson() throws Exception {
        // Arrange
        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList(testEmployee));

        // Act & Assert
        mockMvc.perform(get("/api/employees")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(employeeService, times(1)).getAllEmployees();
    }

    // ============ GET /api/employees/email/{email} ============

    @Test
    @DisplayName("Should return employee by email with status 200")
    void testGetEmployeeByEmail() throws Exception {
        // Arrange
        when(employeeService.getEmployeeByEmail("john.doe@example.com")).thenReturn(testEmployee);

        // Act & Assert
        mockMvc.perform(get("/api/employees/email/john.doe@example.com")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John")))
                .andExpect(jsonPath("$.surname", is("Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        verify(employeeService, times(1)).getEmployeeByEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Should return 404 when employee email not found")
    void testGetEmployeeByEmailNotFound() throws Exception {
        // Arrange
        when(employeeService.getEmployeeByEmail("notfound@example.com")).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/employees/email/notfound@example.com")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(employeeService, times(1)).getEmployeeByEmail("notfound@example.com");
    }

    @Test
    @DisplayName("Should find employee by email with special characters")
    void testGetEmployeeByEmailSpecialCharacters() throws Exception {
        // Arrange
        Employee specialEmployee = new Employee();
        specialEmployee.setId(2L);
        specialEmployee.setName("Jane");
        specialEmployee.setEmail("jane+test@example.com");
        when(employeeService.getEmployeeByEmail("jane+test@example.com")).thenReturn(specialEmployee);

        // Act & Assert
        mockMvc.perform(get("/api/employees/email/jane+test@example.com")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("jane+test@example.com")));

        verify(employeeService, times(1)).getEmployeeByEmail("jane+test@example.com");
    }
}
