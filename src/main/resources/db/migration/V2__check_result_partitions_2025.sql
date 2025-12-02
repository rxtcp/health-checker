-- ======================================================================
-- Partitions for health_checker.check_result for November–December 2025
-- ======================================================================

-- Partition for rows with started_at in [2025-11-01, 2025-12-01)
CREATE TABLE IF NOT EXISTS health_checker.check_result_2025_11
    PARTITION OF health_checker.check_result
        FOR VALUES FROM ('2025-11-01') TO ('2025-12-01');

COMMENT ON TABLE health_checker.check_result_2025_11 IS
    'Partition of health_checker.check_result for started_at in [2025-11-01, 2025-12-01).';

-- Partition for rows with started_at in [2025-12-01, 2026-01-01)
CREATE TABLE IF NOT EXISTS health_checker.check_result_2025_12
    PARTITION OF health_checker.check_result
        FOR VALUES FROM ('2025-12-01') TO ('2026-01-01');

COMMENT ON TABLE health_checker.check_result_2025_12 IS
    'Partition of health_checker.check_result for started_at in [2025-12-01, 2026-01-01).';
