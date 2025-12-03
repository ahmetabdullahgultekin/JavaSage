package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link PackageInfo}.
 */
class PackageInfoTest {

    @Test
    @DisplayName("Should build PackageInfo with all properties")
    void shouldBuildPackageInfoWithAllProperties() {
        ClassInfo class1 = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(class1))
                .javadoc("Test package")
                .generatedSummary("A package for testing")
                .build();

        assertThat(pkg.getName()).isEqualTo("io.test");
        assertThat(pkg.getClasses()).hasSize(1);
        assertThat(pkg.getClasses().get(0).getName()).isEqualTo("TestClass");
        assertThat(pkg.getJavadoc()).isEqualTo("Test package");
        assertThat(pkg.getGeneratedSummary()).isEqualTo("A package for testing");
    }

    @Test
    @DisplayName("Should get simple name correctly")
    void shouldGetSimpleNameCorrectly() {
        PackageInfo pkg = PackageInfo.builder()
                .name("io.javasage.core.parser")
                .build();

        assertThat(pkg.getSimpleName()).isEqualTo("parser");
    }

    @Test
    @DisplayName("Should get parent package name correctly")
    void shouldGetParentPackageNameCorrectly() {
        PackageInfo pkg = PackageInfo.builder()
                .name("io.javasage.core.parser")
                .build();

        assertThat(pkg.getParentPackageName()).isEqualTo("io.javasage.core");
    }

    @Test
    @DisplayName("Should return empty string for top-level package parent")
    void shouldReturnEmptyStringForTopLevelPackageParent() {
        PackageInfo pkg = PackageInfo.builder()
                .name("io")
                .build();

        assertThat(pkg.getParentPackageName()).isEmpty();
    }

    @Test
    @DisplayName("Should count classes including sub-packages")
    void shouldCountClassesIncludingSubPackages() {
        ClassInfo class1 = ClassInfo.builder()
                .name("Parent")
                .qualifiedName("io.test.Parent")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        ClassInfo class2 = ClassInfo.builder()
                .name("Child")
                .qualifiedName("io.test.sub.Child")
                .packageName("io.test.sub")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo subPkg = PackageInfo.builder()
                .name("io.test.sub")
                .classes(List.of(class2))
                .build();

        PackageInfo parentPkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(class1))
                .subPackages(List.of(subPkg))
                .build();

        assertThat(parentPkg.getTotalClassCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should handle empty classes and sub-packages")
    void shouldHandleEmptyClassesAndSubPackages() {
        PackageInfo pkg = PackageInfo.builder()
                .name("io.empty")
                .build();

        assertThat(pkg.getClasses()).isEmpty();
        assertThat(pkg.getSubPackages()).isEmpty();
        assertThat(pkg.getTotalClassCount()).isZero();
    }

    @Test
    @DisplayName("Should implement equals based on name")
    void shouldImplementEqualsBasedOnName() {
        PackageInfo pkg1 = PackageInfo.builder()
                .name("io.test")
                .build();

        PackageInfo pkg2 = PackageInfo.builder()
                .name("io.test")
                .javadoc("Different javadoc")
                .build();

        PackageInfo differentPkg = PackageInfo.builder()
                .name("io.other")
                .build();

        assertThat(pkg1).isEqualTo(pkg2);
        assertThat(pkg1.hashCode()).isEqualTo(pkg2.hashCode());
        assertThat(pkg1).isNotEqualTo(differentPkg);
    }

    @Test
    @DisplayName("Should throw when name is null")
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> PackageInfo.builder().build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("name");
    }
}
