package edu.najah.cap.advance.assignments.assignment1;

import edu.najah.cap.advance.assignments.assignment1.connections.ConnectionManager;
import edu.najah.cap.advance.assignments.assignment1.executor.*;
import edu.najah.cap.advance.assignments.assignment1.job.*;
import edu.najah.cap.advance.assignments.assignment1.model.*;
import edu.najah.cap.advance.assignments.assignment1.Security.*;
import edu.najah.cap.advance.assignments.assignment1.templates.*;

public class MainApp {
    public static void main(String[] args) {
        System.out.println("=== TaskMaster Processing System (TMPS) ===");
        System.out.println("=== Refactored with Design Patterns ===");

        try {
            ConnectionManager connectionManager = new ConnectionManager();
            System.out.println("[System] Connection pool initialized with " +
                    connectionManager.maxConnections() + " connections");

            JobTemplateRegistry templateRegistry = JobTemplateRegistry.createWithDefaults();
            TemplateManager templateManager = new TemplateManager(templateRegistry);
            JobStrategyFactory strategyFactory = new JobStrategyFactory();
            JobFactory jobFactory = new JobFactory();
            JobExecutor executor = new JobExecutor();
            PermissionProvider permissions = new BasicPermissionProvider();
            JobExecutorProxy proxy = new JobExecutorProxy(
                    executor, connectionManager, permissions, strategyFactory
            );

            User normalUser = new User("wijdan", UserType.NORMAL);
            User viewerUser = new User("qamhawi", UserType.VIEWER);
            User adminUser = new User("Bob", UserType.ADMIN);

            System.out.println("\n--- Executing Jobs ---");

            executeEmailJob(proxy, jobFactory, templateRegistry, normalUser);
            executeDataJob(proxy, jobFactory, templateRegistry, adminUser);
            executeReportJob(proxy, jobFactory, templateRegistry, viewerUser);
            attemptUnauthorizedJob(proxy, jobFactory, templateRegistry, viewerUser);
            executeCachedEmailJob(proxy, jobFactory, templateManager, normalUser);

            System.out.println("\n=== Application completed successfully ===");
            System.out.println("Available connections in pool: " +
                    connectionManager.availableConnections());
            System.out.println("\n" + templateManager.getCacheStats());
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void executeEmailJob(JobExecutorProxy proxy,
                                        JobFactory jobFactory,
                                        JobTemplateRegistry registry,
                                        User user) {
        try {
            System.out.println("\n--- Creating Email Job (Using Prototype) ---");
            JobPrototype emailPrototype = registry.getPrototype(JobType.EMAIL);
            Job emailJob = jobFactory.createJobFromPrototype(emailPrototype,
                    "format=HTML;priority=high;recipients=all;subject=Urgent Notification");
            emailJob.setRequestedBy(user);
            proxy.executeJob(emailJob, user);
        } catch (Exception e) {
            System.out.println("Failed to execute email job: " + e.getMessage());
        }
    }

    private static void executeDataJob(JobExecutorProxy proxy,
                                       JobFactory jobFactory,
                                       JobTemplateRegistry registry,
                                       User user) {
        try {
            System.out.println("\n--- Creating Data Job (Using Prototype) ---");
            JobPrototype dataPrototype = registry.getPrototype(JobType.DATA);
            Job dataJob = jobFactory.createJobFromPrototype(dataPrototype,
                    "source=production_db;target=backup_db;batch_size=1000;transform=clean");
            dataJob.setRequestedBy(user);
            proxy.executeJob(dataJob, user);
        } catch (Exception e) {
            System.out.println("Failed to execute data job: " + e.getMessage());
        }
    }

    private static void executeReportJob(JobExecutorProxy proxy,
                                         JobFactory jobFactory,
                                         JobTemplateRegistry registry,
                                         User user) {
        try {
            System.out.println("\n--- Creating Report Job (Using Prototype) ---");
            JobPrototype reportPrototype = registry.getPrototype(JobType.REPORT);
            Job reportJob = jobFactory.createJobFromPrototype(reportPrototype,
                    "format=PDF;pagesize=A4;charts=enabled;brand=TaskMaster");
            reportJob.setRequestedBy(user);
            proxy.executeJob(reportJob, user);

        } catch (Exception e) {
            System.out.println("Failed to execute report job: " + e.getMessage());
        }
    }

    private static void executeCachedEmailJob(JobExecutorProxy proxy,
                                              JobFactory jobFactory,
                                              TemplateManager templateManager,
                                              User user) {
        try {
            System.out.println("\n--- Creating Email Job (Using TemplateManager Cache) ---");
            JobPrototype template1 = templateManager.getTemplate(JobType.EMAIL,
                    "Cached Email Template", "format=HTML;priority=normal");
            JobPrototype template2 = templateManager.getTemplate(JobType.EMAIL,
                    "Same Template", "format=HTML;priority=normal");
            Job emailJob = jobFactory.createJobFromPrototype(template2,
                    "format=HTML;priority=low;recipient=team@company.com");
            emailJob.setRequestedBy(user);
            proxy.executeJob(emailJob, user);
        } catch (Exception e) {
            System.out.println("Failed to execute cached email job: " + e.getMessage());
        }
    }

    private static void attemptUnauthorizedJob(JobExecutorProxy proxy,
                                               JobFactory jobFactory,
                                               JobTemplateRegistry registry,
                                               User user) {
        try {
            System.out.println("\n--- Attempting Unauthorized Job (Should Fail) ---");
            if (user.getType() == UserType.VIEWER) {
                JobPrototype dataPrototype = registry.getPrototype(JobType.DATA);
                Job unauthorizedJob = jobFactory.createJobFromPrototype(dataPrototype);
                unauthorizedJob.setRequestedBy(user);
                proxy.executeJob(unauthorizedJob, user);
            }
        } catch (Exception e) {
            System.out.println("[Expected] Job failed due to: " + e.getMessage());
        }
    }

    private static void demonstratePrototypeCustomization(JobTemplateRegistry registry) {
        try {
            System.out.println("\n--- Demonstrating Prototype Customization ---");
            JobPrototype original = registry.getPrototype(JobType.EMAIL);
            System.out.println("Original template: " + original.getName());

            JobPrototype customized = original.customize(
                    "Custom Email Template",
                    "format=HTML;priority=urgent;recipient=custom@example.com"
            );
            System.out.println("Customized template: " + customized.getName());
            System.out.println("Customized config: " + customized.getConfig());

        } catch (Exception e) {
            System.out.println("Prototype customization demo failed: " + e.getMessage());
        }
    }
}