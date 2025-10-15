import axios from "axios";

const BASE_URL = import.meta.env.VITE_BACKEND_URL;

export const getAllBooks = async () => {
  return await axios.get(`${BASE_URL}/api/v1/books/all-books`);
};

export const addBook = async (formData: FormData) => {
  return await axios.post(`${BASE_URL}/api/v1/books/add-book`, formData);
};

export const updateBook = async (formData: FormData, isbn: number) => {
  return await axios.put(
    `${BASE_URL}/api/v1/books/update-book/${isbn}`,
    formData
  );
};

// This is the newly added function for deleting a book
export const deleteBook = async (isbn: number) => {
  return await axios.delete(`${BASE_URL}/api/v1/books/delete-book/${isbn}`);
};

