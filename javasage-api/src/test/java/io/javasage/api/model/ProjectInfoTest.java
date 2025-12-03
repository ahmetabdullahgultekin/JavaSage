package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ProjectInfo}.
 */
class ProjectInfoTest {

    @Test
    @DisplayName("Should build ProjectInfo with all properties")
    void shouldBuildProjectInfoWithAllProperties() {
        ClassInfo class1 = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(class1))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test-project")
                .basePath(Path.of("/home/user/project"))
                .packages(List.of(pkg))
                .description("A test project")
                .build();

        assertThat(project.getName()).isEqualTo("test-project");
        assertThat(project.getBasePath()).isEqualTo(Path.of("/home/user/project"));
        assertThat(project.getPackages()).hasSize(1);
        assertThat(project.getDescription()).isEqualTo("A test project");
    }

    @Test
    @DisplayName("Should get all classes from all packages")
    void shouldGetAllClassesFromAllPackages() {
        ClassInfo class1 = ClassInfo.builder()
                .name("ClassA")
                .qualifiedName("io.pkg1.ClassA")
                .packageName("io.pkg1")
                .classType(ClassType.CLASS)
                .build();

        ClassInfo class2 = ClassInfo.builder()
                .name("ClassB")
                .qualifiedName("io.pkg2.ClassB")
                .packageName("io.pkg2")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo pkg1 = PackageInfo.builder()
                .name("io.pkg1")
                .classes(List.of(class1))
                .build();

        PackageInfo pkg2 = PackageInfo.builder()
                .name("io.pkg2")
                .classes(List.of(class2))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("project")
                .basePath(Path.of("/project"))
                .packages(List.of(pkg1, pkg2))
                .build();

        List<ClassInfo> allClasses = project.getAllClasses();
        assertThat(allClasses).hasSize(2);
        assertThat(allClasses).extracting(ClassInfo::getName)
                .containsExactlyInAnyOrder("ClassA", "ClassB");
    }

    @Test
    @DisplayName("Should count total classes correctly")
    void shouldCountTotalClassesCorrectly() {
        ClassInfo class1 = ClassInfo.builder()
                .name("Class1")
                .qualifiedName("io.test.Class1")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        ClassInfo class2 = ClassInfo.builder()
                .name("Class2")
                .qualifiedName("io.test.Class2")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(class1, class2))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("project")
                .basePath(Path.of("/project"))
                .packages(List.of(pkg))
                .build();

        assertThat(project.getTotalClassCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should count total packages including sub-packages")
    void shouldCountTotalPackagesIncludingSubPackages() {
        ClassInfo class1 = ClassInfo.builder()
                .name("Class1")
                .qualifiedName("io.test.Class1")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo subPkg = PackageInfo.builder()
                .name("io.test.sub")
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(class1))
                .subPackages(List.of(subPkg))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("project")
                .basePath(Path.of("/project"))
                .packages(List.of(pkg))
                .build();

        assertThat(project.getTotalPackageCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should handle empty packages")
    void shouldHandleEmptyPackages() {
        ProjectInfo project = ProjectInfo.builder()
                .name("empty-project")
                .basePath(Path.of("/empty"))
                .build();

        assertThat(project.getPackages()).isEmpty();
        assertThat(project.getAllClasses()).isEmpty();
        assertThat(project.getTotalClassCount()).isZero();
        assertThat(project.getTotalPackageCount()).isZero();
    }

    @Test
    @DisplayName("Should implement equals based on name and basePath")
    void shouldImplementEqualsBasedOnNameAndBasePath() {
        ProjectInfo project1 = ProjectInfo.builder()
                .name("project")
                .basePath(Path.of("/project"))
                .build();

        ProjectInfo project2 = ProjectInfo.builder()
                .name("project")
                .basePath(Path.of("/project"))
                .description("Different description")
                .build();

        ProjectInfo differentProject = ProjectInfo.builder()
                .name("other")
                .basePath(Path.of("/other"))
                .build();

        assertThat(project1).isEqualTo(project2);
        assertThat(project1.hashCode()).isEqualTo(project2.hashCode());
        assertThat(project1).isNotEqualTo(differentProject);
    }

    @Test
    @DisplayName("Should throw when name is null")
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> ProjectInfo.builder()
                .basePath(Path.of("/project"))
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("name");
    }

    @Test
    @DisplayName("Should throw when basePath is null")
    void shouldThrowWhenBasePathIsNull() {
        assertThatThrownBy(() -> ProjectInfo.builder()
                .name("project")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("basePath");
    }
}
