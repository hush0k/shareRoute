package com.hush0k.shareRoute.common.exception;

import com.hush0k.shareRoute.auth.internal.exception.InvalidCredentialsExceptions;
import com.hush0k.shareRoute.auth.internal.exception.NotMatchPasswordsException;
import com.hush0k.shareRoute.auth.internal.exception.TooManyLoginAttemptsException;
import com.hush0k.shareRoute.auth.internal.exception.UserWithEmailAlreadyExists;
import com.hush0k.shareRoute.auth.internal.exception.UserWithNicknameAlreadyExists;
import com.hush0k.shareRoute.comment.internal.exception.CommentAccessDeniedException;
import com.hush0k.shareRoute.comment.internal.exception.CommentNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.CommentPostNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.CommentRouteNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.InvalidCommentParentException;
import com.hush0k.shareRoute.companion.internal.exception.DuplicateJoinRequestException;
import com.hush0k.shareRoute.companion.internal.exception.JoinNotAllowedException;
import com.hush0k.shareRoute.companion.internal.exception.InvalidPeopleCountException;
import com.hush0k.shareRoute.companion.internal.exception.TripRouteNotFoundException;
import com.hush0k.shareRoute.companion.internal.exception.TripTransportRequiredException;
import com.hush0k.shareRoute.companion.internal.exception.InvalidTripDatesException;
import com.hush0k.shareRoute.companion.internal.exception.JoinRequestNotFoundException;
import com.hush0k.shareRoute.companion.internal.exception.OwnTripRequestException;
import com.hush0k.shareRoute.companion.internal.exception.RequestAlreadyDecidedException;
import com.hush0k.shareRoute.companion.internal.exception.TripAccessDeniedException;
import com.hush0k.shareRoute.companion.internal.exception.TripClosedException;
import com.hush0k.shareRoute.companion.internal.exception.TripNotFoundException;
import com.hush0k.shareRoute.followers.internal.exception.UserAlreadyFollowUserException;
import com.hush0k.shareRoute.followers.internal.exception.UserFollowThemselvesException;
import com.hush0k.shareRoute.gamefication.internal.achievement.exceptions.AchievementConditionNotFoundException;
import com.hush0k.shareRoute.gamefication.internal.achievement.exceptions.AchievementNotFoundException;
import com.hush0k.shareRoute.gamefication.internal.achievement.exceptions.AchievementTranslationNotFoundException;
import com.hush0k.shareRoute.gamefication.internal.archetype.exceptions.NotPublishedArchetypeException;
import com.hush0k.shareRoute.gamefication.internal.rank.exceptions.RankNotFoundException;
import com.hush0k.shareRoute.gamefication.internal.rank.exceptions.RankTranslationNotFoundException;
import com.hush0k.shareRoute.geography.internal.city.exceptions.CityCountryMismatchException;
import com.hush0k.shareRoute.geography.internal.city.exceptions.CityNotFoundException;
import com.hush0k.shareRoute.geography.internal.cityTranslation.exceptions.CityTranslationNotFoundException;
import com.hush0k.shareRoute.geography.internal.country.exceptions.CountryNotFoundException;
import com.hush0k.shareRoute.geography.internal.countryTranslation.exceptions.CountryTranslationNotFoundException;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import com.hush0k.shareRoute.notification.internal.exception.NotificationNotFoundException;
import com.hush0k.shareRoute.media.internal.exception.MediaStorageException;
import com.hush0k.shareRoute.post.internal.exception.PostAccessDeniedException;
import com.hush0k.shareRoute.post.internal.exception.PostImageNotFoundException;
import com.hush0k.shareRoute.post.internal.exception.PostImagesLimitException;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.exception.PostNotPublishableException;
import com.hush0k.shareRoute.route.internal.exception.InvalidRouteDatesException;
import com.hush0k.shareRoute.route.internal.exception.RouteAccessDeniedException;
import com.hush0k.shareRoute.route.internal.exception.RouteMediaNotFoundException;
import com.hush0k.shareRoute.route.internal.exception.RouteNotFoundException;
import com.hush0k.shareRoute.route.internal.exception.RouteSelfRatingException;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.user.internal.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String resolve(MessageKeyException ex) {
        return messageSource.getMessage(ex.getMessageKey(), ex.getArgs(), LocaleContextHolder.getLocale());
    }

    // --- общие / сквозные исключения ---

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .toList();

        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "Input validation error",
                Instant.now(),
                request.getRequestURI(),
                details
        ));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleParamValidation(HandlerMethodValidationException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "Invalid request parameter",
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReference(PropertyReferenceException ex, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_SORT_PROPERTY",
                "Invalid sort property: " + ex.getPropertyName(),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return unauthorized(request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return unauthorized(request);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_DENIED",
                "Access denied",
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    private ResponseEntity<ErrorResponse> unauthorized(HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "UNAUTHORIZED",
                "Authentication required",
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "USER_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserNotFoundByEmail.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundByEmail ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "USER_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }


    @ExceptionHandler(UserNotFoundByNicknameException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundByNicknameException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "USER_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailExists(EmailAlreadyExistsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "EMAIL_ALREADY_EXISTS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(NicknameAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleNicknameExists(NicknameAlreadyExistsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "NICKNAME_ALREADY_EXISTS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPassword(InvalidPasswordException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_PASSWORD",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserAlreadyFollowUserException.class)
    public ResponseEntity<ErrorResponse> handleUserAlreadyFollowUser(UserAlreadyFollowUserException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "USER_ALREADY_FOLLOWED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserFollowThemselvesException.class)
    public ResponseEntity<ErrorResponse> handleUserFollowThemselves(UserFollowThemselvesException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "USER_FOLLOW_THEMSELVES",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserWithEmailAlreadyExists.class)
    public ResponseEntity<ErrorResponse> handleUserFollowThemselves(UserWithEmailAlreadyExists ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "EMAIL_ALREADY_EXISTS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(UserWithNicknameAlreadyExists.class)
    public ResponseEntity<ErrorResponse> handleUserWithNicknameAlreadyExists(UserWithNicknameAlreadyExists ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "NICKNAME_ALREADY_EXISTS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(NotMatchPasswordsException.class)
    public ResponseEntity<ErrorResponse> handleUserFollowThemselves(NotMatchPasswordsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "PASSWORDS_DO_NOT_MATCH",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidCredentialsExceptions.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsExceptions ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "INVALID_CREDENTIALS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyLoginAttempts(TooManyLoginAttemptsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ErrorResponse(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                "TOO_MANY_LOGIN_ATTEMPTS",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(NotPublishedArchetypeException.class)
    public ResponseEntity<ErrorResponse> handleNotPublishedArchetype(NotPublishedArchetypeException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "ARCHETYPE_NOT_PUBLISHED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RankNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRankNotFound(RankNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "RANK_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RankTranslationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRankTranslationNotFound(RankTranslationNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "RANK_TRANSLATION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(AchievementNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAchievementNotFound(AchievementNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ACHIEVEMENT_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(AchievementConditionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAchievementConditionNotFound(AchievementConditionNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ACHIEVEMENT_CONDITION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(AchievementTranslationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAchievementTranslationNotFound(AchievementTranslationNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ACHIEVEMENT_TRANSLATION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CountryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCountryNotFound(CountryNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "COUNTRY_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CountryTranslationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCountryTranslationNotFound(CountryTranslationNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "COUNTRY_TRANSLATION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CityCountryMismatchException.class)
    public ResponseEntity<ErrorResponse> handleCityCountryMismatch(CityCountryMismatchException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "CITY_COUNTRY_MISMATCH",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCityNotFound(CityNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "CITY_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CityTranslationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCityTranslationNotFound(CityTranslationNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "CITY_TRANSLATION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CommentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCommentNotFound(CommentNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "COMMENT_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CommentRouteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCommentRouteNotFound(CommentRouteNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "COMMENT_ROUTE_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CommentPostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCommentPostNotFound(CommentPostNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "POST_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(CommentAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleCommentAccessDenied(CommentAccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "COMMENT_ACCESS_DENIED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidCommentParentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCommentParent(InvalidCommentParentException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_COMMENT_PARENT",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound(PostNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "POST_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PostAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handlePostAccessDenied(PostAccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "POST_ACCESS_DENIED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RouteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRouteNotFound(RouteNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ROUTE_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RoutePointNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRoutePointNotFound(RoutePointNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ROUTE_POINT_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RouteMediaNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRouteMediaNotFound(RouteMediaNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "ROUTE_MEDIA_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RouteAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleRouteAccessDenied(RouteAccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ROUTE_ACCESS_DENIED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(RouteSelfRatingException.class)
    public ResponseEntity<ErrorResponse> handleRouteSelfRating(RouteSelfRatingException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "ROUTE_SELF_RATING",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidRouteDatesException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRouteDates(InvalidRouteDatesException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_ROUTE_DATES",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PostImageNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostImageNotFound(PostImageNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "POST_IMAGE_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PostNotPublishableException.class)
    public ResponseEntity<ErrorResponse> handlePostNotPublishable(PostNotPublishableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "POST_NOT_PUBLISHABLE",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(PostImagesLimitException.class)
    public ResponseEntity<ErrorResponse> handlePostImagesLimit(PostImagesLimitException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "POST_IMAGES_LIMIT",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleUploadTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(new ErrorResponse(
                HttpStatus.CONTENT_TOO_LARGE.value(),
                "FILE_TOO_LARGE",
                "File is too large (max 15 MB per file)",
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidImageException.class)
    public ResponseEntity<ErrorResponse> handleInvalidImage(InvalidImageException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_IMAGE",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(MediaStorageException.class)
    public ResponseEntity<ErrorResponse> handleMediaStorage(MediaStorageException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "MEDIA_STORAGE_ERROR",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    // --- companion ---

    @ExceptionHandler(TripNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTripNotFound(TripNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "COMPANION_TRIP_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(TripAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleTripAccessDenied(TripAccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "COMPANION_TRIP_ACCESS_DENIED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(TripClosedException.class)
    public ResponseEntity<ErrorResponse> handleTripClosed(TripClosedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "COMPANION_TRIP_CLOSED",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(InvalidTripDatesException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTripDates(InvalidTripDatesException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(), "INVALID_TRIP_DATES", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(JoinRequestNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleJoinRequestNotFound(JoinRequestNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(), "COMPANION_REQUEST_NOT_FOUND", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(RequestAlreadyDecidedException.class)
    public ResponseEntity<ErrorResponse> handleRequestAlreadyDecided(RequestAlreadyDecidedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(), "COMPANION_REQUEST_ALREADY_DECIDED", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(JoinNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleJoinNotAllowed(JoinNotAllowedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(), "COMPANION_JOIN_NOT_ALLOWED", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(InvalidPeopleCountException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPeopleCount(InvalidPeopleCountException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(), "INVALID_TRIP_PEOPLE_COUNT", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(TripRouteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTripRouteNotFound(TripRouteNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(), "COMPANION_ROUTE_NOT_FOUND", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(TripTransportRequiredException.class)
    public ResponseEntity<ErrorResponse> handleTripTransportRequired(TripTransportRequiredException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(), "TRIP_TRANSPORT_REQUIRED", resolve(ex),
                Instant.now(), request.getRequestURI(), List.of()));
    }

    @ExceptionHandler(OwnTripRequestException.class)
    public ResponseEntity<ErrorResponse> handleOwnTripRequest(OwnTripRequestException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "COMPANION_OWN_TRIP_REQUEST",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(DuplicateJoinRequestException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateJoinRequest(DuplicateJoinRequestException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "COMPANION_DUPLICATE_REQUEST",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    @ExceptionHandler(NotificationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotificationNotFound(NotificationNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NOTIFICATION_NOT_FOUND",
                resolve(ex),
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }

    // --- fallback, самый последний ---

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        return ResponseEntity.internalServerError().body(new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_ERROR",
                "Internal server error",
                Instant.now(),
                request.getRequestURI(),
                List.of()
        ));
    }
}