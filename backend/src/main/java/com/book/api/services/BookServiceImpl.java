package com.book.api.services;

import com.book.api.dtos.BookDto;
import com.book.api.entities.Book;
import com.book.api.repositories.BookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class BookServiceImpl implements BookService {

    @Value("${project.images}")
    private String path;

    @Value("${base.url}")
    private String baseUrl;

    private final BookRepository bookRepository;
    private final FileService fileService;

    public BookServiceImpl(BookRepository bookRepository, FileService fileService) {
        this.bookRepository = bookRepository;
        this.fileService = fileService;
    }

    @Override
    public BookDto addBook(BookDto bookDto, MultipartFile file) throws IOException {
        // 1. Get the original filename from the uploaded file.
        String originalFilename = file.getOriginalFilename();

        // 2. Generate a new, unique filename by adding the current time.
        // This prevents any two files from having the same name.
        String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;

        // 3. Create the full path where the file will be saved.
        Path filePath = Paths.get(path + File.separator + uniqueFilename);

        // 4. Copy the uploaded file to the destination path.
        Files.copy(file.getInputStream(), filePath);

        // 5. Set the new unique filename and the full URL in the DTO.
        String bookCoverUrl = baseUrl + "/api/v1/file/" + uniqueFilename;
        bookDto.setBookCover(uniqueFilename);
        bookDto.setBookCoverUrl(bookCoverUrl);

        // 6. Convert to an entity and save to the database.
        Book book = convertToBook(bookDto);
        Book savedBook = bookRepository.save(book);

        return convertToBookDto(savedBook);
    }

    @Override
    public BookDto getBook(Long isbn) {
        Book book = bookRepository.findById(isbn).orElseThrow(() -> new RuntimeException("Book not found with isbn : " + isbn));
        return convertToBookDto(book);
    }

    @Override
    public List<BookDto> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        return books.stream()
                .map(this::convertToBookDto)
                .toList();
    }

    @Override
    public BookDto updateBook(Long isbn, BookDto bookDto, MultipartFile file) throws IOException {
        Book book = bookRepository.findById(isbn).orElseThrow(() -> new RuntimeException("Book not found with isbn: " + isbn));

        String bookCover = book.getBookCover();
        String bookCoverUrl = book.getBookCoverUrl();

        // This block is now updated to handle file uploads with unique names
        if (file != null && !file.isEmpty()) {
            // 1. Delete the old file asynchronously.
            CompletableFuture.runAsync(() -> {
                try {
                    Files.deleteIfExists(Paths.get(path + File.separator + book.getBookCover()));
                } catch (IOException e) {
                    // It's better to log this error than to crash the whole operation
                    log.error("Failed to delete old file: {}", book.getBookCover(), e);
                }
            });

            // 2. Generate a unique filename for the new file.
            String originalFilename = file.getOriginalFilename();
            String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;

            // 3. Save the new file.
            Path filePath = Paths.get(path + File.separator + uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            // 4. Update the bookCover and bookCoverUrl with the new file's details.
            bookCover = uniqueFilename;
            bookCoverUrl = baseUrl + "/api/v1/file/" + bookCover;
        }

        bookDto.setBookCover(bookCover);
        bookDto.setBookCoverUrl(bookCoverUrl);

        // Update the existing book entity with new details
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setPrice(bookDto.getPrice());
        book.setDescription(bookDto.getDescription());
        book.setCategory(bookDto.getCategory());
        book.setQuantity(bookDto.getQuantity());
        book.setBookCover(bookCover);
        book.setBookCoverUrl(bookCoverUrl);

        Book updatedBook = bookRepository.save(book);

        return convertToBookDto(updatedBook);
    }

    @Transactional
    @Override
    public String deleteBook(Long isbn) throws IOException {
        Book book = bookRepository.findById(isbn).orElseThrow(() -> new RuntimeException("Book not found with isbn: " + isbn));
        Files.deleteIfExists(Paths.get(path + File.separator + book.getBookCover()));
        bookRepository.delete(book);
        return "Book Deleted successfully with isbn : " + isbn;
    }

    private BookDto convertToBookDto(Book book) {
        return BookDto.builder()
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .price(book.getPrice())
                .description(book.getDescription())
                .category(book.getCategory())
                .quantity(book.getQuantity())
                .bookCover(book.getBookCover())
                .bookCoverUrl(book.getBookCoverUrl())
                .build();
    }

    private Book convertToBook(BookDto bookDto) {
        return Book.builder()
                .isbn(bookDto.getIsbn())
                .title(bookDto.getTitle())
                .author(bookDto.getAuthor())
                .price(bookDto.getPrice())
                .description(bookDto.getDescription())
                .category(bookDto.getCategory())
                .quantity(bookDto.getQuantity())
                .bookCover(bookDto.getBookCover())
                .bookCoverUrl(bookDto.getBookCoverUrl())
                .build();
    }
}
