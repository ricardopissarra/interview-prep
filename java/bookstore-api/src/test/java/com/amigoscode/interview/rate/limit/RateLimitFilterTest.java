package com.amigoscode.interview.rate.limit;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.security.Principal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RateLimitFilterTest {

    private static final int LIMIT = 100;

    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        filter = new RateLimitFilter();
    }

    @Test
    void should_allow_request_within_limit_and_set_headers() throws Exception {
        MockHttpServletRequest request = requestFrom("1.2.3.4");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getHeader("X-RateLimit-Limit")).isEqualTo(String.valueOf(LIMIT));
        assertThat(response.getHeader("X-RateLimit-Remaining")).isEqualTo(String.valueOf(LIMIT - 1));
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void should_reject_request_once_limit_exceeded() throws Exception {
        MockHttpServletRequest request = requestFrom("5.6.7.8");

        for (int i = 0; i < LIMIT; i++) {
            filter.doFilterInternal(request, new MockHttpServletResponse(), mock(FilterChain.class));
        }

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);

        verifyNoInteractions(chain);
        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader("X-RateLimit-Remaining")).isEqualTo("0");
        assertThat(response.getHeader("Retry-After")).isNotNull();
        assertThat(response.getContentAsString()).contains("Too Many Requests");
    }

    @Test
    void should_track_separate_buckets_per_client() throws Exception {
        MockHttpServletRequest clientA = requestFrom("1.1.1.1");
        MockHttpServletRequest clientB = requestFrom("2.2.2.2");

        for (int i = 0; i < LIMIT; i++) {
            filter.doFilterInternal(clientA, new MockHttpServletResponse(), mock(FilterChain.class));
        }

        MockHttpServletResponse responseA = new MockHttpServletResponse();
        filter.doFilterInternal(clientA, responseA, mock(FilterChain.class));
        assertThat(responseA.getStatus()).isEqualTo(429);

        MockHttpServletResponse responseB = new MockHttpServletResponse();
        FilterChain chainB = mock(FilterChain.class);
        filter.doFilterInternal(clientB, responseB, chainB);
        verify(chainB).doFilter(clientB, responseB);
        assertThat(responseB.getStatus()).isEqualTo(200);
    }

    @Test
    void should_key_bucket_by_principal_when_authenticated() throws Exception {
        MockHttpServletRequest request = requestFrom("9.9.9.9");
        request.setUserPrincipal((Principal) () -> "alice");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getHeader("X-RateLimit-Remaining")).isEqualTo(String.valueOf(LIMIT - 1));
    }

    private MockHttpServletRequest requestFrom(String remoteAddr) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(remoteAddr);
        return request;
    }

}
