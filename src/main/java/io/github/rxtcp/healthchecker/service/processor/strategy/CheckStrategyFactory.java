package io.github.rxtcp.healthchecker.service.processor.strategy;

import io.github.rxtcp.healthchecker.domain.CheckType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for resolving {@link CheckStrategy} instances by {@link CheckType}.
 *
 * <p>Internally keeps a registry mapping {@code CheckType → CheckStrategy} based on
 * all {@link CheckStrategy} beans available in the application context.</p>
 */
@Component
public class CheckStrategyFactory {

    /**
     * Registry of strategies keyed by check type.
     */
    private final Map<CheckType, CheckStrategy> strategies;

    /**
     * Registers all available {@link CheckStrategy} beans.
     *
     * <p>The constructor builds an internal map from {@link CheckType} to strategy.
     * If more than one strategy is registered for the same {@link CheckType}, an
     * {@link IllegalStateException} is thrown by {@link Collectors#toMap}.</p>
     *
     * @param strategyList list of strategy beans discovered by Spring
     * @throws IllegalStateException if duplicate strategy types are encountered
     */
    public CheckStrategyFactory(List<CheckStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        CheckStrategy::getType,
                        Function.identity()
                ));
    }

    /**
     * Returns a strategy for the given check type.
     *
     * @param type check type to resolve a strategy for (may be {@code null})
     * @return matching {@link CheckStrategy}, or {@code null} if there is no strategy for the given type
     */
    public CheckStrategy getStrategy(CheckType type) {
        return strategies.get(type);
    }
}
