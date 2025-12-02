package io.github.rxtcp.healthchecker.configuration;

import io.github.rxtcp.healthchecker.configuration.properties.JobLauncherProps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@ExtendWith(MockitoExtension.class)
class JobLauncherConfigTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private TaskExecutor taskExecutor;

    @Test
    @DisplayName("asyncJobLauncher: creates a TaskExecutorJobLauncher with the given dependencies")
    void asyncJobLauncher_shouldCreateTaskExecutorJobLauncher() throws Exception {
        // Given
        JobLauncherConfig config = new JobLauncherConfig();

        // When
        JobLauncher launcher = config.asyncJobLauncher(jobRepository, taskExecutor);

        // Then
        assertNotNull(launcher);
        assertInstanceOf(TaskExecutorJobLauncher.class, launcher);
    }

    @Test
    @DisplayName("jobLauncherExecutor: configures SimpleAsyncTaskExecutor from JobLauncherProps")
    void jobLauncherExecutor_shouldConfigureExecutorFromProps() {
        // Given
        JobLauncherConfig config = new JobLauncherConfig();
        boolean virtualThreadsEnabled = true;
        String threadNamePrefix = "job-launcher-";
        int concurrencyLimit = 10;
        JobLauncherProps props = new JobLauncherProps(
                virtualThreadsEnabled,
                threadNamePrefix,
                concurrencyLimit
        );

        // When
        TaskExecutor executor = config.jobLauncherExecutor(props);

        // Then
        assertNotNull(executor);
        assertInstanceOf(SimpleAsyncTaskExecutor.class, executor);
        SimpleAsyncTaskExecutor simple = (SimpleAsyncTaskExecutor) executor;
        assertEquals(threadNamePrefix, simple.getThreadNamePrefix());
        assertEquals(concurrencyLimit, simple.getConcurrencyLimit());

        // check virtualThreads if the corresponding method exists (for older Spring versions)
        try {
            var method = SimpleAsyncTaskExecutor.class.getMethod("isVirtualThreads");
            boolean actualVirtual = (boolean) method.invoke(simple);
            assertEquals(virtualThreadsEnabled, actualVirtual);
        } catch (NoSuchMethodException ignored) {
            // older Spring version without virtual threads support — no check needed
        } catch (Exception e) {
            fail("Error while checking virtualThreads flag: " + e.getMessage());
        }
    }
}
