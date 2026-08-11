package com.cracker.util;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.ARRAY)
public record Vec3i(

    int x,
    int y,
    int z

) {

}