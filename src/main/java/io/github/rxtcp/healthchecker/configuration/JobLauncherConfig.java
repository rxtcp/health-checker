package io.github.rxtcp.healthchecker.configuration;

import io.github.rxtcp.healthchecker.configuration.properties.JobLauncherProps;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

/**
 * Configuration for asynchronous execution of Spring Batch jobs.
 *
 * <p>Defines:</p>
 * <ul>
 *   <li>a {@link JobLauncher} based on {@link TaskExecutorJobLauncher}, marked as {@link Primary};</li>
 *   <li>a {@link TaskExecutor} with configurable thread-name prefix, concurrency limit
 *       and optional virtual thread support.</li>
 * </ul>
 *
 * <p>Parameters are taken from {@link JobLauncherProps}:</p>
 * <ul>
 *   <li>{@code threadNamePrefix} — prefix for executor thread names;</li>
 *   <li>{@code virtualThreadsEnabled} — enables or disables virtual threads;</li>
 *   <li>{@code concurrencyLimit} — upper bound for parallel task execution.</li>
 * </ul>
 */
@Configuration
public class JobLauncherConfig {

    /**
     * Primary {@link JobLauncher} that executes jobs asynchronously using the provided {@link TaskExecutor}.
     *
     * @param jobRepository       Spring Batch repository used to store job metadata
     * @param jobLauncherExecutor task executor used to run job and step executions
     * @return configured asynchronous {@link JobLauncher}
     * @throws Exception if the launcher properties validation fails
     */
    @Bean
    @Primary
    public JobLauncher asyncJobLauncher(final JobRepository jobRepository,
                                        final TaskExecutor jobLauncherExecutor) throws Exception {
        final var jobLauncher = new TaskExecutorJobLauncher();
        jobLauncher.setJobRepository(jobRepository);
        jobLauncher.setTaskExecutor(jobLauncherExecutor);
        jobLauncher.afterPropertiesSet();
        return jobLauncher;
    }

    /**
     * Task executor used by the {@link JobLauncher}.
     *
     * <p>Uses {@link SimpleAsyncTaskExecutor}:</p>
     * <ul>
     *   <li>thread names are prefixed for easier diagnostics;</li>
     *   <li>virtual threads can be enabled via configuration;</li>
     *   <li>a concurrency limit is applied to control system/database load.</li>
     * </ul>
     *
     * @param properties configuration properties for the executor (see {@link JobLauncherProps})
     * @return configured {@link TaskExecutor}
     */
    @Bean
    public TaskExecutor jobLauncherExecutor(final JobLauncherProps properties) {
        var executor = new SimpleAsyncTaskExecutor(properties.threadNamePrefix());
        executor.setVirtualThreads(properties.virtualThreadsEnabled());
        executor.setConcurrencyLimit(properties.concurrencyLimit());
        return executor;
    }
}
