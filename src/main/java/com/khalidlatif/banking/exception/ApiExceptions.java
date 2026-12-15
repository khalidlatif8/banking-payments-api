package com.khalidlatif.banking.exception;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
public final class ApiExceptions{private ApiExceptions(){}
 public static class NotFound extends RuntimeException{public NotFound(String m){super(m);}}
 public static class Conflict extends RuntimeException{public Conflict(String m){super(m);}}
 public static class Unprocessable extends RuntimeException{public Unprocessable(String m){super(m);}}
 @RestControllerAdvice static class Handler extends ResponseEntityExceptionHandler{
  @ExceptionHandler(NotFound.class) ResponseEntity<ProblemDetail> nf(NotFound e){return problem(HttpStatus.NOT_FOUND,e);}
  @ExceptionHandler({Conflict.class,ObjectOptimisticLockingFailureException.class}) ResponseEntity<ProblemDetail> cf(RuntimeException e){
   return problem(HttpStatus.CONFLICT,e instanceof Conflict?e:new Conflict("Concurrent update — reload the account and retry"));}
  @ExceptionHandler(Unprocessable.class) ResponseEntity<ProblemDetail> un(Unprocessable e){return problem(HttpStatus.UNPROCESSABLE_ENTITY,e);}
  ResponseEntity<ProblemDetail> problem(HttpStatus s,RuntimeException e){
   ProblemDetail p=ProblemDetail.forStatusAndDetail(s,e.getMessage());p.setTitle(s.getReasonPhrase());return ResponseEntity.status(s).body(p);}
 }
}
