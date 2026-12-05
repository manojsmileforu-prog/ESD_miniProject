package com.esd.placement.web;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
@RestControllerAdvice
public class ErrorHandler {
  static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);
  private ResponseEntity<Map<String,String>> r(HttpStatus s,String m){ return ResponseEntity.status(s).body(Map.of("error",m)); }
  @ExceptionHandler(ApiException.class) ResponseEntity<?> api(ApiException e){ return r(e.status,e.getMessage()); }
  @ExceptionHandler(MaxUploadSizeExceededException.class) ResponseEntity<?> big(Exception e){ return r(HttpStatus.PAYLOAD_TOO_LARGE,"CV must be 2MB or smaller"); }
  @ExceptionHandler({MissingServletRequestParameterException.class,MissingServletRequestPartException.class}) ResponseEntity<?> miss(Exception e){ return r(HttpStatus.BAD_REQUEST,"Missing required field/file"); }
  @ExceptionHandler({MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class,MethodArgumentNotValidException.class,ConstraintViolationException.class}) ResponseEntity<?> bad(Exception e){ return r(HttpStatus.BAD_REQUEST,"Invalid request data: check required fields and limits"); }
  @ExceptionHandler(AccessDeniedException.class) ResponseEntity<?> denied(AccessDeniedException e){ return r(HttpStatus.FORBIDDEN,"Access denied"); }
  @ExceptionHandler(Exception.class) ResponseEntity<?> other(Exception e){ log.error("Unexpected",e); return r(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong"); }
}
