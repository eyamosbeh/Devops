package tn.esprit.studentmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Classe de test unitaire pour StudentService
 * Utilise JUnit 5 et Mockito pour tester la logique métier
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires pour StudentService")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        // Initialisation des données de test avant chaque test
        student1 = new Student();
        student1.setIdStudent(1L);
        student1.setFirstName("Jean");
        student1.setLastName("Dupont");
        student1.setEmail("jean.dupont@example.com");
        student1.setPhone("0612345678");
        student1.setDateOfBirth(LocalDate.of(2000, 1, 15));
        student1.setAddress("123 Rue de Paris");

        student2 = new Student();
        student2.setIdStudent(2L);
        student2.setFirstName("Marie");
        student2.setLastName("Martin");
        student2.setEmail("marie.martin@example.com");
        student2.setPhone("0698765432");
        student2.setDateOfBirth(LocalDate.of(2001, 5, 20));
        student2.setAddress("456 Avenue des Champs");
    }

    @Test
    @DisplayName("Test getAllStudents - Doit retourner tous les étudiants")
    void testGetAllStudents_ShouldReturnAllStudents() {
        // Arrange (Préparation)
        List<Student> expectedStudents = Arrays.asList(student1, student2);
        when(studentRepository.findAll()).thenReturn(expectedStudents);

        // Act (Action)
        List<Student> actualStudents = studentService.getAllStudents();

        // Assert (Vérification)
        assertNotNull(actualStudents, "La liste ne doit pas être null");
        assertEquals(2, actualStudents.size(), "La liste doit contenir 2 étudiants");
        assertEquals(expectedStudents, actualStudents, "Les listes doivent être identiques");

        // Vérifier que la méthode du repository a été appelée une fois
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test getAllStudents - Doit retourner une liste vide")
    void testGetAllStudents_ShouldReturnEmptyList() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Student> actualStudents = studentService.getAllStudents();

        // Assert
        assertNotNull(actualStudents);
        assertTrue(actualStudents.isEmpty(), "La liste doit être vide");
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test getStudentById - Doit retourner l'étudiant existant")
    void testGetStudentById_WhenStudentExists_ShouldReturnStudent() {
        // Arrange
        Long studentId = 1L;
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student1));

        // Act
        Student actualStudent = studentService.getStudentById(studentId);

        // Assert
        assertNotNull(actualStudent, "L'étudiant ne doit pas être null");
        assertEquals(studentId, actualStudent.getIdStudent());
        assertEquals("Jean", actualStudent.getFirstName());
        assertEquals("Dupont", actualStudent.getLastName());
        verify(studentRepository, times(1)).findById(studentId);
    }

    @Test
    @DisplayName("Test getStudentById - Doit retourner null si l'étudiant n'existe pas")
    void testGetStudentById_WhenStudentDoesNotExist_ShouldReturnNull() {
        // Arrange
        Long studentId = 999L;
        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());

        // Act
        Student actualStudent = studentService.getStudentById(studentId);

        // Assert
        assertNull(actualStudent, "L'étudiant doit être null");
        verify(studentRepository, times(1)).findById(studentId);
    }

    @Test
    @DisplayName("Test saveStudent - Doit sauvegarder un nouvel étudiant")
    void testSaveStudent_ShouldSaveNewStudent() {
        // Arrange
        Student newStudent = new Student();
        newStudent.setFirstName("Pierre");
        newStudent.setLastName("Bernard");
        newStudent.setEmail("pierre.bernard@example.com");

        Student savedStudent = new Student();
        savedStudent.setIdStudent(3L);
        savedStudent.setFirstName("Pierre");
        savedStudent.setLastName("Bernard");
        savedStudent.setEmail("pierre.bernard@example.com");

        when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);

        // Act
        Student result = studentService.saveStudent(newStudent);

        // Assert
        assertNotNull(result, "L'étudiant sauvegardé ne doit pas être null");
        assertEquals(3L, result.getIdStudent());
        assertEquals("Pierre", result.getFirstName());
        assertEquals("Bernard", result.getLastName());
        verify(studentRepository, times(1)).save(newStudent);
    }

    @Test
    @DisplayName("Test saveStudent - Doit mettre à jour un étudiant existant")
    void testSaveStudent_ShouldUpdateExistingStudent() {
        // Arrange
        student1.setEmail("jean.nouveau@example.com");
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        // Act
        Student result = studentService.saveStudent(student1);

        // Assert
        assertNotNull(result);
        assertEquals("jean.nouveau@example.com", result.getEmail());
        verify(studentRepository, times(1)).save(student1);
    }

    @Test
    @DisplayName("Test saveStudent - Doit gérer les exceptions")
    void testSaveStudent_WhenExceptionOccurs_ShouldReturnNull() {
        // Arrange
        when(studentRepository.save(any(Student.class))).thenThrow(new RuntimeException("Erreur de base de données"));

        // Act
        Student result = studentService.saveStudent(student1);

        // Assert
        assertNull(result, "Le résultat doit être null en cas d'erreur");
        verify(studentRepository, times(1)).save(student1);
    }

    @Test
    @DisplayName("Test deleteStudent - Doit supprimer l'étudiant")
    void testDeleteStudent_ShouldDeleteStudent() {
        // Arrange
        Long studentId = 1L;
        doNothing().when(studentRepository).deleteById(studentId);

        // Act
        assertDoesNotThrow(() -> studentService.deleteStudent(studentId));

        // Assert
        verify(studentRepository, times(1)).deleteById(studentId);
    }

    @Test
    @DisplayName("Test deleteStudent - Doit gérer les exceptions lors de la suppression")
    void testDeleteStudent_WhenExceptionOccurs_ShouldHandleException() {
        // Arrange
        Long studentId = 1L;
        doThrow(new RuntimeException("Impossible de supprimer")).when(studentRepository).deleteById(studentId);

        // Act & Assert
        assertDoesNotThrow(() -> studentService.deleteStudent(studentId),
            "La méthode doit gérer l'exception sans la propager");
        verify(studentRepository, times(1)).deleteById(studentId);
    }

    @Test
    @DisplayName("Test saveStudent avec données complètes")
    void testSaveStudent_WithCompleteData_ShouldSaveAllFields() {
        // Arrange
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        // Act
        Student result = studentService.saveStudent(student1);

        // Assert
        assertNotNull(result);
        assertAll("Vérification de tous les champs",
            () -> assertEquals(1L, result.getIdStudent()),
            () -> assertEquals("Jean", result.getFirstName()),
            () -> assertEquals("Dupont", result.getLastName()),
            () -> assertEquals("jean.dupont@example.com", result.getEmail()),
            () -> assertEquals("0612345678", result.getPhone()),
            () -> assertEquals(LocalDate.of(2000, 1, 15), result.getDateOfBirth()),
            () -> assertEquals("123 Rue de Paris", result.getAddress())
        );
        verify(studentRepository, times(1)).save(student1);
    }
}

