package com.company.assetfixed.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getAllErrors().stream()
      .findFirst()
      .map(error -> error.getDefaultMessage())
      .orElse("参数校验失败");
    return ApiResponse.error("VALIDATION_ERROR", message);
  }

  @ExceptionHandler(UnsupportedOperationException.class)
  @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
  public ApiResponse<Void> handleNotImplemented(UnsupportedOperationException ex) {
    String message = ex.getMessage() == null || ex.getMessage().isBlank() ? "功能尚未实现" : ex.getMessage();
    return ApiResponse.error("NOT_IMPLEMENTED", message);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException ex) {
    return ApiResponse.error("BAD_REQUEST", ex.getMessage());
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ApiResponse<Void> handleGeneric(Exception ex) {
    String message = ex.getMessage() == null || ex.getMessage().isBlank() ? "系统内部错误" : ex.getMessage();
    return ApiResponse.error("SERVER_ERROR", message);
  }

  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public ApiResponse<Void> handleAccessDenied(AccessDeniedException ex) {
    return ApiResponse.error("FORBIDDEN", "没有访问权限");
  }

  @ExceptionHandler(AuthenticationException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public ApiResponse<Void> handleAuth(AuthenticationException ex) {
    return ApiResponse.error("UNAUTHORIZED", "身份验证失败");
  }
}
