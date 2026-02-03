package com.bomin.todo.exhibition.model;

import java.util.List;

public record ExhibitionCharacter(
        String id,
        String name,
        String alias,
        String era,
        String summary,
        String detail,
        List<String> highlightPoints,
        List<String> kidPoints,
        List<String> tags,
        String accent,
        String imageHint
) {}
