package com.juniorjaimes.practica1CyberShield.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

public class ApiKeyAuthenticationToken extends AbstractAuthenticationToken{
    private final String apiKey;

    // Cuando el filtro intercepta el token pero aún no sabe si es válido
    public ApiKeyAuthenticationToken(String apiKey) {
        super(AuthorityUtils.NO_AUTHORITIES);
        this.apiKey = apiKey;
        setAuthenticated(false);
    }

    // Cuando el token ya fue validado con éxito y se le asigna el rol de Auditor
    public ApiKeyAuthenticationToken(String apiKey, boolean authenticated) {
        super(AuthorityUtils.commaSeparatedStringToAuthorityList("ROLE_AUDITOR"));
        this.apiKey = apiKey;
        setAuthenticated(authenticated);
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    @Override
    public Object getPrincipal() {
        return "Auditor_System_User";
    }
}
