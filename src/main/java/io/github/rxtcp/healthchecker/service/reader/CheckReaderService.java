package io.github.rxtcp.healthchecker.service.reader;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.repository.CheckRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.transaction.annotation.Isolation.READ_COMMITTED;

/**
 * Service responsible for reading {@link Check} entities.
 *
 * <p>Provides methods to obtain identifiers of checks that are due for execution
 * and to load a single check together with its associated profile.</p>
 */
@Service
public class CheckReaderService implements CheckReader {

    /**
     * Repository for accessing {@link Check} entities.
     */
    private final CheckRepository checkRepository;

    /**
     * Creates a new {@link CheckReaderService} backed by the given {@link CheckRepository}.
     *
     * @param checkRepository repository used to query checks
     */
    @Autowired
    public CheckReaderService(CheckRepository checkRepository) {
        this.checkRepository = checkRepository;
    }

    /**
     * Returns identifiers of checks that are currently due for execution.
     *
     * <p>The determination of "due" checks is delegated to
     * {@link CheckRepository#findDueCheckIdsNow()}.</p>
     *
     * @return list of identifiers of checks ready to be executed
     */
    @Transactional(readOnly = true, isolation = READ_COMMITTED)
    @Override
    public List<Long> findDueIds() {
        return checkRepository.findDueCheckIdsNow();
    }

    /**
     * Finds a {@link Check} by its identifier, loading it together with
     * the necessary profile information.
     *
     * @param id identifier of the check
     * @return the corresponding {@link Check} entity
     * @throws EntityNotFoundException if no check with the given identifier exists
     */
    @Transactional(readOnly = true, isolation = READ_COMMITTED)
    @Override
    public Check findWithProfileById(long id) {
        return checkRepository.findWithProfileById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Entity Check not found: id=%d".formatted(id)
                ));

    }
}
