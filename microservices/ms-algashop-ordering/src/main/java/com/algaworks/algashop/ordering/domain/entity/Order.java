package com.algaworks.algashop.ordering.domain.entity;

import com.algaworks.algashop.ordering.domain.exception.OrderCannotBePlacedException;
import com.algaworks.algashop.ordering.domain.exception.OrderInvalidShippingDeliveryDateException;
import com.algaworks.algashop.ordering.domain.exception.OrderStatusCannotBeChangedException;
import com.algaworks.algashop.ordering.domain.valueobject.*;
import com.algaworks.algashop.ordering.domain.valueobject.id.CustomerId;
import com.algaworks.algashop.ordering.domain.valueobject.id.OrderId;
import com.algaworks.algashop.ordering.domain.valueobject.id.ProductId;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Order {

    private OrderId id;
    private CustomerId customerId;

    private Money totalAmount;
    private Quantity totalItems;

    private OffsetDateTime placedAt;
    private OffsetDateTime paidAt;
    private OffsetDateTime canceledAt;
    private OffsetDateTime readyAt;

    private BillingInfo billing;
    private ShippingInfo shipping;

    private OrderStatus status;
    private PaymentMethod paymentMethod;

    private Money shippingCost;
    private LocalDate expectedDeliveryDate;

    private Set<OrderItem> items;

    // Reconstrói um pedido que já existe, com todos os dados informados
    @Builder(builderClassName = "ExistingOrderBuilder", builderMethodName = "existing")
    public Order(OrderId id, CustomerId customerId,
                 Money totalAmount, Quantity totalItems,
                 OffsetDateTime placedAt, OffsetDateTime paidAt,
                 OffsetDateTime canceledAt, OffsetDateTime readyAt,
                 BillingInfo billing, ShippingInfo shipping,
                 OrderStatus status, PaymentMethod paymentMethod,
                 Money shippingCost, LocalDate expectedDeliveryDate,
                 Set<OrderItem> items) {
        this.setId(id);
        this.setCustomerId(customerId);
        this.setTotalAmount(totalAmount);
        this.setTotalItems(totalItems);
        this.setPlacedAt(placedAt);
        this.setPaidAt(paidAt);
        this.setCanceledAt(canceledAt);
        this.setReadyAt(readyAt);
        this.setBilling(billing);
        this.setShipping(shipping);
        this.setStatus(status);
        this.setPaymentMethod(paymentMethod);
        this.setShippingCost(shippingCost);
        this.setExpectedDeliveryDate(expectedDeliveryDate);
        this.setItems(items);
    }

    // Cria um pedido novo, em rascunho, vazio e com os totais zerados
    public static Order draft(CustomerId customerId) {
        return new Order(
                new OrderId(),
                customerId,
                Money.ZERO,
                Quantity.ZERO,
                null,
                null,
                null,
                null,
                null,
                null,
                OrderStatus.DRAFT,
                null,
                null,
                null,
                new HashSet<>()
        );
    }

    // Adiciona um item ao pedido e recalcula o valor total e a quantidade
    public void addItem(ProductId productId, ProductName productName,
                        Money price, Quantity quantity) {

        OrderItem orderItem = OrderItem.brandNew()
                .orderId(this.id())
                .price(price)
                .quantity(quantity)
                .productName(productName)
                .productId(productId)
                .build();

        if (this.items == null) {
            this.items = new HashSet<>();
        }

        this.items.add(orderItem);

        this.recalculateTotals();
    }

    public void place() {
        this.verifyIfCanChangeToPlaced();
        this.setPlacedAt(OffsetDateTime.now());
        this.changeStatus(OrderStatus.PLACED);
    }

    // Marca o pedido como pago (só é permitido se ele já foi fechado)
    public void markAsPaid() {
        this.setPaidAt(OffsetDateTime.now());
        this.changeStatus(OrderStatus.PAID);
    }

    // Troca a forma de pagamento
    public void changePaymentMethod(PaymentMethod paymentMethod) {
        Objects.requireNonNull(paymentMethod);
        this.setPaymentMethod(paymentMethod);
    }

    // Troca os dados de cobrança
    public void changeBilling(BillingInfo billing) {
        Objects.requireNonNull(billing);
        this.setBilling(billing);
    }

    // Troca a entrega, o frete e a data prevista; recusa data no passado (não recalcula o total)
    public void changeShipping(ShippingInfo shipping, Money shippingCost, LocalDate expectedDeliveryDate) {
        Objects.requireNonNull(shipping);
        Objects.requireNonNull(shippingCost);
        Objects.requireNonNull(expectedDeliveryDate);

        if (expectedDeliveryDate.isBefore(LocalDate.now())) {
            throw new OrderInvalidShippingDeliveryDateException(this.id());
        }

        this.setShipping(shipping);
        this.setShippingCost(shippingCost);
        this.setExpectedDeliveryDate(expectedDeliveryDate);
    }

    // Informa se o pedido está em rascunho
    public boolean isDraft() {
        return OrderStatus.DRAFT.equals(this.status());
    }

    // Informa se o pedido está fechado, aguardando pagamento
    public boolean isPlaced() {
        return OrderStatus.PLACED.equals(this.status());
    }

    // Informa se o pedido está pago
    public boolean isPaid() {
        return OrderStatus.PAID.equals(this.status());
    }

    // Retorna o identificador do pedido
    public OrderId id() {
        return id;
    }

    // Retorna o identificador do cliente
    public CustomerId customerId() {
        return customerId;
    }

    // Retorna o valor total do pedido
    public Money totalAmount() {
        return totalAmount;
    }

    // Retorna a quantidade total de itens
    public Quantity totalItems() {
        return totalItems;
    }

    // Retorna quando o pedido foi fechado
    public OffsetDateTime placedAt() {
        return placedAt;
    }

    // Retorna quando o pedido foi pago
    public OffsetDateTime paidAt() {
        return paidAt;
    }

    // Retorna quando o pedido foi cancelado
    public OffsetDateTime canceledAt() {
        return canceledAt;
    }

    // Retorna quando o pedido ficou pronto
    public OffsetDateTime readyAt() {
        return readyAt;
    }

    // Retorna os dados de cobrança
    public BillingInfo billing() {
        return billing;
    }

    // Retorna os dados de entrega
    public ShippingInfo shipping() {
        return shipping;
    }

    // Retorna o status atual do pedido
    public OrderStatus status() {
        return status;
    }

    // Retorna a forma de pagamento
    public PaymentMethod paymentMethod() {
        return paymentMethod;
    }

    // Retorna o valor do frete
    public Money shippingCost() {
        return shippingCost;
    }

    // Retorna a data prevista de entrega
    public LocalDate expectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    // Retorna os itens em uma coleção que não pode ser alterada por fora
    public Set<OrderItem> items() {
        return Collections.unmodifiableSet(this.items);
    }

    // Soma os itens e o frete para atualizar o valor total e a quantidade
    private void recalculateTotals() {
        BigDecimal totalItemsAmount = this.items().stream().map(i -> i.totalAmount().value())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer totalItemsQuantity = this.items().stream().map(i -> i.quantity().value())
                .reduce(0, Integer::sum);

        BigDecimal shippingCost;
        if(this.shippingCost() == null) {
            shippingCost = BigDecimal.ZERO;
        } else {
            shippingCost = this.shippingCost.value();
        }

        BigDecimal totalAmount = totalItemsAmount.add(shippingCost);

        this.setTotalAmount(new Money(totalAmount));
        this.setTotalItems(new Quantity(totalItemsQuantity));
    }

    // Muda o status, se a transição for permitida
    private void changeStatus(OrderStatus newStatus) {
        Objects.requireNonNull(newStatus);
        if (this.status().canNotChangeTo(newStatus)) {
            throw new OrderStatusCannotBeChangedException(this.id(), this.status(), newStatus);
        }
        this.setStatus(newStatus);
    }

    private void verifyIfCanChangeToPlaced() {
        if (this.shipping() == null) {
            throw OrderCannotBePlacedException.noShippingInfo(this.id());
        }
        if (this.billing() == null) {
            throw OrderCannotBePlacedException.noBillingInfo(this.id());
        }
        if (this.paymentMethod() == null) {
            throw OrderCannotBePlacedException.noPaymentMethod(this.id());
        }
        if (this.shippingCost() == null) {
            throw OrderCannotBePlacedException.invalidShippingCost(this.id());
        }
        if (this.expectedDeliveryDate() == null) {
            throw OrderCannotBePlacedException.invalidExpectedDeliveryDate(this.id());
        }
        if (this.items() == null || this.items().isEmpty()) {
            throw OrderCannotBePlacedException.noItems(this.id());
        }
    }

    private void setId(OrderId id) {
        Objects.requireNonNull(id);
        this.id = id;
    }

    // Define o cliente (uso interno)
    private void setCustomerId(CustomerId customerId) {
        Objects.requireNonNull(customerId);
        this.customerId = customerId;
    }

    // Define o valor total (uso interno)
    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount);
        this.totalAmount = totalAmount;
    }

    // Define a quantidade de itens (uso interno)
    private void setTotalItems(Quantity totalItems) {
        Objects.requireNonNull(totalItems);
        this.totalItems = totalItems;
    }

    // Define a data de fechamento (uso interno)
    private void setPlacedAt(OffsetDateTime placedAt) {
        this.placedAt = placedAt;
    }

    // Define a data de pagamento (uso interno)
    private void setPaidAt(OffsetDateTime paidAt) {
        this.paidAt = paidAt;
    }

    // Define a data de cancelamento (uso interno)
    private void setCanceledAt(OffsetDateTime canceledAt) {
        this.canceledAt = canceledAt;
    }

    // Define a data em que ficou pronto (uso interno)
    private void setReadyAt(OffsetDateTime readyAt) {
        this.readyAt = readyAt;
    }

    // Define a cobrança (uso interno)
    private void setBilling(BillingInfo billing) {
        this.billing = billing;
    }

    // Define a entrega (uso interno)
    private void setShipping(ShippingInfo shipping) {
        this.shipping = shipping;
    }

    // Define o status (uso interno)
    private void setStatus(OrderStatus status) {
        Objects.requireNonNull(status);
        this.status = status;
    }

    // Define a forma de pagamento (uso interno)
    private void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    // Define o frete (uso interno)
    private void setShippingCost(Money shippingCost) {
        this.shippingCost = shippingCost;
    }

    // Define a data prevista de entrega (uso interno)
    private void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    // Define os itens (uso interno)
    private void setItems(Set<OrderItem> items) {
        Objects.requireNonNull(items);
        this.items = items;
    }

    // Dois pedidos são iguais quando têm o mesmo identificador
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    // Gera o código hash a partir do identificador
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}