package online_shop.Entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "CART_ITEMS",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UQ_CART_PRODUCT",
                        columnNames = {"CART_ID", "PRODUCT_ID"}
                )
        }
)
public class CartItemEntity {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "cart_items_seq_generator"
    )
    @SequenceGenerator(
            name = "cart_items_seq_generator",
            sequenceName = "CART_ITEMS_SEQ",
            allocationSize = 1
    )
    @Column(name = "CART_ITEM_ID")
    private Long cartItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CART_ID", nullable = false)
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    private ProductEntity product;

    @Column(name = "QUANTITY", nullable = false)
    private Integer quantity;

    public CartItemEntity() {
    }

    public Long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public CartEntity getCart() {
        return cart;
    }

    public void setCart(CartEntity cart) {
        this.cart = cart;
    }

    public ProductEntity getProduct() {
        return product;
    }

    public void setProduct(ProductEntity product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
