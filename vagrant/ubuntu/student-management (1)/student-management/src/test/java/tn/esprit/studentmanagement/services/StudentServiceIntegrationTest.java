package tn.esprit.studentmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration pour StudentService
 * Utilise SpringBootTest pour tester avec le contexte Spring complet
 * et une base de données en mémoire (H2)
 */
@SpringBootTest
@Transactional  // Rollback après chaque test
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class StudentServiceIntegrationTest {

    @Autowired
    private IStudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        // Nettoyer la base de données avant chaque test
        studentRepository.deleteAll();
    }

    @Test
    void testSaveAndRetrieveStudent_IntegrationTest() {
        // Arrange
        Student student = new Student();
        student.setFirstName("Alice");
        student.setLastName("Wonderland");
        student.setEmail("alice@example.com");
        student.setPhone("0612345678");
        student.setDateOfBirth(LocalDate.of(2000, 3, 15));
        student.setAddress("123 Fantasy Street");

        // Act - Sauvegarder l'étudiant
        Student savedStudent = studentService.saveStudent(student);
        assertNotNull(savedStudent.getIdStudent());

        // Act - Récupérer l'étudiant
        Student retrievedStudent = studentService.getStudentById(savedStudent.getIdStudent());

        // Assert
        assertNotNull(retrievedStudent);
        assertEquals("Alice", retrievedStudent.getFirstName());
        assertEquals("Wonderland", retrievedStudent.getLastName());
        assertEquals("alice@example.com", retrievedStudent.getEmail());
    }

    @Test
    void testGetAllStudents_IntegrationTest() {
        // Arrange - Créer plusieurs étudiants
        Student student1 = createStudent("Bob", "Builder", "bob@example.com");
        Student student2 = createStudent("Charlie", "Chaplin", "charlie@example.com");
        Student student3 = createStudent("Diana", "Prince", "diana@example.com");

        studentService.saveStudent(student1);
        studentService.saveStudent(student2);
        studentService.saveStudent(student3);

        // Act
        List<Student> allStudents = studentService.getAllStudents();

        // Assert
        assertNotNull(allStudents);
        assertEquals(3, allStudents.size());
    }

    @Test
    void testUpdateStudent_IntegrationTest() {
        // Arrange - Créer et sauvegarder un étudiant
        Student student = createStudent("Eve", "Adams", "eve@example.com");
        Student savedStudent = studentService.saveStudent(student);
        Long studentId = savedStudent.getIdStudent();

        // Act - Modifier l'étudiant
        savedStudent.setEmail("eve.new@example.com");
        savedStudent.setPhone("0698765432");
        studentService.saveStudent(savedStudent);

        // Assert - Vérifier les modifications
        Student updatedStudent = studentService.getStudentById(studentId);
        assertEquals("eve.new@example.com", updatedStudent.getEmail());
        assertEquals("0698765432", updatedStudent.getPhone());
    }

    @Test
    void testDeleteStudent_IntegrationTest() {
        // Arrange - Créer et sauvegarder un étudiant
        Student student = createStudent("Frank", "Sinatra", "frank@example.com");
        Student savedStudent = studentService.saveStudent(student);
        Long studentId = savedStudent.getIdStudent();

        // Vérifier que l'étudiant existe
        assertNotNull(studentService.getStudentById(studentId));

        // Act - Supprimer l'étudiant
        studentService.deleteStudent(studentId);

        // Assert - Vérifier que l'étudiant n'existe plus
        Student deletedStudent = studentService.getStudentById(studentId);
        assertNull(deletedStudent);
    }

    @Test
    void testSaveMultipleStudents_IntegrationTest() {
        // Arrange
        Student student1 = createStudent("Grace", "Hopper", "grace@example.com");
        Student student2 = createStudent("Alan", "Turing", "alan@example.com");

        // Act
        studentService.saveStudent(student1);
        studentService.saveStudent(student2);

        // Assert
        List<Student> students = studentService.getAllStudents();
        assertEquals(2, students.size());

        boolean graceFound = students.stream()
            .anyMatch(s -> s.getFirstName().equals("Grace"));
        boolean alanFound = students.stream()
            .anyMatch(s -> s.getFirstName().equals("Alan"));

        assertTrue(graceFound, "Grace devrait être dans la liste");
        assertTrue(alanFound, "Alan devrait être dans la liste");
    }

    /**
     * Méthode utilitaire pour créer un étudiant
     */
    private Student createStudent(String firstName, String lastName, String email) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone("0600000000");
        student.setDateOfBirth(LocalDate.of(2000, 1, 1));
        student.setAddress("Test Address");
        return student;
    }
}

