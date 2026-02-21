import { useEffect, useState } from "react";
import { fetchProducts, deleteProductById } from "../api/productApi";
import { useDebounce } from "./useDebounce";

// Custom hook to manage products with search and category filtering
export const useProducts = (searchTerm: string, category: string) => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState();

  // Debounce the search term to optimize API calls
  const debouncedSearch = useDebounce(searchTerm, 500);

  // Function to load products from API
  const loadProducts = async () => {
    try {
      const res = await fetchProducts(page, debouncedSearch, category);
      setData(res);
    } catch (error) {
      console.error("Error loading products:", error);
    }
  }

  // Reload products when page, debounced search term, or category changes
  useEffect(() => {
    loadProducts();
  }, [page, debouncedSearch, category]);

  return { data, page, setPage, loadProducts, deleteProduct: deleteProductById };
};
