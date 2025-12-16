# Guide des Tests - Student Management

## 📋 Table des matières
1. [Dépendances JUnit](#dépendances-junit)
2. [Structure des packages de test](#structure-des-packages-de-test)
3. [Types de tests](#types-de-tests)
4. [Exécution des tests](#exécution-des-tests)

## 🔧 Dépendances JUnit

Les dépendances de test ont été ajoutées dans le fichier `pom.xml` :

```xml
<!-- Spring Boot Starter Test - inclut JUnit 5, Mockito, AssertJ, etc. -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- JUnit 5 (Jupiter) -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>

<!-- Mockito pour les tests unitaires -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

## 📁 Structure des packages de test

```
src/test/java/tn/esprit/studentmanagement/
├── StudentManagementApplicationTests.java
└── services/
    ├── StudentServiceTest.java              # Tests unitaires
    └── StudentServiceIntegrationTest.java   # Tests d'intégration
```

## 🧪 Types de tests

### 1. Tests Unitaires (StudentServiceTest.java)

**Caractéristiques :**
- Utilise `@ExtendWith(MockitoExtension.class)`
- Mock des dépendances avec `@Mock`
- Injection du service à tester avec `@InjectMocks`
- Tests isolés, rapides, sans base de données

**Exemple de test :**
```java
@Test
@DisplayName("Test getAllStudents - Doit retourner tous les étudiants")
void testGetAllStudents_ShouldReturnAllStudents() {
    // Arrange
    List<Student> expectedStudents = Arrays.asList(student1, student2);
    when(studentRepository.findAll()).thenReturn(expectedStudents);

    // Act
    List<Student> actualStudents = studentService.getAllStudents();

    // Assert
    assertEquals(2, actualStudents.size());
    verify(studentRepository, times(1)).findAll();
}
```

**Couverture des tests unitaires :**
- ✅ `getAllStudents()` - retourne tous les étudiants
- ✅ `getAllStudents()` - retourne une liste vide
- ✅ `getStudentById()` - étudiant existant
- ✅ `getStudentById()` - étudiant inexistant
- ✅ `saveStudent()` - sauvegarde nouveau étudiant
- ✅ `saveStudent()` - mise à jour étudiant existant
- ✅ `saveStudent()` - gestion des exceptions
- ✅ `deleteStudent()` - suppression réussie
- ✅ `deleteStudent()` - gestion des exceptions
- ✅ `saveStudent()` - validation de tous les champs

### 2. Tests d'Intégration (StudentServiceIntegrationTest.java)

**Caractéristiques :**
- Utilise `@SpringBootTest` pour charger le contexte Spring complet
- `@Transactional` pour rollback automatique après chaque test
- Utilise une base de données H2 en mémoire
- Tests end-to-end avec vraie base de données

**Exemple de test :**
```java
@Test
void testSaveAndRetrieveStudent_IntegrationTest() {
    // Arrange
    Student student = new Student();
    student.setFirstName("Alice");
    student.setLastName("Wonderland");
    student.setEmail("alice@example.com");

    // Act
    Student savedStudent = studentService.saveStudent(student);
    Student retrievedStudent = studentService.getStudentById(savedStudent.getIdStudent());

    // Assert
    assertNotNull(retrievedStudent);
    assertEquals("Alice", retrievedStudent.getFirstName());
}
```

**Couverture des tests d'intégration :**
- ✅ Sauvegarde et récupération d'un étudiant
- ✅ Récupération de tous les étudiants
- ✅ Mise à jour d'un étudiant
- ✅ Suppression d'un étudiant
- ✅ Sauvegarde de plusieurs étudiants

## 🚀 Exécution des tests

### Exécuter tous les tests
```bash
mvn test
```

### Exécuter uniquement les tests unitaires
```bash
mvn test -Dtest=StudentServiceTest
```

### Exécuter uniquement les tests d'intégration
```bash
mvn test -Dtest=StudentServiceIntegrationTest
```

### Exécuter un test spécifique
```bash
mvn test -Dtest=StudentServiceTest#testGetAllStudents_ShouldReturnAllStudents
```

### Exécuter les tests avec rapport de couverture
```bash
mvn clean test jacoco:report
```

## 📊 Résultats des tests

Les tests affichent des informations détaillées :

```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
```

Les logs Log4j affichent également les messages de logging :
- `INFO` - Opérations normales
- `WARN` - Avertissements (ex: étudiant non trouvé)
- `ERROR` - Erreurs capturées et gérées

## 🎯 Bonnes pratiques utilisées

1. **Pattern AAA (Arrange-Act-Assert)**
   - Arrange : Préparation des données de test
   - Act : Exécution de la méthode à tester
   - Assert : Vérification des résultats

2. **Noms de tests descriptifs**
   - Format : `test[MethodName]_[Scenario]_[ExpectedResult]`
   - Exemple : `testGetStudentById_WhenStudentExists_ShouldReturnStudent`

3. **Annotations @DisplayName**
   - Messages en français pour meilleure compréhension
   - Exemple : `@DisplayName("Test getAllStudents - Doit retourner tous les étudiants")`

4. **Couverture complète**
   - Tests des cas nominaux
   - Tests des cas d'erreur
   - Tests des cas limites

5. **Isolation des tests**
   - Chaque test est indépendant
   - Utilisation de `@BeforeEach` pour initialisation
   - Rollback automatique avec `@Transactional`

## 📝 Ajouter de nouveaux tests

Pour ajouter un nouveau test, suivez ce template :

```java
@Test
@DisplayName("Description du test")
void testMethodName_Scenario_ExpectedResult() {
    // Arrange
    // Préparer les données de test
    
    // Act
    // Exécuter la méthode à tester
    
    // Assert
    // Vérifier les résultats
}
```

## 🐛 Debugging

Si un test échoue :
1. Vérifier les logs Log4j pour les détails
2. Utiliser le debugger IntelliJ IDEA
3. Ajouter des assertions supplémentaires
4. Vérifier les mocks avec `verify()`

## 📚 Ressources

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [AssertJ Documentation](https://assertj.github.io/doc/)

## ✅ Checklist de test

Avant de committer votre code :
- [ ] Tous les tests passent : `mvn test`
- [ ] Couverture de code > 80%
- [ ] Pas de warnings de compilation
- [ ] Les logs sont significatifs
- [ ] Documentation à jour

