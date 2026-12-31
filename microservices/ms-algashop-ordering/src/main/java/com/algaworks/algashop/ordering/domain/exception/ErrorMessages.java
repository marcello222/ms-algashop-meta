package com.algaworks.algashop.ordering.domain.exception;

public class ErrorMessages {
    public static final String VALIDATION_ERROR_EMAIL_IS_INVALID = "E-mail inválido";
    public static final String VALIDATION_ERROR_BIRTHDATE_MUST_IN_PAST = "A data de nascimento deve estar no passado";
    public static final String VALIDATION_ERROR_FULLNAME_IS_NULL = "O nome completo não pode ser nulo";
    public static final String VALIDATION_ERROR_FULLNAME_IS_BLANK = "O nome completo não pode ficar em branco";

    public static final String ERROR_CUSTOMER_ARCHIVED = "O cliente está arquivado e não pode ser alterado";

    public static final String ERROR_ORDER_STATUS_CANNOT_BE_CHANGED = "Não é possível mudar o status do pedido %s de %s para %s";

    public static final String ERROR_ORDER_DELIVERY_DATE_CANNOT_BE_IN_THE_PAST
            = "A data prevista de entrega do pedido %s não pode estar no passado";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_HAS_NOT_ITEMS
            = "O pedido %s não pode ser fechado porque não tem itens";
}