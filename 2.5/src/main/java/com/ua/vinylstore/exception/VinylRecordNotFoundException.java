package com.ua.vinylstore.exception;

public class VinylRecordNotFoundException extends RuntimeException {
    public VinylRecordNotFoundException(Long id) { super("Платівку з id=" + id + " не знайдено"); }
}
