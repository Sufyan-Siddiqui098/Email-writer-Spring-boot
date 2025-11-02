package com.example.writer;

import lombok.Data;

@Data
public class EmailRequest {
    private String content;
    private String tone;
}
