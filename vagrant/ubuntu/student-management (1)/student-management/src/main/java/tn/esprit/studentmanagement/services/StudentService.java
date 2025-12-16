package tn.esprit.studentmanagement.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.util.List;

// Import Log4j
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service

public class StudentService implements IStudentService {

    @Autowired
    private StudentRepository studentRepository;

    // Création du logger
    private static final Logger logger = LogManager.getLogger(StudentService.class);

    @Override
    public List<Student> getAllStudents() {
        logger.info("Récupération de tous les étudiants");
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(Long id) {
        logger.info("Récupération de l'étudiant avec l'id : " + id);
        Student student = studentRepository.findById(id).orElse(null);
        if (student == null) {
            logger.warn("Aucun étudiant trouvé avec l'id : " + id);
        }
        return student;
    }

    @Override
    public Student saveStudent(Student student) {
        logger.info("Sauvegarde de l'étudiant : " + student.getFirstName() + " " + student.getLastName());
        try {
            Student savedStudent = studentRepository.save(student);
            logger.debug("Étudiant sauvegardé avec l'id : " + savedStudent.getIdStudent());
            return savedStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde de l'étudiant", e);
            return null;
        }
    }

    @Override
    public void deleteStudent(Long id) {
        logger.info("Suppression de l'étudiant avec l'id : " + id);
        try {
            studentRepository.deleteById(id);
            logger.debug("Étudiant supprimé avec succès : " + id);
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'étudiant avec l'id : " + id, e);
        }
    }
}