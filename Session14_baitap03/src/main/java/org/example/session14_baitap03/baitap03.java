package org.example.session14_baitap03;

public class baitap03 {
    public void purchase(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            // lock cứng dòng product
            Product product = session.get(
                    Product.class,
                    productId,
                    LockMode.PESSIMISTIC_WRITE
            );
            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại");
            }
            // check tồn kho
            if (product.getStock() < quantity) {
                throw new RuntimeException("Hết hàng");
            }
            // trừ kho
            product.setStock(product.getStock() - quantity);
            session.update(product);
            // tạo đơn hàng
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("SUCCESS");
            session.save(order);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            // xử lý message thân thiện
            System.out.println("Hệ thống đang bận, vui lòng thử lại sau");
        } finally {
            session.close();
        }
    }
}
