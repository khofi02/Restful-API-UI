package com.bookstore.resource;

import com.bookstore.dto.OrderResponseDTO;
import com.bookstore.dto.OrderDetailResponseDTO;
import com.bookstore.dto.UpdateOrderStatusRequestDTO;
import com.bookstore.service.OrderService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    OrderService orderService;

    @GET
    public Response getAllOrders() {
        List<OrderResponseDTO> orders =
                orderService.getAllOrders();

        return Response.ok(orders).build();
    }

    @GET
    @Path("/{id}")
    public Response getOrderDetail(
            @PathParam("id") Integer orderId
    ) {
        OrderDetailResponseDTO order =
                orderService.getOrderDetail(orderId);

        if (order == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Pesanan tidak ditemukan")
                    .build();
        }

        return Response.ok(order).build();
    }

    @PUT
    @Path("/{id}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateOrderStatus(
            @PathParam("id") Integer orderId,
            UpdateOrderStatusRequestDTO request
    ) {
        try {
            boolean updated =
                    orderService.updateOrderStatus(orderId, request);

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Pesanan tidak ditemukan")
                        .build();
            }

            return Response.ok("Status pesanan berhasil diperbarui")
                    .build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }
}
