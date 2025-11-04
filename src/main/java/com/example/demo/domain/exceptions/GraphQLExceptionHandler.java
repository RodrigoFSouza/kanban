package com.example.demo.domain.exceptions;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex,DataFetchingEnvironment env) {
        if (ex instanceof InvalidStatusTransitionException) {
            return GraphqlErrorBuilder.newError(env)
                    .message(ex.getMessage())
                    .errorType(graphql.ErrorType.ValidationError)
                    .build();
        }
        
        return GraphqlErrorBuilder.newError(env)
                .message("Erro interno do servidor")
                .errorType(graphql.ErrorType.DataFetchingException)
                .build();
    }
}
