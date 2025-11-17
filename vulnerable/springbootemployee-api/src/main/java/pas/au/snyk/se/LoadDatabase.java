package pas.au.snyk.se;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import pas.au.snyk.se.domain.Employee;
import pas.au.snyk.se.repository.EmployeeRestResource;

import java.util.Arrays;
import java.util.List;

/**
 * Database initialization configuration for preloading sample employee data.
 * This class is responsible for populating the database with initial test data
 * when the application starts up.
 */
@Slf4j
@Configuration
@Profile({"dev", "test"}) // Only load sample data in development/test environments
public class LoadDatabase {

    private static final String PRELOAD_LOG_MESSAGE = "Preloaded employee: {}";
    private static final String INITIALIZATION_START = "Starting database initialization with sample employee data";
    private static final String INITIALIZATION_COMPLETE = "Database initialization completed successfully. Loaded {} employees";
    private static final String INITIALIZATION_ERROR = "Error occurred during database initialization";

    /**
     * Creates sample employee data for database initialization.
     * 
     * @return List of sample employees
     */
    private List<Employee> createSampleEmployees() {
        return Arrays.asList(
            new Employee("pas", "M", "HR"),
            new Employee("lucia", "F", "MARKETING"),
            new Employee("lucas", "M", "LEGAL"),
            new Employee("maria", "F", "ENGINEERING"), // Fixed duplicate and added variety
            new Employee("john", "M", "FINANCE")
        );
    }

    /**
     * Initializes the database with sample employee data.
     * This bean will be executed after the application context is loaded.
     * 
     * @param employeeRestResource the employee repository for data persistence
     * @return CommandLineRunner that performs the database initialization
     */
    @Bean
    public CommandLineRunner initDB(EmployeeRestResource employeeRestResource) {
        return args -> {
            try {
                log.info(INITIALIZATION_START);
                
                List<Employee> sampleEmployees = createSampleEmployees();
                int loadedCount = 0;
                
                for (Employee employee : sampleEmployees) {
                    try {
                        Employee savedEmployee = employeeRestResource.save(employee);
                        log.debug(PRELOAD_LOG_MESSAGE, savedEmployee);
                        loadedCount++;
                    } catch (Exception e) {
                        log.warn("Failed to save employee: {}. Error: {}", employee, e.getMessage());
                    }
                }
                
                log.info(INITIALIZATION_COMPLETE, loadedCount);
                
            } catch (Exception e) {
                log.error(INITIALIZATION_ERROR, e);
                // Don't rethrow - allow application to start even if sample data loading fails
            }
        };
    }
}