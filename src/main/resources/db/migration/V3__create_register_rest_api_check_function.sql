-- ============================================================================
-- Function: health_checker.register_rest_api_check
--
-- Purpose:
--   Declarative registration/update of a REST check in three tables:
--     1) health_checker.check          – check "card"
--     2) health_checker.check_profile  – check profile (type)
--     3) health_checker.check_rest_api – REST call parameters
--
--   The function implements an upsert (INSERT ... ON CONFLICT DO UPDATE) based on
--   the unique check name (health_checker.check.name), so it is safe to call:
--     - multiple times;
--     - from a repeatable Flyway migration (on_health_checkers.sql);
--     - on a DB where some checks have already been created.
--
--   Thus, the file with the list of checks becomes a "source of truth":
--     - new check  → INSERT,
--     - existing   → UPDATE of its parameters.
--
--   The check type code 'REST_API' must stay in sync with the domain model (Java enum).
--
-- Return value:
--   BIGINT – the check identifier (check.id).
--
-- Idempotency:
--   The function can be called any number of times with the same p_name – the
--   database will contain a single check record whose parameters correspond to
--   the last function call.
-- ============================================================================

CREATE OR REPLACE FUNCTION health_checker.register_rest_api_check(
    -- Unique check name (used as the key for the upsert into health_checker.check)
    p_name text,

    -- Human-readable check description (for UI / logs / admin tools)
    p_description text,
    -- Full URL for the REST request.
    -- Example: 'https://service.domain/api/v1/health'
    p_url text,
    -- HTTP method used to call the service: 'GET', 'POST', 'PUT'.
    -- Defaults to 'GET' if not explicitly specified.
    p_http_method_code text DEFAULT 'GET',
    -- Flag indicating whether the check is enabled:
    --   TRUE  – scheduler may execute the check;
    --   FALSE – the check exists but is not triggered automatically.
    p_enabled boolean DEFAULT true,

    -- Interval between check executions in minutes.
    p_run_interval_min integer DEFAULT 5,

    -- HTTP request timeout in seconds.
    p_timeout_seconds integer DEFAULT 30,
    -- HTTP request headers as TEXT.
    -- Common case – JSON string: '{"Content-Type":"application/json"}'.
    -- Stored as-is in the DB (TEXT); interpretation is on the Java side.
    p_headers text DEFAULT NULL,

    -- HTTP request body (payload) as TEXT.
    p_request_body text DEFAULT NULL,
    -- Expected HTTP status code.
    -- Examples:
    --   200 – OK,
    --   201 – CREATED,
    --   204 – NO CONTENT, etc.
    p_expected_http_code integer DEFAULT 200
)
    RETURNS bigint
    LANGUAGE plpgsql
AS
$$
DECLARE
    -- Local variable for the ID of the record in health_checker.check
    v_check_id   bigint;

    -- Local variable for the ID of the record in health_checker.check_profile
    -- (which is also used as PK/FK in health_checker.check_rest_api)
    v_profile_id bigint;
BEGIN
    --------------------------------------------------------------------------
    -- 1. Upsert the check "card" in health_checker.check
    --
    --   - Inserts a new check if name does not exist yet.
    --   - If a record with the same name already exists (UNIQUE (name)),
    --     performs an UPDATE.
    --
    --   Important:
    --     - next_run_at is set only on INSERT – on UPDATE we deliberately
    --       leave this field untouched to avoid breaking the schedule for
    --       already running checks.
    --------------------------------------------------------------------------
    INSERT INTO health_checker.check (name,
                                      description,
                                      enabled,
                                      run_interval_min,
                                      next_run_at,
                                      type_code)
    VALUES (p_name,
            p_description,
            p_enabled,
            p_run_interval_min,
            NOW(), -- initial next_run_at when the check is created
            'REST_API' -- check type code; must match the domain model
           )
    ON CONFLICT (name) DO UPDATE
        SET description      = EXCLUDED.description,
            enabled          = EXCLUDED.enabled,
            run_interval_min = EXCLUDED.run_interval_min,
            -- next_run_at is intentionally NOT updated to preserve scheduler behavior
            type_code        = EXCLUDED.type_code
    RETURNING id INTO v_check_id;
    -- capture the check ID into a local variable

    --------------------------------------------------------------------------
    -- 2. Upsert the check profile in health_checker.check_profile
    --
    --   Ensures that each check (check.id) has exactly one profile
    --   (UNIQUE (check_id)).
    --
    --   - If there is no profile yet -> insert it.
    --   - If it exists -> update type_code so it remains consistent with check.
    --------------------------------------------------------------------------
    INSERT INTO health_checker.check_profile (check_id, type_code)
    VALUES (v_check_id, 'REST_API')
    ON CONFLICT (check_id) DO UPDATE
        SET type_code = EXCLUDED.type_code
    RETURNING id INTO v_profile_id;
    -- profile ID = PK for check_rest_api

    --------------------------------------------------------------------------
    -- 3. Upsert the REST profile in health_checker.check_rest_api
    --
    --   Logic:
    --     - profile id (v_profile_id) = PK/FK in table check_rest_api;
    --     - if the REST profile does not exist yet, this INSERT creates it;
    --     - if it already exists, all configurable fields are updated
    --       (URL, method, timeout, headers, body, expected HTTP code).
    --
    --   As a result, any changes to URL/timeout/expected_http_code in the SQL
    --   file will be reflected in the check configuration after the next
    --   Flyway run.
    --------------------------------------------------------------------------
    INSERT INTO health_checker.check_rest_api (id,
                                               url,
                                               http_method_code,
                                               timeout_seconds,
                                               headers,
                                               request_body,
                                               expected_http_code)
    VALUES (v_profile_id, -- strong link between the REST profile and profile.id
            p_url,
            p_http_method_code,
            p_timeout_seconds,
            p_headers,
            p_request_body,
            p_expected_http_code)
    ON CONFLICT (id) DO UPDATE
        SET url                = EXCLUDED.url,
            http_method_code   = EXCLUDED.http_method_code,
            timeout_seconds    = EXCLUDED.timeout_seconds,
            headers            = EXCLUDED.headers,
            request_body       = EXCLUDED.request_body,
            expected_http_code = EXCLUDED.expected_http_code;

    --------------------------------------------------------------------------
    -- 4. Return the check ID (check.id) so that the function result can be
    --    used in other SQL expressions if needed.
    --
    --    Example usage:
    --      SELECT health_checker.register_rest_api_check(...);
    --
    --    Typically, the return value can be ignored when the function is
    --    called purely as a declarative data migration.
    --------------------------------------------------------------------------
    RETURN v_check_id;
END;
$$;
