package com.cideco.monitoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.cideco.monitoring.filters.BasicCredentialsFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

class BasicCredentialsFilterTest {

    private final BasicCredentialsFilter filter = new BasicCredentialsFilter("test", "test");

    @Test
    void propagatesAnExceptionFromTheAuthenticatedChain() {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic dGVzdDp0ZXN0");
        var response = new MockHttpServletResponse();
        var failure = new ServletException("downstream failure");

        assertSame(failure, assertThrows(ServletException.class,
                () -> filter.doFilter(request, response, (req, res) -> { throw failure; })));
    }

    @Test
    void rejectsMalformedCredentialsWithoutCallingTheChain() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic !!!");
        var response = new MockHttpServletResponse();
        var chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        verifyNoInteractions(chain);
    }
}
