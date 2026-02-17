package com.example.andrei.gushchin.model;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class User {
    private UUID id;
    private String name;
    private Integer age;
}
