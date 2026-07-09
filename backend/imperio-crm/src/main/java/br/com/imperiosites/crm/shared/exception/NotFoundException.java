package br.com.imperiosites.crm.shared.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
    public NotFoundException(String entity, Object id) { super("%s not found with id: %s".formatted(entity, id)); }
}
