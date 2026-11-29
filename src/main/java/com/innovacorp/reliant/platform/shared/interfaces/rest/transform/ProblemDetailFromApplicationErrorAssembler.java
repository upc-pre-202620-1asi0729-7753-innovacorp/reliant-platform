package com.innovacorp.reliant.platform.shared.interfaces.rest.transform;

import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Transforms ApplicationError instances into RFC 9457 ProblemDetail responses.
 */
@NullMarked
public final class ProblemDetailFromApplicationErrorAssembler {

    private static final String MESSAGES_BASENAME = "messages";
    private static final String ERROR_TYPE_PREFIX = "/api/v1/errors/";

    private ProblemDetailFromApplicationErrorAssembler() {
    }

    public static ProblemDetail toProblemDetailFromApplicationError(ApplicationError error) {
        HttpStatusCode status = toStatusFromErrorCode(error.code());
        String localizedDetails = toLocalizedDetailsOrRaw(error.details());
        String localizedMessage = toLocalizedMessageFromApplicationError(error, localizedDetails);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, localizedMessage);
        problemDetail.setType(toProblemTypeUri(error.code()));
        problemDetail.setTitle(toProblemTitle(error.code(), status));
        problemDetail.setProperty("code", error.code());

        if (localizedDetails != null && !localizedDetails.isBlank()) {
            problemDetail.setProperty("details", localizedDetails);
        }

        return problemDetail;
    }

    /**
     * Domain guards throw {@code IllegalArgumentException} with a message-bundle key (e.g.
     * {@code "validation.ruc.format"}) instead of an English sentence, and the application layer copies that
     * key into {@link ApplicationError#details()}. This resolves it through the {@code messages} bundle for the
     * request locale, falling back to the raw text when it is not a known key (an identifier, a free sentence).
     *
     * @param details the error details, expected to be a bundle key
     * @return the localized details, or the raw details when they do not resolve to a known key
     */
    public static @Nullable String toLocalizedDetailsOrRaw(@Nullable String details) {
        if (details == null || details.isBlank()) {
            return details;
        }
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, LocaleContextHolder.getLocale());
            if (bundle.containsKey(details)) {
                return bundle.getString(details);
            }
        } catch (MissingResourceException ignored) {
            // fall through to the raw details
        }
        return details;
    }

    public static ResponseEntity<ProblemDetail> toResponseFromApplicationError(ApplicationError error) {
        ProblemDetail problemDetail = toProblemDetailFromApplicationError(error);
        return ResponseEntity.status(problemDetail.getStatus()).body(problemDetail);
    }

    private static URI toProblemTypeUri(String errorCode) {
        String slug = switch (errorCode) {
            case "VALIDATION_ERROR" -> "validation-error";
            case "BUSINESS_RULE_VIOLATION" -> "business-rule-violation";
            case "UNEXPECTED_ERROR" -> "unexpected-error";
            case "ACCESS_FORBIDDEN" -> "access-forbidden";
            case "SERVICE_UNAVAILABLE" -> "service-unavailable";
            case String s when s.endsWith("_NOT_FOUND") -> "not-found";
            case String s when s.endsWith("_CONFLICT") -> "conflict";
            default -> errorCode.toLowerCase(Locale.ROOT).replace('_', '-');
        };
        return URI.create(ERROR_TYPE_PREFIX + slug);
    }

    private static String toProblemTitle(String errorCode, HttpStatusCode status) {
        return switch (errorCode) {
            case "VALIDATION_ERROR" -> "Validation Error";
            case "BUSINESS_RULE_VIOLATION" -> "Business Rule Violation";
            case "ACCESS_FORBIDDEN" -> "Access Forbidden";
            case "SERVICE_UNAVAILABLE" -> "Service Unavailable";
            case String s when s.endsWith("_NOT_FOUND") -> "Resource Not Found";
            case String s when s.endsWith("_CONFLICT") -> "Resource Conflict";
            default -> status instanceof HttpStatus httpStatus ? httpStatus.getReasonPhrase() : "Error";
        };
    }

    private static String toLocalizedMessageFromApplicationError(ApplicationError error, @Nullable String localizedDetails) {
        String details = localizedDetails == null ? "" : localizedDetails;
        String specificKey = toSpecificMessageKeyFromErrorCode(error.code());
        String specificMessage = toLocalizedMessageOrNull(specificKey, details, toEntityNameFromErrorCode(error.code()));
        if (specificMessage != null) {
            return specificMessage;
        }

        String fallbackKey = toMessageKeyFromErrorCode(error.code());
        return toLocalizedMessageWithFallback(
                fallbackKey,
                error.message(),
                details,
                toEntityNameFromErrorCode(error.code())
        );
    }

    private static String toSpecificMessageKeyFromErrorCode(String errorCode) {
        return "error.%s.message".formatted(errorCode.toLowerCase(Locale.ROOT).replace('_', '-'));
    }

    private static String toMessageKeyFromErrorCode(String errorCode) {
        return switch (errorCode) {
            case "VALIDATION_ERROR" -> "error.validation.message";
            case "BUSINESS_RULE_VIOLATION" -> "error.business-rule.message";
            case "UNEXPECTED_ERROR" -> "error.unexpected.message";
            case "ACCESS_FORBIDDEN" -> "error.access-forbidden.message";
            case "SERVICE_UNAVAILABLE" -> "error.service-unavailable.message";
            case String s when s.endsWith("_NOT_FOUND") -> "error.not-found.message";
            case String s when s.endsWith("_CONFLICT") -> "error.conflict.message";
            default -> "error.generic.message";
        };
    }

    private static String toEntityNameFromErrorCode(String errorCode) {
        if (errorCode.endsWith("_NOT_FOUND")) {
            return errorCode.replace("_NOT_FOUND", "").toLowerCase(Locale.ROOT);
        }
        if (errorCode.endsWith("_CONFLICT")) {
            return errorCode.replace("_CONFLICT", "").toLowerCase(Locale.ROOT);
        }
        return "resource";
    }

    private static @Nullable String toLocalizedMessageOrNull(String key, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, locale);
            if (!bundle.containsKey(key)) {
                return null;
            }
            String template = bundle.getString(key);
            return MessageFormat.format(template, args);
        } catch (MissingResourceException ex) {
            return null;
        }
    }

    private static String toLocalizedMessageWithFallback(String key, String fallback, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, locale);
            if (!bundle.containsKey(key)) {
                return fallback;
            }
            String template = bundle.getString(key);
            return MessageFormat.format(template, args);
        } catch (MissingResourceException ex) {
            return fallback;
        }
    }

    public static HttpStatusCode toStatusFromErrorCode(String errorCode) {
        return switch (errorCode) {
            case "VALIDATION_ERROR" -> HttpStatus.BAD_REQUEST;
            case "ACCESS_FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "SERVICE_UNAVAILABLE" -> HttpStatus.SERVICE_UNAVAILABLE;
            case String s when s.endsWith("_NOT_FOUND") -> HttpStatus.NOT_FOUND;
            case "BUSINESS_RULE_VIOLATION" -> HttpStatusCode.valueOf(422);
            case String s when s.endsWith("_CONFLICT") -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}