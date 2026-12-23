package br.com.foodsystem.shared;

import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;
import graphql.GraphQLError;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@ControllerAdvice
public class GraphqlErrors {
    @GraphQlExceptionHandler
    public GraphQLError validation(IllegalArgumentException ex) {
        return GraphQLError.newError().errorType(ErrorType.BAD_REQUEST).message(ex instanceof NumberFormatException ? "Valor numérico inválido." : ex.getMessage()).build();
    }
    @GraphQlExceptionHandler
    public GraphQLError conflict(ObjectOptimisticLockingFailureException ex) {
        return GraphQLError.newError().errorType(ErrorType.BAD_REQUEST).message("Registro alterado. Atualize a tela.").build();
    }
    @GraphQlExceptionHandler
    public GraphQLError integrity(DataIntegrityViolationException ex) {
        return GraphQLError.newError().errorType(ErrorType.BAD_REQUEST).message("Operação duplicada ou vínculo inválido.").build();
    }
}
