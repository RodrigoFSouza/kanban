package com.example.demo.domain.mappers;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.example.demo.domain.graphql.outputs.Paginacao;

@Component
public class PageMapper {

    public <T> Paginacao<T> toPaginacao(Page<T> page) {
        return new Paginacao<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
