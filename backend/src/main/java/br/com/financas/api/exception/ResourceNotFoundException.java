package br.com.financas.api.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entidade, Object id) {
        return new ResourceNotFoundException(entidade + " nao encontrado(a) com id " + id);
    }
}
