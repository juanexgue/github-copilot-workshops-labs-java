package com.example.demo;

import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Service Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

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

    // ============ POSITIVE SCENARIOS ============

    @Test
    @DisplayName("Should save employee successfully")
    void testSaveEmployee() {
        // Arrange
        Employee newEmployee = new Employee();
        newEmployee.setName("Jane");
        newEmployee.setSurname("Smith");
        newEmployee.setEmail("jane.smith@example.com");

        Employee savedEmployee = new Employee();
        savedEmployee.setId(2L);
        savedEmployee.setName("Jane");
        savedEmployee.setSurname("Smith");
        savedEmployee.setEmail("jane.smith@example.com");

        when(employeeRepository.save(newEmployee)).thenReturn(savedEmployee);

        // Act
        Employee result = employeeService.saveEmployee(newEmployee);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Jane", result.getName());
        assertEquals("jane.smith@example.com", result.getEmail());
        verify(employeeRepository, times(1)).save(newEmployee);
    }

    @Test
    @DisplayName("Should retrieve all employees successfully")
    void testGetAllEmployees() {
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
        when(employeeRepository.findAll()).thenReturn(employees);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getName());
        assertEquals("Jane", result.get(1).getName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should retrieve employee by ID successfully")
    void testGetEmployeeById() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act
        Employee result = employeeService.getEmployeeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John", result.getName());
        assertEquals("john.doe@example.com", result.getEmail());
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should delete employee successfully")
    void testDeleteEmployee() {
        // Arrange
        Long employeeId = 1L;
        doNothing().when(employeeRepository).deleteById(employeeId);

        // Act
        employeeService.deleteEmployee(employeeId);

        // Assert
        verify(employeeRepository, times(1)).deleteById(employeeId);
    }

    @Test
    @DisplayName("Should return all employees as empty list")
    void testGetAllEmployeesEmpty() {
        // Arrange
        when(employeeRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(employeeRepository, times(1)).findAll();
    }

    // ============ NEGATIVE SCENARIOS ============

    @Test
    @DisplayName("Should return null when employee not found by ID")
    void testGetEmployeeByIdNotFound() {
        // Arrange
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Employee result = employeeService.getEmployeeById(999L);

        // Assert
        assertNull(result);
        verify(employeeRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should handle null employee on save")
    void testSaveNullEmployee() {
        // Arrange
        when(employeeRepository.save(null)).thenThrow(new IllegalArgumentException("Employee cannot be null"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> employeeService.saveEmployee(null));
        verify(employeeRepository, times(1)).save(null);
    }

    @Test
    @DisplayName("Should handle repository exception on getAllEmployees")
    void testGetAllEmployeesRepositoryException() {
        // Arrange
        when(employeeRepository.findAll()).thenThrow(new RuntimeException("Database connection error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeService.getAllEmployees());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should handle repository exception on deleteEmployee")
    void testDeleteEmployeeRepositoryException() {
        // Arrange
        Long employeeId = 1L;
        doThrow(new RuntimeException("Database error")).when(employeeRepository).deleteById(employeeId);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeService.deleteEmployee(employeeId));
        verify(employeeRepository, times(1)).deleteById(employeeId);
    }

    @Test
    @DisplayName("Should verify repository is called correct number of times")
    void testMultipleCallsToRepository() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // Act
        employeeService.getEmployeeById(1L);
        employeeService.getEmployeeById(1L);
        employeeService.getEmployeeById(1L);

        // Assert
        verify(employeeRepository, times(3)).findById(1L);
    }

    @Test
    @DisplayName("Should verify repository is never called for specific scenario")
    void testVerifyNoInteractionWithRepository() {
        // Act
        List<Employee> result = new java.util.ArrayList<>();

        // Assert
        verifyNoInteractions(employeeRepository);
    }

    @Test
    @DisplayName("Should retrieve employee by email successfully")
    void testGetEmployeeByEmail() {
        // Arrange
        when(employeeRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testEmployee));

        // Act
        Employee result = employeeService.getEmployeeByEmail("john.doe@example.com");

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John", result.getName());
        assertEquals("john.doe@example.com", result.getEmail());
        verify(employeeRepository, times(1)).findByEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Should return null when employee email not found")
    void testGetEmployeeByEmailNotFound() {
        // Arrange
        when(employeeRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        // Act
        Employee result = employeeService.getEmployeeByEmail("notfound@example.com");

        // Assert
        assertNull(result);
        verify(employeeRepository, times(1)).findByEmail("notfound@example.com");
    }

    @Test
    @DisplayName("Should handle repository exception when searching by email")
    void testGetEmployeeByEmailRepositoryException() {
        // Arrange
        when(employeeRepository.findByEmail("error@example.com")).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> employeeService.getEmployeeByEmail("error@example.com"));
        verify(employeeRepository, times(1)).findByEmail("error@example.com");
    }

    @Test
    @DisplayName("Should find employee by email with special characters")
    void testGetEmployeeByEmailSpecialCharacters() {
        // Arrange
        Employee specialEmployee = new Employee();
        specialEmployee.setId(2L);
        specialEmployee.setName("Jane");
        specialEmployee.setEmail("jane+test@example.com");
        when(employeeRepository.findByEmail("jane+test@example.com")).thenReturn(Optional.of(specialEmployee));

        // Act
        Employee result = employeeService.getEmployeeByEmail("jane+test@example.com");

        // Assert
        assertNotNull(result);
        assertEquals("jane+test@example.com", result.getEmail());
        verify(employeeRepository, times(1)).findByEmail("jane+test@example.com");
    }
}
