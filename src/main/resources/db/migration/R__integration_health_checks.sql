SELECT health_checker.register_rest_api_check(
               p_name => 'Google',
               p_description => '',
               p_url => 'https://www.google.com/generate_204',
               p_http_method_code => 'GET',
               p_enabled => TRUE,
               p_run_interval_min => 1,
               p_timeout_seconds => 30,
               p_headers => '',
               p_request_body => '',
               p_expected_http_code => 204
       );

SELECT health_checker.register_rest_api_check(
               p_name => 'Apple',
               p_description => '',
               p_url => 'http://captive.apple.com/hotspot-detect.html',
               p_http_method_code => 'GET',
               p_enabled => TRUE,
               p_run_interval_min => 1,
               p_timeout_seconds => 30,
               p_headers => '',
               p_request_body => '',
               p_expected_http_code => 200
       );

SELECT health_checker.register_rest_api_check(
               p_name => 'Microsoft',
               p_description => '',
               p_url => 'http://www.msftconnecttest.com/connecttest.txt',
               p_http_method_code => 'GET',
               p_enabled => TRUE,
               p_run_interval_min => 1,
               p_timeout_seconds => 30,
               p_headers => '',
               p_request_body => '',
               p_expected_http_code => 200
       );

SELECT health_checker.register_rest_api_check(
               p_name => 'Mozilla Firefox',
               p_description => '',
               p_url => 'http://detectportal.firefox.com/canonical.html',
               p_http_method_code => 'GET',
               p_enabled => TRUE,
               p_run_interval_min => 1,
               p_timeout_seconds => 30,
               p_headers => '',
               p_request_body => '',
               p_expected_http_code => 200
       );

SELECT health_checker.register_rest_api_check(
               p_name => 'Linux',
               p_description => '',
               p_url => 'http://nmcheck.gnome.org/check_network_status.txt',
               p_http_method_code => 'GET',
               p_enabled => TRUE,
               p_run_interval_min => 1,
               p_timeout_seconds => 30,
               p_headers => '',
               p_request_body => '',
               p_expected_http_code => 200
       );