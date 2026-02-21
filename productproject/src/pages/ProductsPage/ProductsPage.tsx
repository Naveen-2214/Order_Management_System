import ProductCard from "../../components/ProductCard/ProductCard";
import { useProducts } from "../../hooks/useProducts";
import { useCart } from "../../hooks/useCart";
import type { Product } from "../../types/type";
import './ProductsPage.css'
import { useState } from "react";
import { FaFilter, FaSearch } from "react-icons/fa";

// Function to get user ID from local storage
const getUserId = () => {
  const user = localStorage.getItem("user");
  if (user) {
    const userObj = JSON.parse(user);
    return userObj.customerId;
  }
}

// Products Page Component
const ProductsPage = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [category, setCategory] = useState('All');

  const { data, page, setPage } = useProducts(searchTerm, category);
  const { addItem, loadCart } = useCart(getUserId());

  if (!data) return <p>Loading...</p>;

  const { content, last }: { content: Product[]; last: boolean } = data;


  return (
    <div className="container">
      <div className='search-filter-section'>
        <div className='search-container'>
          <FaSearch className='search-icon' />
          <input
            type="search"
            placeholder="Search products..."
            className="search-input"
            value={searchTerm}
            onChange={(e) => { setSearchTerm(e.target.value); setPage(0); }}
          />
        </div>
        <div className='filter-container'>
          <FaFilter className='filter-icon' />
          <select
            className="category-select"
            value={category}
            onChange={(e) => { setCategory(e.target.value); setPage(0); }}
          >
            <option value="All">All Categories</option>
            <option value="electronics">Electronics</option>
            <option value="men's clothing">Men's Clothing</option>
            <option value="women's clothing">Women's Clothing</option>
            <option value="jewelery">Jewelery</option>
            <option value="toys">Toys</option>
            <option value="sports">Sports</option>
            <option value="books">Books</option>
            <option value="home & kitchen">Home & Kitchen</option>
            <option value="beauty & personal care">Beauty & Personal Care</option>
          </select>
        </div>
      </div>
      <ul className="products-grid">
        {content.map((p: Product) => (
          <ProductCard
            key={p.productId}
            product={p}
            onAdd={async () => { await addItem(p.productId); loadCart(); }}
          />
        ))}
      </ul>
      <div className="pagination-controls">
        <button className="control-button" disabled={page === 0} onClick={() => setPage(page - 1)}>Prev</button>
        <p>{page + 1}</p>
        <button className="control-button" disabled={last} onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </div>
  );
};

export default ProductsPage;
