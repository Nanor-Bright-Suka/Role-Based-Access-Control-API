package com.nanor.inventorysystem.exceptions;

public record ErrorDetails(String timestamp, int status, String error, String message) {
}
