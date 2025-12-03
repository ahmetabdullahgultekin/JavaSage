package io.javasage.doc.viewmodel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * View model for package-level documentation.
 *
 * <p>Provides a presentation-friendly view of package data for templates.
 *
 * @since 1.0.0
 */
public class PackageViewModel {

    private final String name;
    private final List<ClassViewModel> classes;
    private String description;

    /**
     * Creates a PackageViewModel.
     *
     * @param name    the package name
     * @param classes the classes in this package
     */
    public PackageViewModel(String name, List<ClassViewModel> classes) {
        this.name = name;
        this.classes = new ArrayList<>(classes);
        this.classes.sort(Comparator.comparing(ClassViewModel::getName));
    }

    /**
     * Gets the package name.
     *
     * @return the package name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the short package name (last segment).
     *
     * @return the short name
     */
    public String getShortName() {
        int lastDot = name.lastIndexOf('.');
        return lastDot >= 0 ? name.substring(lastDot + 1) : name;
    }

    /**
     * Gets the parent package name.
     *
     * @return the parent package, or empty string if root
     */
    public String getParentPackage() {
        int lastDot = name.lastIndexOf('.');
        return lastDot >= 0 ? name.substring(0, lastDot) : "";
    }

    /**
     * Gets all classes in this package.
     *
     * @return the classes
     */
    public List<ClassViewModel> getClasses() {
        return classes;
    }

    /**
     * Gets only regular classes (not interfaces or enums).
     *
     * @return the regular classes
     */
    public List<ClassViewModel> getRegularClasses() {
        return classes.stream()
            .filter(c -> !c.isInterface() && !c.isEnum())
            .collect(Collectors.toList());
    }

    /**
     * Gets only interfaces.
     *
     * @return the interfaces
     */
    public List<ClassViewModel> getInterfaces() {
        return classes.stream()
            .filter(ClassViewModel::isInterface)
            .collect(Collectors.toList());
    }

    /**
     * Gets only enums.
     *
     * @return the enums
     */
    public List<ClassViewModel> getEnums() {
        return classes.stream()
            .filter(ClassViewModel::isEnum)
            .collect(Collectors.toList());
    }

    /**
     * Gets the total class count.
     *
     * @return the class count
     */
    public int getClassCount() {
        return classes.size();
    }

    /**
     * Gets the interface count.
     *
     * @return the interface count
     */
    public int getInterfaceCount() {
        return (int) classes.stream().filter(ClassViewModel::isInterface).count();
    }

    /**
     * Gets the enum count.
     *
     * @return the enum count
     */
    public int getEnumCount() {
        return (int) classes.stream().filter(ClassViewModel::isEnum).count();
    }

    /**
     * Gets the package description.
     *
     * @return the description
     */
    public String getDescription() {
        return description != null ? description : "";
    }

    /**
     * Sets the package description.
     *
     * @param description the description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the documentation file name for this package.
     *
     * @return the file name
     */
    public String getDocFileName() {
        return "package-" + name.replace(".", "-") + ".html";
    }

    /**
     * Gets the directory path for this package's classes.
     *
     * @return the directory path
     */
    public String getDirectoryPath() {
        return name.replace(".", "/");
    }

    /**
     * Gets the anchor ID for linking.
     *
     * @return the anchor ID
     */
    public String getAnchorId() {
        return "pkg_" + name.replace(".", "_");
    }

    /**
     * Checks if this package has interfaces.
     *
     * @return true if has interfaces
     */
    public boolean hasInterfaces() {
        return getInterfaceCount() > 0;
    }

    /**
     * Checks if this package has enums.
     *
     * @return true if has enums
     */
    public boolean hasEnums() {
        return getEnumCount() > 0;
    }

    /**
     * Converts to a map for template rendering.
     *
     * @return the map representation
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", getName());
        map.put("shortName", getShortName());
        map.put("parentPackage", getParentPackage());
        map.put("description", getDescription());
        map.put("classCount", getClassCount());
        map.put("interfaceCount", getInterfaceCount());
        map.put("enumCount", getEnumCount());
        map.put("docFileName", getDocFileName());
        map.put("directoryPath", getDirectoryPath());
        map.put("anchorId", getAnchorId());
        map.put("hasInterfaces", hasInterfaces());
        map.put("hasEnums", hasEnums());
        map.put("classes", classes.stream()
            .map(ClassViewModel::toMap)
            .collect(Collectors.toList()));
        map.put("regularClasses", getRegularClasses().stream()
            .map(ClassViewModel::toMap)
            .collect(Collectors.toList()));
        map.put("interfaces", getInterfaces().stream()
            .map(ClassViewModel::toMap)
            .collect(Collectors.toList()));
        map.put("enums", getEnums().stream()
            .map(ClassViewModel::toMap)
            .collect(Collectors.toList()));
        return map;
    }
}
