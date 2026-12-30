package com.bookstore.repository;
import com.bookstore.model.Order;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.bookstore.model.OrderItem;

@ApplicationScoped
public class OrderRepositoryImpl implements OrderRepository {

    @Inject
    DataSource dataSource;

    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();

        String sql = """
                SELECT order_id, user_id, customer_name, customer_email,
                       customer_phone, shipping_address, total_amount,
                       payment_method, order_status, created_at, updated_at
                FROM orders
                ORDER BY order_id DESC
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Order order = new Order();

                order.orderId = resultSet.getInt("order_id");
                order.userId = resultSet.getObject("user_id", Integer.class);
                order.customerName = resultSet.getString("customer_name");
                order.customerEmail = resultSet.getString("customer_email");
                order.customerPhone = resultSet.getString("customer_phone");
                order.shippingAddress = resultSet.getString("shipping_address");
                order.totalAmount = resultSet.getBigDecimal("total_amount");
                order.paymentMethod = resultSet.getString("payment_method");
                order.orderStatus = resultSet.getString("order_status");

                order.createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                if (resultSet.getTimestamp("updated_at") != null) {
                    order.updatedAt = resultSet.getTimestamp("updated_at").toLocalDateTime();
                }

                orders.add(order);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data pesanan", e);
        }

        return orders;
    }
    @Override
    public Order getOrderById(Integer orderId) {
        String sql = """
            SELECT order_id, user_id, customer_name, customer_email,
                   customer_phone, shipping_address, total_amount,
                   payment_method, order_status, created_at, updated_at
            FROM orders
            WHERE order_id = ?
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Order order = new Order();

                    order.orderId = resultSet.getInt("order_id");
                    order.userId = resultSet.getObject("user_id", Integer.class);
                    order.customerName = resultSet.getString("customer_name");
                    order.customerEmail = resultSet.getString("customer_email");
                    order.customerPhone = resultSet.getString("customer_phone");
                    order.shippingAddress = resultSet.getString("shipping_address");
                    order.totalAmount = resultSet.getBigDecimal("total_amount");
                    order.paymentMethod = resultSet.getString("payment_method");
                    order.orderStatus = resultSet.getString("order_status");
                    order.createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                    if (resultSet.getTimestamp("updated_at") != null) {
                        order.updatedAt = resultSet.getTimestamp("updated_at").toLocalDateTime();
                    }

                    return order;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil detail pesanan", e);
        }

        return null;
    }
    @Override
    public List<OrderItem> getOrderItems(Integer orderId) {
        List<OrderItem> items = new ArrayList<>();

        String sql = """
            SELECT oi.order_item_id, oi.order_id, oi.book_id,
                   b.title, oi.quantity, oi.unit_price, oi.subtotal
            FROM order_items oi
            INNER JOIN books b ON oi.book_id = b.book_id
            WHERE oi.order_id = ?
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    OrderItem item = new OrderItem();

                    item.orderItemId = resultSet.getInt("order_item_id");
                    item.orderId = resultSet.getInt("order_id");
                    item.bookId = resultSet.getInt("book_id");
                    item.title = resultSet.getString("title");
                    item.quantity = resultSet.getInt("quantity");
                    item.unitPrice = resultSet.getBigDecimal("unit_price");
                    item.subtotal = resultSet.getBigDecimal("subtotal");

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil item pesanan", e);
        }

        return items;
    }

    @Override
    public boolean updateOrderStatus(Integer orderId, String status) {

        String sql = """
            UPDATE orders
            SET order_status = ?,
                updated_at = SYSDATETIME()
            WHERE order_id = ?
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, orderId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status pesanan", e);
        }
    }
}