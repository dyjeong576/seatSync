package com.seatsync.space.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SpaceCreateRequest(
        @Schema(description = "공간 이름", example = "회의실 A")
        @NotBlank String name,
        @Schema(description = "공간 위치", example = "서울시 강남구 3층")
        @NotBlank String location,
        @Schema(description = "수용 가능 인원", example = "8")
        @NotNull @Min(1) Integer capacity
) {
}
