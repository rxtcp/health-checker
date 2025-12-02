package io.github.rxtcp.healthchecker.configuration;

import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps;
import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps.ScheduleProps;
import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps.WorkerStepProps;
import io.github.rxtcp.healthchecker.service.CheckExecution;
import io.github.rxtcp.healthchecker.service.reader.CheckReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.SimpleJob;
import org.springframework.batch.core.partition.support.PartitionStep;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthCheckJobConfigTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private Step workerStep;

    @Mock
    private Partitioner partitioner;

    @Mock
    private TaskExecutor partitionExecutor;

    @Mock
    private CheckReader checkReader;

    @Mock
    private CheckExecution checkExecution;

    @Test
    @DisplayName("healthCheckJob: creates a Job named healthCheckJob with masterStep as the start step")
    void healthCheckJob_shouldCreateJobWithNameAndStartStep() {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();
        Step masterStep = mock(Step.class);
        when(masterStep.getName()).thenReturn("masterStep");

        // When
        Job job = config.healthCheckJob(masterStep, jobRepository);

        // Then
        assertNotNull(job);
        assertEquals("healthCheckJob", job.getName());
        assertInstanceOf(SimpleJob.class, job);
        SimpleJob simpleJob = (SimpleJob) job;
        assertTrue(simpleJob.getStepNames().contains("masterStep"));
    }

    @Test
    @DisplayName("masterStep: creates a PartitionStep with the given workerStep, partitioner and executor")
    void masterStep_shouldCreatePartitionStep() {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();

        // When
        Step step = config.masterStep(workerStep, partitioner, partitionExecutor, jobRepository);

        // Then
        assertNotNull(step);
        assertEquals("masterStep", step.getName());
        assertInstanceOf(PartitionStep.class, step);
    }

    @Test
    @DisplayName("checkIdPartitioner: creates an ExecutionContext for each due check with the checkId parameter")
    void checkIdPartitioner_shouldCreateContextForEachDueId() {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();
        when(checkReader.findDueIds()).thenReturn(List.of(10L, 20L));

        // When
        Partitioner p = config.checkIdPartitioner(checkReader);
        Map<String, ExecutionContext> partitions = p.partition(5);

        // Then
        assertEquals(2, partitions.size());
        assertTrue(partitions.containsKey("check-10"));
        assertTrue(partitions.containsKey("check-20"));

        ExecutionContext ctx10 = partitions.get("check-10");
        ExecutionContext ctx20 = partitions.get("check-20");

        assertEquals(10L, ctx10.getLong("checkId"));
        assertEquals(20L, ctx20.getLong("checkId"));

        verify(checkReader).findDueIds();
        verifyNoMoreInteractions(checkReader);
    }

    @Test
    @DisplayName("workerStep: creates a TaskletStep named workerStep")
    void workerStep_shouldCreateTaskletStep() {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();
        Tasklet tasklet = (contribution, chunkContext) -> RepeatStatus.FINISHED;

        // When
        Step step = config.workerStep(jobRepository, tasklet);

        // Then
        assertNotNull(step);
        assertEquals("workerStep", step.getName());
    }

    @Test
    @DisplayName("partitionExecutor: configures SimpleAsyncTaskExecutor from HealthCheckJobProps")
    void partitionExecutor_shouldConfigureExecutorFromProps() {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();
        WorkerStepProps workerStepProps = new WorkerStepProps(
                true,
                "hc-worker-",
                8
        );
        ScheduleProps scheduleProps = new ScheduleProps(
                true,
                "0 * * * * *",
                "UTC",
                60
        );
        HealthCheckJobProps props = new HealthCheckJobProps(workerStepProps, scheduleProps);

        // When
        TaskExecutor executor = config.partitionExecutor(props);

        // Then
        assertNotNull(executor);
        assertInstanceOf(SimpleAsyncTaskExecutor.class, executor);
        SimpleAsyncTaskExecutor simple = (SimpleAsyncTaskExecutor) executor;
        assertEquals("hc-worker-", simple.getThreadNamePrefix());
        assertEquals(8, simple.getConcurrencyLimit());
        // the virtual threads flag is not critical for test correctness, but we check it if available
        try {
            var method = SimpleAsyncTaskExecutor.class.getMethod("isVirtualThreads");
            boolean virtual = (boolean) method.invoke(simple);
            assertTrue(virtual);
        } catch (NoSuchMethodException ignored) {
            // older Spring version without virtual threads — just skip the check
        } catch (Exception e) {
            fail("Error while checking virtualThreads flag: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("checkTasklet: calls CheckExecution.execute with checkId and returns RepeatStatus.FINISHED")
    void checkTasklet_shouldExecuteCheckAndReturnFinished() throws Exception {
        // Given
        HealthCheckJobConfig config = new HealthCheckJobConfig();
        Long checkId = 123L;

        // When
        Tasklet tasklet = config.checkTasklet(checkId, checkExecution);
        RepeatStatus status = tasklet.execute(null, null);

        // Then
        assertEquals(RepeatStatus.FINISHED, status);
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
        verify(checkExecution).execute(idCaptor.capture());
        assertEquals(checkId, idCaptor.getValue());
        verifyNoMoreInteractions(checkExecution);
    }
}
