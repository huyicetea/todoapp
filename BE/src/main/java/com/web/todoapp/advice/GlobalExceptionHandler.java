//package com.web.todoapp.advice;
//
//import com.web.todoapp.dto.response.ErrorRes;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//    //403 Forbidden - phân quyền: token đúng nhưng role ko đủ quyền dùng api
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<ErrorRes> handleAccessDeniedException(AccessDeniedException ex) {
//        ErrorRes response = new ErrorRes(
//                HttpStatus.FORBIDDEN.value(),
//                "You are not authorized to access this resource!",
//                System.currentTimeMillis()
//        );
//        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
//    }
//
//    //500 Internal Server Error - tránh lòi code java ra ngoài màn hình user
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorRes> handleGlobalException(Exception ex) {
//        ErrorRes response = new ErrorRes(
//                HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                "System is busy: " + ex.getMessage(),
//                System.currentTimeMillis()
//        );
//        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//}
