package com.example.demo;

import com.example.demo.model.Employee;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("Employee Repository Tests")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        // Arrange: Create a test employee
        testEmployee = new Employee();
        testEmployee.setName("John");
        testEmployee.setSurname("Doe");
        testEmployee.setEmail("john.doe@example.com");
    }

    @Test
    @DisplayName("Should save an employee successfully")
    void testSaveEmployee() {
        // Act
        Employee savedEmployee = employeeRepository.save(testEmployee);

        // Assert
        assertNotNull(savedEmployee);
        assertNotNull(savedEmployee.getId());
        assertEquals("John", savedEmployee.getName());
        assertEquals("Doe", savedEmployee.getSurname());
        assertEquals("john.doe@example.com", savedEmployee.getEmail());
    }

    @Test
    @DisplayName("Should find all employees")
    void testFindAllEmployees() {
        // Arrange
        Employee employee1 = new Employee();
        employee1.setName("John");
        employee1.setSurname("Doe");
        employee1.setEmail("john.doe@example.com");

        Employee employee2 = new Employee();
        employee2.setName("Jane");
        employee2.setSurname("Smith");
        employee2.setEmail("jane.smith@example.com");

        employeeRepository.save(employee1);
        employeeRepository.save(employee2);

        // Act
        List<Employee> employees = employeeRepository.findAll();

        // Assert
        assertNotNull(employees);
        assertEquals(2, employees.size());
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("John")));
        assertTrue(employees.stream().anyMatch(e -> e.getName().equals("Jane")));
    }

    @Test
    @DisplayName("Should find employee by ID")
    void testFindEmployeeById() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(testEmployee);
        Long employeeId = savedEmployee.getId();

        // Act
        Optional<Employee> foundEmployee = employeeRepository.findById(employeeId);

        // Assert
        assertTrue(foundEmployee.isPresent());
        assertEquals("John", foundEmployee.get().getName());
        assertEquals("Doe", foundEmployee.get().getSurname());
        assertEquals("john.doe@example.com", foundEmployee.get().getEmail());
    }

    @Test
    @DisplayName("Should return empty Optional when employee not found")
    void testFindEmployeeByIdNotFound() {
        // Act
        Optional<Employee> foundEmployee = employeeRepository.findById(999L);

        // Assert
        assertTrue(foundEmployee.isEmpty());
    }

    @Test
    @DisplayName("Should update an existing employee")
    void testUpdateEmployee() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(testEmployee);
        Long employeeId = savedEmployee.getId();

        // Act
        savedEmployee.setName("Jane");
        savedEmployee.setEmail("jane.doe@example.com");
        Employee updatedEmployee = employeeRepository.save(savedEmployee);

        // Assert
        assertEquals(employeeId, updatedEmployee.getId());
        assertEquals("Jane", updatedEmployee.getName());
        assertEquals("jane.doe@example.com", updatedEmployee.getEmail());
    }

    @Test
    @DisplayName("Should delete an employee by ID")
    void testDeleteEmployeeById() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(testEmployee);
        Long employeeId = savedEmployee.getId();

        // Act
        employeeRepository.deleteById(employeeId);

        // Assert
        Optional<Employee> deletedEmployee = employeeRepository.findById(employeeId);
        assertTrue(deletedEmployee.isEmpty());
    }

    @Test
    @DisplayName("Should delete an employee")
    void testDeleteEmployee() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(testEmployee);

        // Act
        employeeRepository.delete(savedEmployee);

        // Assert
        Optional<Employee> deletedEmployee = employeeRepository.findById(savedEmployee.getId());
        assertTrue(deletedEmployee.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when no employees exist")
    void testFindAllEmployeesEmpty() {
        // Act
        List<Employee> employees = employeeRepository.findAll();

        // Assert
        assertNotNull(employees);
        assertTrue(employees.isEmpty());
    }

    @Test
    @DisplayName("Should save multiple employees and retrieve them")
    void testSaveAndRetrieveMultipleEmployees() {
        // Arrange
        Employee employee1 = new Employee();
        employee1.setName("Alice");
        employee1.setSurname("Johnson");
        employee1.setEmail("alice@example.com");

        Employee employee2 = new Employee();
        employee2.setName("Bob");
        employee2.setSurname("Williams");
        employee2.setEmail("bob@example.com");

        // Act
        employeeRepository.save(employee1);
        employeeRepository.save(employee2);
        List<Employee> employees = employeeRepository.findAll();

        // Assert
        assertEquals(2, employees.size());
        assertEquals("Alice", employees.get(0).getName());
        assertEquals("Bob", employees.get(1).getName());
    }

    @Test
    @DisplayName("Should find employee by email successfully")
    void testFindEmployeeByEmail() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(testEmployee);

        // Act
        Optional<Employee> foundEmployee = employeeRepository.findByEmail("john.doe@example.com");

        // Assert
        assertTrue(foundEmployee.isPresent());
        assertEquals("John", foundEmployee.get().getName());
        assertEquals("john.doe@example.com", foundEmployee.get().getEmail());
        assertEquals(savedEmployee.getId(), foundEmployee.get().getId());
    }

    @Test
    @DisplayName("Should return empty Optional when email not found")
    void testFindEmployeeByEmailNotFound() {
        // Act
        Optional<Employee> foundEmployee = employeeRepository.findByEmail("nonexistent@example.com");

        // Assert
        assertTrue(foundEmployee.isEmpty());
    }

    @Test
    @DisplayName("Should find employee by email with special characters")
    void testFindEmployeeByEmailWithSpecialCharacters() {
        // Arrange
        Employee specialEmployee = new Employee();
        specialEmployee.setName("Jane");
        specialEmployee.setSurname("Smith");
        specialEmployee.setEmail("jane.smith+test@example.com");
        employeeRepository.save(specialEmployee);

        // Act
        Optional<Employee> foundEmployee = employeeRepository.findByEmail("jane.smith+test@example.com");

        // Assert
        assertTrue(foundEmployee.isPresent());
        assertEquals("jane.smith+test@example.com", foundEmployee.get().getEmail());
    }

    @Test
    @DisplayName("Should return empty Optional for null email")
    void testFindEmployeeByNullEmail() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            Optional<Employee> foundEmployee = employeeRepository.findByEmail(null);
            assertTrue(foundEmployee.isEmpty());
        });
    }
}
