import { BookDto } from "../types/BookDto";

// Define the props the component will receive
interface DeleteBookProps {
  book: BookDto;
  isOpen: boolean;
  onClose: () => void;
  onConfirm: () => void;
}

// Destructure the props from the function arguments
function DeleteBook({ book, isOpen, onClose, onConfirm }: DeleteBookProps) {
  // If the dialog is not supposed to be open, render nothing.
  if (!isOpen) {
    return null;
  }

  return (
    // Modal Overlay
    <div className="fixed inset-0 bg-black bg-opacity-50 z-50 flex justify-center items-center">
      {/* Modal Content */}
      <div className="bg-white p-6 rounded-md shadow-lg w-full max-w-md">
        <h2 className="text-xl font-bold mb-4">Confirm Deletion</h2>
        <p>
          Are you sure you want to permanently delete the book "
          <strong>{book.title}</strong>"? This action cannot be undone.
        </p>
        <div className="mt-6 flex justify-end space-x-4">
          <button
            onClick={onClose}
            className="bg-gray-300 hover:bg-gray-400 text-black py-2 px-4 rounded-md transition-colors"
          >
            Cancel
          </button>
          <button
            onClick={onConfirm}
            className="bg-red-600 hover:bg-red-700 text-white py-2 px-4 rounded-md transition-colors"
          >
            Delete
          </button>
        </div>
      </div>
    </div>
  );
}

export default DeleteBook;
