package com.hmap.backend.security;

import com.hmap.backend.auth.entity.Auth;
import com.hmap.backend.auth.repository.AuthRepository;
import com.hmap.backend.auth.service.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityFilterTest {

    private static final String EMAIL = "staff@example.invalid";
    private static final String TOKEN = "fixture";

    @Mock
    private TokenService tokenService;
    @Mock
    private AuthRepository authRepository;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doesNotAuthenticateDisabledUserWithValidToken() throws Exception {
        var user = Auth.builder().email(EMAIL).active(false).build();

        assertThat(runFilter(user)).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void authenticatesEnabledUserWithValidToken() throws Exception {
        var user = spy(Auth.builder().email(EMAIL).active(true).build());
        doReturn(List.of()).when(user).getAuthorities();

        assertThat(runFilter(user)).isNotNull();
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isSameAs(user);
    }

    private jakarta.servlet.ServletRequest runFilter(Auth user) throws Exception {
        when(tokenService.getSubject(TOKEN)).thenReturn(EMAIL);
        when(authRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN);
        var chain = new MockFilterChain();

        new SecurityFilter(tokenService, authRepository)
                .doFilter(request, new MockHttpServletResponse(), chain);
        return chain.getRequest();
    }
}
