package com.backmarket.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ApiResponseDto<T> {

    private boolean error;
    private String message;
    private T data;

    /** Total records matching the filters (ignoring limit/page). Only present in list responses. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long total;

    public ApiResponseDto() {}

    public ApiResponseDto(boolean error, String message, T data) {
        this.error = error;
        this.message = message;
        this.data = data;
    }

    public ApiResponseDto(boolean error, String message, T data, Long total) {
        this(error, message, data);
        this.total = total;
    }

    /** Successful list response: data = the page items, total = all matching records. */
    public static <E> ApiResponseDto<List<E>> ok(PagedResult<E> result) {
        return new ApiResponseDto<>(false, "OK", result.items(), result.total());
    }

}
