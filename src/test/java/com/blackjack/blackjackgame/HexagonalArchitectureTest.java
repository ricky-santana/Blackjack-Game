package com.blackjack.blackjackgame;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.blackjack.blackjackgame",
        importOptions = ImportOption.DoNotIncludeTests.class)
@DisplayName("Hexagonal architecture and vertical slicing tests")
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainShouldNotDependOnFrameworks = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.validation..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnFrameworks = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                    "org.springframework..",
                    "jakarta.persistence..",
                    "jakarta.validation..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnApplicationOrInfrastructure = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..application..", "..infrastructure..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnInfrastructure = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat()
            .resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule gameModuleShouldNotDependOnRankingModule = noClasses()
            .that().resideInAPackage("..game..")
            .should().dependOnClassesThat()
            .resideInAPackage("..ranking..");

    @ArchTest
    static final ArchRule rankingDomainAndApplicationShouldNotDependOnGameModule = noClasses()
            .that().resideInAnyPackage("..ranking.domain..", "..ranking.application..")
            .should().dependOnClassesThat()
            .resideInAPackage("..game..");
}
