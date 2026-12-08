package org.kata.store.domain;

import java.math.BigDecimal;

/*
 * TODO: Pedido de la tienda.
 *
 * Datos: id de pedido, id de usuario, estado (OrderStatus) y precio.
 *
 * Requisitos (escribe primero el test de cada uno):
 *   - Un pedido nuevo empieza en estado DRAFT.
 *   - El precio tiene que ser mayor que 0.
 *   - Cambia de estado siguiendo el flujo descrito en OrderStatus.
 *
 * Pista: para el precio, piensa en los casos límite (0, negativo, decimales).
 * Un @ParameterizedTest te ahorra repetir tests casi iguales.
 */
public class Order {

    private final long id;
    private final long userId;
    private final BigDecimal price;

    public Order(long id, long userId, BigDecimal price) {
        this.id = id;
        this.userId = userId;
        this.price = price;
    }

    public long id() {
        return id;
    }

    public long userId() {
        return userId;
    }

    public BigDecimal price() {
        return price;
    }

    public OrderStatus status() {
        return null;
    }
}
