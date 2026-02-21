import type { Product } from '../../types/type';
import { RiStarSFill } from "react-icons/ri";
import { NavLink } from 'react-router';
import './ProductCard.css'

// Define the props for the ProductCard component
interface Props {
    product: Product
    onAdd: () => void
}

// ProductCard component to display individual product details
const ProductCard = ({ product, onAdd }: Props) => (
    <li className="user-product-card">
        <NavLink to={`/product/${product.productId}`} className="product-card-link">
            <div>
                <img
                    src={product.imageUrl}
                    alt={product.title}
                    className="user-product-image"
                />
                <div className="product-info">
                    <h3 className="product-name">{product.title}</h3>

                    <p className='product-price'>₹{product.price.toFixed(2)}</p>
                    <div className="product-rating">{product.rating}<RiStarSFill /></div>
                </div>
            </div>
        </NavLink>
        <div className='button-container'>
            {product.quantity === 0 ? (
                <button type="button" className='out-of-stock-button'>
                    Out of Stock
                </button>
            ) : (
                <button type="button" className='add-to-cart-btn' onClick={() => onAdd()}>
                    Add to Cart
                </button>
            )}
        </div>
    </li>
);

export default ProductCard;
