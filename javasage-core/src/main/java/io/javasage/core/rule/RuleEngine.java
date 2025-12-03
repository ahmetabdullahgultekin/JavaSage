package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ProjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Engine for executing custom code analysis rules.
 *
 * <p>The rule engine manages rule registration, configuration, and execution.
 * Rules can be loaded via ServiceLoader or registered programmatically.
 *
 * @since 1.0.0
 */
public class RuleEngine {

    private static final Logger log = LoggerFactory.getLogger(RuleEngine.class);

    private final Map<String, Rule> rules;
    private final Set<String> enabledRules;
    private final Set<String> disabledRules;
    private final Map<String, Rule.Severity> severityOverrides;

    /**
     * Creates a new RuleEngine with default settings.
     */
    public RuleEngine() {
        this.rules = new HashMap<>();
        this.enabledRules = new HashSet<>();
        this.disabledRules = new HashSet<>();
        this.severityOverrides = new HashMap<>();

        loadBuiltInRules();
        loadServiceRules();
    }

    /**
     * Registers a rule with this engine.
     *
     * @param rule the rule to register
     * @return this engine for chaining
     */
    public RuleEngine register(Rule rule) {
        rules.put(rule.getId(), rule);
        if (rule.isEnabledByDefault()) {
            enabledRules.add(rule.getId());
        }
        log.debug("Registered rule: {} ({})", rule.getId(), rule.getName());
        return this;
    }

    /**
     * Enables a rule by ID.
     *
     * @param ruleId the rule ID
     * @return this engine for chaining
     */
    public RuleEngine enable(String ruleId) {
        enabledRules.add(ruleId);
        disabledRules.remove(ruleId);
        return this;
    }

    /**
     * Disables a rule by ID.
     *
     * @param ruleId the rule ID
     * @return this engine for chaining
     */
    public RuleEngine disable(String ruleId) {
        disabledRules.add(ruleId);
        enabledRules.remove(ruleId);
        return this;
    }

    /**
     * Overrides the severity for a rule.
     *
     * @param ruleId   the rule ID
     * @param severity the new severity
     * @return this engine for chaining
     */
    public RuleEngine setSeverity(String ruleId, Rule.Severity severity) {
        severityOverrides.put(ruleId, severity);
        return this;
    }

    /**
     * Analyzes a single class.
     *
     * @param classInfo the class to analyze
     * @return list of violations found
     */
    public List<Violation> analyze(ClassInfo classInfo) {
        List<Violation> violations = new ArrayList<>();

        for (Rule rule : getActiveRules()) {
            try {
                List<Violation> ruleViolations = rule.analyze(classInfo);
                for (Violation v : ruleViolations) {
                    violations.add(applyOverrides(rule.getId(), v));
                }
            } catch (Exception e) {
                log.warn("Rule {} failed on class {}: {}",
                        rule.getId(), classInfo.getName(), e.getMessage());
            }
        }

        return violations;
    }

    /**
     * Analyzes all classes in a project.
     *
     * @param project the project to analyze
     * @return analysis report containing all violations
     */
    public AnalysisReport analyze(ProjectInfo project) {
        log.info("Running {} rules on project: {}", getActiveRules().size(), project.getName());

        List<Violation> allViolations = new ArrayList<>();
        int classCount = 0;

        for (var pkg : project.getPackages()) {
            for (var classInfo : pkg.getClasses()) {
                allViolations.addAll(analyze(classInfo));
                classCount++;
            }
        }

        log.info("Analysis complete: {} violations in {} classes",
                allViolations.size(), classCount);

        return new AnalysisReport(project.getName(), allViolations, classCount);
    }

    /**
     * Gets all registered rules.
     *
     * @return unmodifiable collection of rules
     */
    public Collection<Rule> getRules() {
        return Collections.unmodifiableCollection(rules.values());
    }

    /**
     * Gets a rule by ID.
     *
     * @param ruleId the rule ID
     * @return the rule, or null if not found
     */
    public Rule getRule(String ruleId) {
        return rules.get(ruleId);
    }

    /**
     * Gets all currently active (enabled) rules.
     *
     * @return list of active rules
     */
    public List<Rule> getActiveRules() {
        return rules.values().stream()
                .filter(r -> isEnabled(r.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Checks if a rule is enabled.
     *
     * @param ruleId the rule ID
     * @return true if enabled
     */
    public boolean isEnabled(String ruleId) {
        if (disabledRules.contains(ruleId)) {
            return false;
        }
        if (enabledRules.contains(ruleId)) {
            return true;
        }
        Rule rule = rules.get(ruleId);
        return rule != null && rule.isEnabledByDefault();
    }

    private void loadBuiltInRules() {
        register(new NamingConventionRule());
        register(new MethodLengthRule());
        register(new ClassComplexityRule());
        register(new JavadocRule());
    }

    private void loadServiceRules() {
        ServiceLoader<Rule> loader = ServiceLoader.load(Rule.class);
        for (Rule rule : loader) {
            register(rule);
        }
    }

    private Violation applyOverrides(String ruleId, Violation violation) {
        Rule.Severity overrideSeverity = severityOverrides.get(ruleId);
        if (overrideSeverity != null && overrideSeverity != violation.getSeverity()) {
            return Violation.builder()
                    .ruleId(violation.getRuleId())
                    .message(violation.getMessage())
                    .location(violation.getLocation())
                    .line(violation.getLine())
                    .severity(overrideSeverity)
                    .suggestion(violation.getSuggestion())
                    .build();
        }
        return violation;
    }

    /**
     * Report containing analysis results.
     */
    public static final class AnalysisReport {
        private final String projectName;
        private final List<Violation> violations;
        private final int classesAnalyzed;

        AnalysisReport(String projectName, List<Violation> violations, int classesAnalyzed) {
            this.projectName = projectName;
            this.violations = Collections.unmodifiableList(new ArrayList<>(violations));
            this.classesAnalyzed = classesAnalyzed;
        }

        public String getProjectName() {
            return projectName;
        }

        public List<Violation> getViolations() {
            return violations;
        }

        public int getClassesAnalyzed() {
            return classesAnalyzed;
        }

        public int getViolationCount() {
            return violations.size();
        }

        public Map<Rule.Severity, Long> getViolationsBySeverity() {
            return violations.stream()
                    .collect(Collectors.groupingBy(Violation::getSeverity, Collectors.counting()));
        }

        public Map<String, Long> getViolationsByRule() {
            return violations.stream()
                    .collect(Collectors.groupingBy(Violation::getRuleId, Collectors.counting()));
        }
    }
}
