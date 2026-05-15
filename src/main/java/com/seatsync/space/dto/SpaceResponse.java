package com.seatsync.space.dto;

import com.seatsync.space.domain.Space;
import io.swagger.v3.oas.annotations.media.Schema;

public record SpaceResponse(
        @Schema(description = "공간 ID", example = "1")
        Long id,
        @Schema(description = "공간 이름", example = "회의실 A")
        String name,
        @Schema(description = "공간 위치", example = "서울시 강남구 3층")
        String location,
        @Schema(description = "수용 가능 인원", example = "8")
        int capacity
) {

    public static SpaceResponse from(Space space) {
        return new SpaceResponse(
                space.getId(),
                space.getName(),
                space.getLocation(),
                space.getCapacity()
        );
    }
}
