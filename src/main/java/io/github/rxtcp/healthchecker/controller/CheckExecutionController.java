package io.github.rxtcp.healthchecker.controller;

import io.github.rxtcp.healthchecker.service.CheckExecution;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for ad-hoc execution of health checks.
 *
 * <p>Base path: {@code /api/v1/checks}.</p>
 *
 * <p>The controller is enabled only when the property
 * {@code health-checker.controller.check-execution.enabled} is set to {@code true}.</p>
 */
@RestController
@ConditionalOnProperty(name = "health-checker.controller.check-execution.enabled", havingValue = "true")
@RequestMapping("/api/v1/checks")
public class CheckExecutionController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CheckExecutionController.class);

    /**
     * Service responsible for executing a single check.
     */
    private final CheckExecution checkExecution;

    /**
     * Creates a new controller that delegates check execution to the given service.
     *
     * @param checkExecution service used to execute checks by their identifier
     */
    @Autowired
    public CheckExecutionController(CheckExecution checkExecution) {
        this.checkExecution = checkExecution;
    }

    /**
     * Triggers execution of the check with the given identifier.
     *
     * <p>Returns HTTP 204 (No Content) after the execution has been invoked.</p>
     *
     * @param id positive identifier of the check to execute
     * @return a {@link ResponseEntity} with HTTP status 204 (No Content)
     */
    @PostMapping("/{id}/executions")
    public ResponseEntity<Void> execute(@PathVariable @Positive Long id) {
        LOGGER.info("Check id={}. START", id);
        checkExecution.execute(id);
        LOGGER.info("Check id={}. END", id);
        return ResponseEntity.noContent().build();
    }
}
