import api from './api';

export const getBooks = (params) => api.get('/books', { params });
export const getBookById = (id) => api.get(`/books/${id}`);
export const addToCart = (bookData) => api.post('/cart', bookData);