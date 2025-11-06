package com.example.demo.domain.exceptions;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

import java.util.HashMap;
import java.util.Map;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {
    private static final String STATUS = "status";
    private static final String MESSAGE = "message";

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof InvalidStatusTransitionException) {
            Map<String, Object> extensions = new HashMap<>();
            extensions.put(STATUS, 400);
            extensions.put(MESSAGE, ex.getMessage());

            return GraphqlErrorBuilder.newError(env)
                    .message(ex.getMessage())
                    .errorType(graphql.ErrorType.ValidationError)
                    .extensions(extensions)
                    .build();
        }

        if (ex instanceof EntityNotFoundException) {
            Map<String, Object> extensions = new HashMap<>();
            extensions.put(STATUS, 404);
            extensions.put(MESSAGE, ex.getMessage());

            return GraphqlErrorBuilder.newError(env)
                    .message(ex.getMessage())
                    .errorType(graphql.ErrorType.DataFetchingException)
                    .extensions(extensions)
                    .build();
        }

        Map<String, Object> extensions = new HashMap<>();
        extensions.put(STATUS, 500);
        extensions.put(MESSAGE, "Erro interno do servidor");

        return GraphqlErrorBuilder.newError(env)
                .message("Erro interno do servidor")
                .errorType(graphql.ErrorType.DataFetchingException)
                .extensions(extensions)
                .build();
    }
}
