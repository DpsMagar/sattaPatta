package com.sattaPatta.Helper;

import com.sattaPatta.DTO.ResponseDto;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class ResponseHelper {
    public static ResponseEntity<ResponseDto> getResponse(Integer statusCode, String message, Object data){
        ResponseDto responseDto=ResponseDto.builder()
                .status(statusCode)
                .message(message)
                .data(data)
                .build();
        return  ResponseEntity.ok(responseDto);
    }

    public static ResponseEntity<ResponseDto> getResponseError(Integer statusCode, String message, Object data){
        ResponseDto responseDto=ResponseDto.builder()
                .status(statusCode)
                .message(message)
                .data(data)
                .build();
        return  ResponseEntity.badRequest().body(responseDto);
    }

    public static ResponseEntity<ResponseDto>getResponse(Integer statusCode,String message){
        ResponseDto responseDto=ResponseDto.builder()
                .status(statusCode)
                .message(message)
                .data(null)
                .build();
        return  ResponseEntity.ok(responseDto);
    }
    public static ResponseEntity<ResponseDto> getResponseWithError(Exception e) {

        String message;

        if (e instanceof IllegalArgumentException) {
            message = "Bad input: " + e.getMessage();
        }
        else if (e instanceof NullPointerException) {
            message = "Required value is missing!";
        }
        else if (e instanceof IllegalStateException) {
            message = "Application is in an invalid state!";
        }
        else if (e instanceof IOException) {
            message = "I/O failure occurred!";
        }
        else if (e instanceof SQLException) {
            message = "Database operation failed!";
        }
        else if (e instanceof RuntimeException) {
            message =  e.getMessage();
        }
        else {
            message = e.getMessage();
        }

        ResponseDto responseDto = ResponseDto.builder()
                .status(400)
                .message(message)
                .errors(Map.of("error", message))
                .build();

        return ResponseEntity.badRequest().body(responseDto);
    }

    public static ResponseEntity<ResponseDto>getResponse(Object data){
        ResponseDto responseDto=ResponseDto.builder()
                .status(200)
                .message("Success")
                .data(data)
                .build();
        return  ResponseEntity.ok(responseDto);
    }
}
