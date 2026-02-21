import { useState, useEffect } from 'react';
import type { CreateProduct, Product } from '../../types/type';
import { useProducts } from '../../hooks/useProducts';
import * as productApi from '../../api/productApi';
import {
  FaSearch, FaFilter, FaEdit, FaTrash, FaArrowLeft, FaArrowRight,
  FaSpinner, FaTimes, FaStar, FaBox, FaPlus
} from "react-icons/fa";

// Admin Products Component
const AdminProducts = () => {
  const [product, setProduct] = useState<CreateProduct>({ title: '', description: '', price: 0, category: '', imageUrl: '', rating: 0, quantity: 0 });
  const [editingProductId, setEditingProductId] = useState<string | null>(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [category, setCategory] = useState('All');
  const [loading, setLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);

  const { data, page, setPage, loadProducts, deleteProduct } = useProducts(searchTerm, category);
  const { content, last }: { content: Product[]; last: boolean } = data || { content: [], last: true };

  // Show add product form
  const addProductForm = () => {
    setShowForm(true);
    setEditingProductId(null);
    setProduct({
      title: '',
      description: '',
      price: 0,
      category: '',
      imageUrl: '',
      rating: 0,
      quantity: 0
    });
  };

  // Add new product
  const addProduct = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      await productApi.createProduct(product);
      setProduct({ title: '', description: '', price: 0, category: '', imageUrl: '', rating: 0, quantity: 0 });
      setShowForm(false);
      loadProducts();
      alert('Product added successfully!');
    } catch (err: any) {
      alert('Add product failed: ' + (err?.response.data.message || ''));
    } finally {
      setLoading(false);
    }
  };

  // Start editing a product
  const startEdit = (p: Product) => {
    setEditingProductId(p.productId);
    setProduct({
      title: p.title || '',
      description: p.description || '',
      price: p.price || 0,
      category: p.category || '',
      imageUrl: p.imageUrl || '',
      rating: p.rating || 0,
      quantity: p.quantity || 0,
    });
    setShowForm(true);
  };

  // Update existing product
  const updateProduct = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editingProductId) return;
    setLoading(true);
    try {
      await productApi.updateProductById(editingProductId, product);
      await loadProducts();
      alert('Product updated successfully!');
      setShowForm(false);
      setEditingProductId(null);
    } catch (err: any) {
      alert('Update failed: ' + (err?.response.data.message || ''));
    } finally {
      setLoading(false);
    }
  };

  // Delete product from products list
  const deleteProductFromProducts = async (productId: string) => {
    if (!productId) return;
    if (!confirm('Are you sure you want to delete this product?')) return;
    setLoading(true);
    try {
      await deleteProduct(productId);
      loadProducts();
      alert('Product deleted successfully!');
      setEditingProductId(null);
    } catch (err: any) {
      alert('Delete failed: ' + (err?.response.data.message || ''));
    } finally {
      setLoading(false);
    }
  };

  // Load products when search term, category, or page changes
  useEffect(() => { loadProducts(); }, [searchTerm, category, page]);

  return (
    <div className='products-view'>
      <div className='view-header'>
        <h2>Product Management</h2>
        <button className='add-product-btn' onClick={addProductForm}>
          <FaPlus /> Add Product
        </button>
      </div>

      {loading && (
        <div className='loading-overlay'>
          <div className='loading-spinner'>
            <FaSpinner className='spinner-icon' />
            <p>Loading...</p>
          </div>
        </div>
      )}

      {/* Search and Filter */}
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

      {/* Products Grid */}
      <div className='products-grid'>
        {!data ? (
          <div className='loading-state'>
            <FaSpinner className='loading-icon' />
            <p>Loading products...</p>
          </div>
        ) : content.length === 0 ? (
          <div className='empty-state'>
            <FaBox className='empty-icon' />
            <p>No products found</p>
            <button className='add-product-btn' onClick={addProductForm}>
              <FaPlus /> Add First Product
            </button>
          </div>
        ) : (
          content.map((p: Product) => (
            <div key={p.productId} className="product-card">
              <div className="product-image-container">
                <img
                  src={p.imageUrl}
                  alt={p.title}
                  className="product-image"
                />
              </div>
              <div className="product-content">
                <h3 className="admin-product-title">{p.title}</h3>
                <div className="product-meta">
                  <span className="product-price">₹{p.price.toFixed(2)}</span>
                  <div className="product-rating">
                    <FaStar className='star-icon' />
                    <span>{p.rating}</span>
                  </div>
                </div>
                <p className="product-category">{p.category}</p>
              </div>
              <div className='product-actions'>
                <button className='edit-btn' onClick={() => startEdit(p)}>
                  <FaEdit /> Edit
                </button>
                <button className='delete-btn' onClick={() => deleteProductFromProducts(p.productId)}>
                  <FaTrash /> Delete
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {/* Pagination */}
      {content.length > 0 && (
        <div className="pagination-controls">
          <button
            className="pagination-btn"
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
          >
            <FaArrowLeft /> Previous
          </button>
          <span className="page-info">Page {page + 1}</span>
          <button
            className="pagination-btn"
            disabled={last}
            onClick={() => setPage(page + 1)}
          >
            Next <FaArrowRight />
          </button>
        </div>
      )}

      {/* Add/Edit Product Modal */}
      {showForm && (
        <div className='modal-overlay' onClick={() => { setShowForm(false); setEditingProductId(null); }}>
          <div className='modal-content' onClick={e => e.stopPropagation()}>
            <div className='modal-header'>
              <h3>{editingProductId ? 'Edit Product' : 'Add New Product'}</h3>
              <button
                className='close-btn'
                onClick={() => { setShowForm(false); setEditingProductId(null); }}
              >
                <FaTimes />
              </button>
            </div>

            <form onSubmit={editingProductId ? updateProduct : addProduct} className='product-form'>
              <div className='form-group'>
                <label>Product Title</label>
                <input
                  type="text"
                  value={product.title}
                  onChange={e => setProduct({ ...product, title: e.target.value })}
                  placeholder="Enter product title"
                  required
                />
              </div>

              <div className='form-group'>
                <label>Description</label>
                <textarea
                  value={product.description}
                  onChange={e => setProduct({ ...product, description: e.target.value })}
                  placeholder="Enter product description"
                  rows={3}
                />
              </div>

              <div className='form-row'>
                <div className='form-group'>
                  <label>Price (₹)</label>
                  <input
                    type="number"
                    value={product.price}
                    onChange={e => setProduct({ ...product, price: Number(e.target.value) })}
                    placeholder="0.00"
                    min="0"
                    step="0.01"
                    required
                  />
                </div>

                <div className='form-group'>
                  <label>Rating</label>
                  <input
                    type="number"
                    value={product.rating}
                    onChange={e => setProduct({ ...product, rating: Number(e.target.value) })}
                    placeholder="0.0"
                    min="0"
                    max="5"
                    step="0.1"
                  />
                </div>
              </div>

              <div className='form-row'>
                <div className='form-group'>
                  <label>Category</label>
                  <select
                    value={product.category}
                    onChange={e => setProduct({ ...product, category: e.target.value })}
                  >
                    <option value="">Select Category</option>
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

                <div className='form-group'>
                  <label>Quantity</label>
                  <input
                    type="number"
                    value={product.quantity}
                    onChange={e => setProduct({ ...product, quantity: Number(e.target.value) })}
                    placeholder="0"
                    min="0"
                  />
                </div>
              </div>

              <div className='form-group'>
                <label>Image URL</label>
                <input
                  type="url"
                  value={product.imageUrl}
                  onChange={e => setProduct({ ...product, imageUrl: e.target.value })}
                  placeholder="https://example.com/image.jpg"
                />
              </div>

              <div className='form-actions'>
                <button
                  type="button"
                  className='cancel-btn'
                  onClick={() => { setShowForm(false); setEditingProductId(null); }}
                >
                  Cancel
                </button>
                <button type="submit" className='submit-btn' disabled={loading}>
                  {loading ? <FaSpinner className='spinner-icon' /> : null}
                  {editingProductId ? 'Update Product' : 'Add Product'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminProducts;
