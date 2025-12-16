package tn.esprit.studentmanagement.controllers;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.services.IStudentService;

import java.util.Collections;
import java.util.List;

// Import Log4j
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "http://localhost:4200")
@AllArgsConstructor
public class StudentController {

    // Création du logger
    private static final Logger logger = LogManager.getLogger(StudentController.class);

    IStudentService studentService;

    @GetMapping("/getAllStudents")
    public List<Student> getAllStudents() {
        logger.info("Requête GET reçue pour récupérer tous les étudiants");
        try {
            List<Student> students = studentService.getAllStudents();
            logger.info("Nombre d'étudiants récupérés : " + students.size());
            return students;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de tous les étudiants", e);
            return Collections.emptyList();
        }
    }

    @GetMapping("/getStudent/{id}")
    public Student getStudent(@PathVariable Long id) {
        logger.info("Requête GET reçue pour récupérer l'étudiant avec l'id : " + id);
        try {
            Student student = studentService.getStudentById(id);
            if (student != null) {
                logger.debug("Étudiant trouvé : " + student.getFirstName() + " " + student.getLastName());
            } else {
                logger.warn("Aucun étudiant trouvé avec l'id : " + id);
            }
            return student;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'étudiant avec l'id : " + id, e);
            return null;
        }
    }

    @PostMapping("/createStudent")
    public Student createStudent(@RequestBody Student student) {
        logger.info("Requête POST reçue pour créer un nouvel étudiant : " + student.getFirstName() + " " + student.getLastName());
        try {
            Student createdStudent = studentService.saveStudent(student);
            logger.info("Étudiant créé avec succès avec l'id : " + createdStudent.getIdStudent());
            return createdStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la création de l'étudiant", e);
            return null;
        }
    }

    @PutMapping("/updateStudent")
    public Student updateStudent(@RequestBody Student student) {
        logger.info("Requête PUT reçue pour mettre à jour l'étudiant avec l'id : " + student.getIdStudent());
        try {
            Student updatedStudent = studentService.saveStudent(student);
            logger.info("Étudiant mis à jour avec succès : " + updatedStudent.getFirstName() + " " + updatedStudent.getLastName());
            return updatedStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de l'étudiant avec l'id : " + student.getIdStudent(), e);
            return null;
        }
    }

    @DeleteMapping("/deleteStudent/{id}")
    public void deleteStudent(@PathVariable Long id) {
        logger.info("Requête DELETE reçue pour supprimer l'étudiant avec l'id : " + id);
        try {
            studentService.deleteStudent(id);
            logger.info("Étudiant supprimé avec succès : " + id);
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'étudiant avec l'id : " + id, e);
        }
    }
}
