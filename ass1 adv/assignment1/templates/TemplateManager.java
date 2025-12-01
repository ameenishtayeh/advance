package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;
import java.util.HashMap;
import java.util.Map;

public class TemplateManager {

    private final Map<JobType, JobPrototype> templateCache;
    private final JobTemplateRegistry templateRegistry;
    private int cacheHits = 0;
    private int cacheMisses = 0;

    public TemplateManager() {
        this(new JobTemplateRegistry());
    }

    public TemplateManager(JobTemplateRegistry registry) {
        if (registry == null) {
            throw new IllegalArgumentException("TemplateRegistry cannot be null");
        }

        this.templateCache = new HashMap<>();
        this.templateRegistry = registry;
        System.out.println("[TemplateManager] Initialized with template registry");
    }

    public JobPrototype getTemplate(JobType type, String templateName, String config) {
        if (type == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }

        if (templateCache.containsKey(type)) {
            cacheHits++;
            System.out.printf("[TemplateManager] Cache hit for %s template%n", type);
            return templateCache.get(type).clone();
        }

        cacheMisses++;
        System.out.printf("[TemplateManager] Cache miss for %s template, creating new...%n", type);

        JobPrototype template;
        if (templateRegistry.hasPrototype(type)) {
            template = templateRegistry.getPrototype(type);
            System.out.printf("[TemplateManager] Using registry prototype for %s%n", type);
        } else {
            template = createNewTemplate(type, templateName, config);
            System.out.printf("[TemplateManager] Created new template for %s: %s%n", type, templateName);
        }

        templateCache.put(type, template);
        System.out.printf("[TemplateManager] Cached template for %s%n", type);

        return template.clone();
    }

    private JobPrototype createNewTemplate(JobType type, String templateName, String config) {
        System.out.printf("[TemplateManager] Simulating heavy template creation for: %s - %s%n",
                type, templateName);

        String templateBody = simulateHeavyLoad(type, templateName);

        switch (type) {
            case EMAIL:
                return new EmailJobTemplate(templateName, config, templateBody);
            case DATA:
                return new DataProcessingJobTemplate(templateName, config, templateBody);
            case REPORT:
                return new ReportJobTemplate(templateName, config, templateBody);
            default:
                throw new IllegalArgumentException("Unsupported job type: " + type);
        }
    }

    private String simulateHeavyLoad(JobType type, String templateName) {
        System.out.printf("[TemplateManager] ⏳ Heavy load simulation for: %s:%s%n", type, templateName);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[TemplateManager] ⚠️ Template creation interrupted");
        }

        return String.format("Large template content for %s: %s. Generated at %d",
                type, templateName, System.currentTimeMillis());
    }

    public void clearCache() {
        int cacheSize = templateCache.size();
        templateCache.clear();
        System.out.printf("[TemplateManager] Cleared cache (%d templates removed)%n", cacheSize);
    }

    public void preloadTemplates() {
        System.out.println("[TemplateManager] Preloading templates into cache...");

        for (JobType type : JobType.values()) {
            if (!templateCache.containsKey(type)) {
                String templateName = "Default " + type.getDescription();
                String defaultConfig = getDefaultConfig(type);

                getTemplate(type, templateName, defaultConfig);
            }
        }

        System.out.printf("[TemplateManager] Preloaded %d templates into cache%n", templateCache.size());
    }

    private String getDefaultConfig(JobType type) {
        switch (type) {
            case EMAIL:
                return "format=HTML;priority=normal";
            case DATA:
                return "source=db;target=warehouse;batch=1000";
            case REPORT:
                return "format=PDF;charts=true;summary=true";
            default:
                return "";
        }
    }

    public String getCacheStats() {
        int totalRequests = cacheHits + cacheMisses;
        double hitRatio = totalRequests > 0 ? (double) cacheHits / totalRequests * 100 : 0;

        return String.format(
                "Cache Statistics:\n" +
                        "  Cache Size: %d templates\n" +
                        "  Cache Hits: %d\n" +
                        "  Cache Misses: %d\n" +
                        "  Total Requests: %d\n" +
                        "  Hit Ratio: %.1f%%\n" +
                        "  Registry Prototypes: %d",
                templateCache.size(), cacheHits, cacheMisses, totalRequests, hitRatio,
                templateRegistry.size()
        );
    }

    public JobTemplateRegistry getTemplateRegistry() {
        return templateRegistry;
    }

    public void registerTemplate(JobType type, JobPrototype template) {
        templateCache.put(type, template);
        templateRegistry.registerPrototype(type, template);

        System.out.printf("[TemplateManager] Registered and cached template for %s: %s%n",
                type, template.getName());
    }

    public boolean isCached(JobType type) {
        return templateCache.containsKey(type);
    }

    public int getCacheSize() {
        return templateCache.size();
    }
}