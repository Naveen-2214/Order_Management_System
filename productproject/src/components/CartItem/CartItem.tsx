import './CartItem.css'
import type { PaymentType } from '../../types/type';

// Define the props for the CartItem component
interface Props {
    cartItem: any
    onBuyProduct: (paymentType: PaymentType) => void
    onRemoveItem: () => void
    onDecreaseQuantity: () => void
    onIncreaseQuantity: () => void
}

// CartItem component to display individual cart items
export const CartItem = ({ cartItem, onRemoveItem, onIncreaseQuantity, onDecreaseQuantity }: Props) => {

    // Handle decrease quantity with removal if quantity is 1
    const onDecrease = () => {
        if (cartItem.quantity > 1) {
            onDecreaseQuantity();
        } else {
            onRemoveItem();
        }
    }
    return (
        <div key={cartItem.productId} className="cart-item">
            <img
                src={cartItem.imageUrl}
                alt={cartItem.title}
                className="cart-item-image"
            />
            <div className="cart-item-details">
                <h3 className="cart-item-name">{cartItem.title}</h3>
                <p className="cart-item-price">${cartItem.price.toFixed(2)}</p>
            </div>
            <div className="cart-item-quantity">
                <button className="quantity-btn" onClick={onDecrease}>-</button>
                <span className="quantity-display">{cartItem.quantity}</span>
                <button className="quantity-btn" onClick={onIncreaseQuantity}>+</button>
            </div>
            <div className="cart-item-total">
                <p>₹{(cartItem.price * cartItem.quantity).toFixed(2)}</p>
            </div>
            <button className="remove-btn" onClick={onRemoveItem}>
                <svg
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                    xmlns="http://www.w3.org/2000/svg"
                >
                    <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                    />
                </svg>
            </button>
        </div>
    )
}

