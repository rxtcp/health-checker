package io.github.rxtcp.healthchecker.configuration;

import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps;
import io.github.rxtcp.healthchecker.service.CheckExecution;
import io.github.rxtcp.healthchecker.service.reader.CheckReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.batch.support.transaction.ResourcelessTransactionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import java.util.HashMap;
import java.util.Map;

/**
 * Batch job configuration for integration health checks.
 *
 * <p>Execution model: master/worker with partitioning by check identifier.
 * The master step creates partitions based on the list of due or overdue checks,
 * and the worker step executes each check in parallel with a configured concurrency limit.</p>
 */
@Configuration
public class HealthCheckJobConfig {

    /**
     * Logical job name used for tracking.
     */
    private static final String JOB_NAME = "healthCheckJob";

    /**
     * Name of the master step.
     */
    private static final String MASTER_STEP = "masterStep";

    /**
     * Name of the worker step.
     */
    private static final String WORKER_STEP = "workerStep";

    /**
     * Prefix for partition names created for individual checks.
     */
    private static final String PARTITION_PREFIX = "check-";

    /**
     * Partition parameter key for the check identifier.
     */
    private static final String PARAM_CHECK_ID = "checkId";

    /**
     * Defines the health-check batch job.
     *
     * @param masterStep    partitioned master step
     * @param jobRepository Spring Batch job repository for job metadata
     * @return configured health-check {@link Job}
     */
    @Bean
    public Job healthCheckJob(Step masterStep, JobRepository jobRepository) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(masterStep)
                .build();
    }

    /**
     * Master step that partitions work and delegates execution to the worker step.
     *
     * @param workerStep         step executed for each partition
     * @param checkIdPartitioner partitioning strategy based on check identifiers
     * @param partitionExecutor  task executor for running partitions in parallel
     * @param jobRepository      repository for step and job metadata
     * @return configured master {@link Step}
     */
    @Bean
    public Step masterStep(
            Step workerStep,
            Partitioner checkIdPartitioner,
            TaskExecutor partitionExecutor,
            JobRepository jobRepository
    ) {
        return new StepBuilder(MASTER_STEP, jobRepository)
                .partitioner(WORKER_STEP, checkIdPartitioner)
                .step(workerStep)
                .taskExecutor(partitionExecutor)
                .build();
    }

    /**
     * Partitions work by {@code checkId}: a separate {@link ExecutionContext} is created for each check.
     *
     * <p>The source of check identifiers is {@link CheckReader#findDueIds()}.</p>
     *
     * @param checkReader reader that provides identifiers of due checks
     * @return {@link Partitioner} that creates a partition per check identifier
     */
    @Bean
    public Partitioner checkIdPartitioner(CheckReader checkReader) {
        return (int gridSize) -> {
            Map<String, ExecutionContext> partitionContexts = new HashMap<>();
            checkReader.findDueIds().forEach((Long checkId) -> {
                var context = new ExecutionContext();
                context.putLong(PARAM_CHECK_ID, checkId);
                partitionContexts.put(PARTITION_PREFIX + checkId, context);
            });
            return partitionContexts;
        };
    }

    /**
     * Worker step that executes a single check taken from the partition context.
     *
     * <p>Uses a {@link ResourcelessTransactionManager} because the check execution itself
     * does not require a database transaction (job metadata is managed by {@link JobRepository}).</p>
     *
     * @param jobRepository job repository for step configuration
     * @param checkTasklet  tasklet that performs a single check execution
     * @return configured worker {@link Step}
     */
    @Bean
    public Step workerStep(JobRepository jobRepository, Tasklet checkTasklet) {
        return new StepBuilder(WORKER_STEP, jobRepository)
                .tasklet(checkTasklet, new ResourcelessTransactionManager())
                .build();
    }

    /**
     * Task executor used for running partitions.
     *
     * <p>Supports virtual threads and concurrency limiting.
     * The thread name is prefixed with the value from {@link HealthCheckJobProps.WorkerStepProps}
     * for easier tracing in logs and monitoring.</p>
     *
     * @param jobProps configuration properties for the health-check job
     * @return configured {@link TaskExecutor} for partition execution
     */
    @Bean
    public TaskExecutor partitionExecutor(final HealthCheckJobProps jobProps) {
        var executor = new SimpleAsyncTaskExecutor(jobProps.workerStep().threadNamePrefix());
        executor.setVirtualThreads(jobProps.workerStep().virtualThreadsEnabled());
        executor.setConcurrencyLimit(jobProps.workerStep().concurrencyLimit());
        return executor;
    }

    /**
     * Tasklet that triggers execution of a single check.
     *
     * @param checkId        identifier of the check, injected from {@code stepExecutionContext}
     * @param checkExecution domain service responsible for executing the check
     * @return {@link Tasklet} that executes the check and finishes the step
     */
    @Bean
    @StepScope
    public Tasklet checkTasklet(
            @Value("#{stepExecutionContext['" + PARAM_CHECK_ID + "']}") Long checkId,
            CheckExecution checkExecution
    ) {
        return (StepContribution stepContribution, ChunkContext chunkContext) -> {
            checkExecution.execute(checkId);
            return RepeatStatus.FINISHED;
        };
    }
}
