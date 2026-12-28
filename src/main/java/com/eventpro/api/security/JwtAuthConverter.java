package com.eventpro.api.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final Map<String, String> ROLE_AUTHORITIES = Map.of(
            "ADMIN", "ROLE_ADMIN",
            "CLIENT", "ROLE_CLIENT",
            "ORGANISATEUR", "ROLE_ORGANISATEUR"
    );

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        return new JwtAuthenticationToken(jwt, authorities);
    }

    Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        if (jwt == null) {
            return Collections.emptyList();
        }

        Object realmAccessValue = jwt.getClaim("realm_access");
        if (!(realmAccessValue instanceof Map<?, ?> realmAccess)) {
            return Collections.emptyList();
        }

        Object rolesValue = realmAccess.get("roles");
        if (!(rolesValue instanceof Collection<?> roles)) {
            return Collections.emptyList();
        }

        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        for (Object roleValue : roles) {
            if (!(roleValue instanceof String role)) {
                continue;
            }
            String authority = ROLE_AUTHORITIES.get(role);
            if (authority != null) {
                authorities.add(new SimpleGrantedAuthority(authority));
            }
        }
        return authorities;
    }
}
