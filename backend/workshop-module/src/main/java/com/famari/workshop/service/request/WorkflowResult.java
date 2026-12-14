package com.famari.workshop.service.request;

/**
 * Result of a workflow action: the updated DTO and the message for the user. The message depends on
 * what happened (e.g. "SMS notification sent" or "SMS notification failed: ..."), as in the PHP flash messages.
 */
public record WorkflowResult<T>(T data, String message) {
}
