package com.epam.codevalservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class AssessmentArchitectureTest {

    private static final JavaClasses IMPORTED_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.epam.codevalservice");

    @Test
    void assessmentPackagesMustNotImportQuestionModule() {
        noClasses()
            .that().resideInAnyPackage("..controller..", "..service..", "..repository..", "..validation..", "..converter..", "..model..")
            .should().dependOnClassesThat().resideInAnyPackage("..question..")
                .check(IMPORTED_CLASSES);
    }

    @Test
    void assessmentControllerMustNotDependOnRepository() {
        noClasses()
                .that().resideInAPackage("..controller..")
                .and().haveSimpleNameStartingWith("Assessment")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .check(IMPORTED_CLASSES);
    }

    @Test
    void assessmentServiceMustNotDependOnController() {
        noClasses()
                .that().resideInAPackage("..service..")
                .and().haveSimpleNameStartingWith("Assessment")
                .should().dependOnClassesThat().resideInAPackage("..controller..")
                .check(IMPORTED_CLASSES);
    }

    @Test
    void assessmentModelMustNotDependOnDto() {
        noClasses()
                .that().resideInAPackage("..model..")
                .should().dependOnClassesThat().resideInAPackage("..dto..")
                .check(IMPORTED_CLASSES);
    }
}