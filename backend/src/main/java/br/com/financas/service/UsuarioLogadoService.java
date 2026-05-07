package br.com.financas.service;

import br.com.financas.domain.entity.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioLogadoService {

    public Usuario getUsuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Usuario) {
            return (Usuario) auth.getPrincipal();
        }
        throw new IllegalStateException("Usuario nao autenticado");
    }

    public Long getUsuarioLogadoId() {
        return getUsuarioLogado().getId();
    }
}
