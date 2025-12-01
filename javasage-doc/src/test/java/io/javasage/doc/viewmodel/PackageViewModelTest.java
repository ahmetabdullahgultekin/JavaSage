package io.javasage.doc.viewmodel;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PackageViewModel}.
 */
class PackageViewModelTest {

    @Test
    @DisplayName("Should expose package name")
    void shouldExposePackageName() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core", List.of());

        assertThat(viewModel.getName()).isEqualTo("io.javasage.core");
    }

    @Test
    @DisplayName("Should get short name correctly")
    void shouldGetShortNameCorrectly() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core.parser", List.of());

        assertThat(viewModel.getShortName()).isEqualTo("parser");
    }

    @Test
    @DisplayName("Should get parent package correctly")
    void shouldGetParentPackageCorrectly() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core.parser", List.of());

        assertThat(viewModel.getParentPackage()).isEqualTo("io.javasage.core");
    }

    @Test
    @DisplayName("Should return empty parent for root package")
    void shouldReturnEmptyParentForRootPackage() {
        PackageViewModel viewModel = new PackageViewModel("io", List.of());

        assertThat(viewModel.getParentPackage()).isEmpty();
    }

    @Test
    @DisplayName("Should count classes correctly")
    void shouldCountClassesCorrectly() {
        ClassViewModel class1 = createClassViewModel("Class1", ClassType.CLASS);
        ClassViewModel class2 = createClassViewModel("Class2", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(class1, class2));

        assertThat(viewModel.getClassCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should filter interfaces")
    void shouldFilterInterfaces() {
        ClassViewModel iface = createClassViewModel("TestInterface", ClassType.INTERFACE);
        ClassViewModel regular = createClassViewModel("TestClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(iface, regular));

        assertThat(viewModel.getInterfaces()).hasSize(1);
        assertThat(viewModel.getInterfaces().get(0).getName()).isEqualTo("TestInterface");
        assertThat(viewModel.getInterfaceCount()).isEqualTo(1);
        assertThat(viewModel.hasInterfaces()).isTrue();
    }

    @Test
    @DisplayName("Should filter enums")
    void shouldFilterEnums() {
        ClassViewModel enumClass = createClassViewModel("Status", ClassType.ENUM);
        ClassViewModel regular = createClassViewModel("TestClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(enumClass, regular));

        assertThat(viewModel.getEnums()).hasSize(1);
        assertThat(viewModel.getEnums().get(0).getName()).isEqualTo("Status");
        assertThat(viewModel.getEnumCount()).isEqualTo(1);
        assertThat(viewModel.hasEnums()).isTrue();
    }

    @Test
    @DisplayName("Should filter regular classes only")
    void shouldFilterRegularClassesOnly() {
        ClassViewModel iface = createClassViewModel("Interface", ClassType.INTERFACE);
        ClassViewModel enumClass = createClassViewModel("Enum", ClassType.ENUM);
        ClassViewModel regular = createClassViewModel("RegularClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(iface, enumClass, regular));

        assertThat(viewModel.getRegularClasses()).hasSize(1);
        assertThat(viewModel.getRegularClasses().get(0).getName()).isEqualTo("RegularClass");
    }

    @Test
    @DisplayName("Should sort classes by name")
    void shouldSortClassesByName() {
        ClassViewModel classZ = createClassViewModel("Zebra", ClassType.CLASS);
        ClassViewModel classA = createClassViewModel("Alpha", ClassType.CLASS);
        ClassViewModel classM = createClassViewModel("Middle", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(classZ, classA, classM));

        List<ClassViewModel> classes = viewModel.getClasses();
        assertThat(classes.get(0).getName()).isEqualTo("Alpha");
        assertThat(classes.get(1).getName()).isEqualTo("Middle");
        assertThat(classes.get(2).getName()).isEqualTo("Zebra");
    }

    @Test
    @DisplayName("Should generate doc file name")
    void shouldGenerateDocFileName() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core", List.of());

        assertThat(viewModel.getDocFileName()).isEqualTo("package-io-javasage-core.html");
    }

    @Test
    @DisplayName("Should generate directory path")
    void shouldGenerateDirectoryPath() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core", List.of());

        assertThat(viewModel.getDirectoryPath()).isEqualTo("io/javasage/core");
    }

    @Test
    @DisplayName("Should generate anchor id")
    void shouldGenerateAnchorId() {
        PackageViewModel viewModel = new PackageViewModel("io.javasage.core", List.of());

        assertThat(viewModel.getAnchorId()).isEqualTo("pkg_io_javasage_core");
    }

    @Test
    @DisplayName("Should handle description")
    void shouldHandleDescription() {
        PackageViewModel viewModel = new PackageViewModel("io.test", List.of());

        assertThat(viewModel.getDescription()).isEmpty();

        viewModel.setDescription("Package description");
        assertThat(viewModel.getDescription()).isEqualTo("Package description");
    }

    @Test
    @DisplayName("Should return false for hasInterfaces when empty")
    void shouldReturnFalseForHasInterfacesWhenEmpty() {
        ClassViewModel regular = createClassViewModel("TestClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(regular));

        assertThat(viewModel.hasInterfaces()).isFalse();
    }

    @Test
    @DisplayName("Should return false for hasEnums when empty")
    void shouldReturnFalseForHasEnumsWhenEmpty() {
        ClassViewModel regular = createClassViewModel("TestClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(regular));

        assertThat(viewModel.hasEnums()).isFalse();
    }

    @Test
    @DisplayName("Should convert to map for templates")
    void shouldConvertToMapForTemplates() {
        ClassViewModel regular = createClassViewModel("TestClass", ClassType.CLASS);

        PackageViewModel viewModel = new PackageViewModel("io.test", List.of(regular));

        Map<String, Object> map = viewModel.toMap();

        assertThat(map).containsKey("name");
        assertThat(map).containsKey("shortName");
        assertThat(map).containsKey("classCount");
        assertThat(map).containsKey("classes");
        assertThat(map.get("name")).isEqualTo("io.test");
        assertThat(map.get("classCount")).isEqualTo(1);
    }

    private ClassViewModel createClassViewModel(String name, ClassType type) {
        ClassInfo classInfo = ClassInfo.builder()
                .name(name)
                .qualifiedName("io.test." + name)
                .packageName("io.test")
                .classType(type)
                .build();
        return new ClassViewModel(classInfo);
    }
}
