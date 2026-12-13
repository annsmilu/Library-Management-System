import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class LibraryManagementSystem {
    public static void main(String[] args) {
        Library library = new Library();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\nLibrary Menu:");
            System.out.println("1. Add Book (Librarian)");
            System.out.println("2. Remove Book (Librarian)");
            System.out.println("3. Update Book (Librarian)");
            System.out.println("4. Search Books");
            System.out.println("5. Register User");
            System.out.println("6. Search Users");
            System.out.println("7. Borrow Book");
            System.out.println("8. Return Book");
            System.out.println("9. Exit");
            System.out.print("Choose: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Author: ");
                    String author = scanner.nextLine();
                    System.out.print("ISBN: ");
                    String isbn = scanner.nextLine();
                    System.out.print("Genre: ");
                    String genre = scanner.nextLine();
                    Book book = new Book(title, author, isbn, genre);
                    new Librarian("LIB001", "Admin", "admin@lib.com").addBookToLibrary(library, book);
                    break;
                case 2:
                    System.out.print("ISBN to remove: ");
                    isbn = scanner.nextLine();
                    new Librarian("LIB001", "Admin", "admin@lib.com").removeBookFromLibrary(library, isbn);
                    break;
                case 3:
                    System.out.print("ISBN to update: ");
                    isbn = scanner.nextLine();
                    System.out.print("New Title: ");
                    title = scanner.nextLine();
                    System.out.print("New Author: ");
                    author = scanner.nextLine();
                    System.out.print("New Genre: ");
                    genre = scanner.nextLine();
                    library.updateBook(isbn, title, author, genre);
                    break;
                case 4:
                    System.out.println("Search by: 1.Title 2.Author 3.ISBN 4.Genre");
                    int searchType = scanner.nextInt();
                    scanner.nextLine();
                    String query = scanner.nextLine();
                    List<Book> results = new ArrayList<>();
                    if (searchType == 1) results = library.searchBooksByTitle(query);
                    else if (searchType == 2) results = library.searchBooksByAuthor(query);
                    else if (searchType == 4) results = library.searchBooksByGenre(query);
                    else {
                        Book b = library.searchBooksByIsbn(query);
                        if (b != null) results.add(b);
                    }
                    System.out.println("Results: " + results);
                    break;
                case 5:
                    System.out.print("User ID: ");
                    String userId = scanner.nextLine();
                    System.out.print("Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Contact: ");
                    String contact = scanner.nextLine();
                    User user = new User(userId, name, contact);
                    library.registerUser(user);
                    break;
                case 6:
                    System.out.println("Search by: 1.ID 2.Name");
                    searchType = scanner.nextInt();
                    scanner.nextLine();
                    query = scanner.nextLine();
                    if (searchType == 1) {
                        user = library.searchUserById(query);
                        System.out.println("Result: " + user);
                    } else {
                        List<User> userResults = library.searchUserByName(query);
                        System.out.println("Results: " + userResults);
                    }
                    break;
                case 7:
                    System.out.print("User ID: ");
                    userId = scanner.nextLine();
                    System.out.print("ISBN: ");
                    isbn = scanner.nextLine();
                    library.borrowBook(userId, isbn);
                    break;
                case 8:
                    System.out.print("User ID: ");
                    userId = scanner.nextLine();
                    System.out.print("ISBN: ");
                    isbn = scanner.nextLine();
                    library.returnBook(userId, isbn);
                    break;
                case 9:
                    System.exit(0);
            }
        }
    }
}

// ========== Supporting Classes (non-public) ==========

class BorrowTransaction {
    private String transactionId;
    private Book book;
    private User user;
    private Date borrowDate;
    private Date returnDate;

    public BorrowTransaction(Book book, User user) {
        this.transactionId = UUID.randomUUID().toString().substring(0, 8);
        this.book = book;
        this.user = user;
        this.borrowDate = new Date();
        this.returnDate = null;
    }

    public String getTransactionId() { return transactionId; }
    public Book getBook() { return book; }
    public User getUser() { return user; }
    public Date getBorrowDate() { return borrowDate; }
    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    @Override
    public String toString() {
        return "Transaction [ID=" + transactionId + ", Book=" + book.getTitle() + ", User=" + user.getName() +
               ", Borrowed=" + borrowDate + ", Returned=" + (returnDate != null ? returnDate : "Not returned") + "]";
    }
}

class Book {
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private boolean available;

    public Book(String title, String author, String isbn, String genre) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.available = true;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getGenre() { return genre; }
    public boolean isAvailable() { return available; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "Book [ISBN=" + isbn + ", Title=" + title + ", Author=" + author + ", Genre=" + genre + ", Available=" + available + "]";
    }
}

class User {
    private String userId;
    private String name;
    private String contact;
    private List<BorrowTransaction> borrowedBooks = new ArrayList<>();

    public User(String userId, String name, String contact) {
        this.userId = userId;
        this.name = name;
        this.contact = contact;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public List<BorrowTransaction> getBorrowedBooks() { return borrowedBooks; }

    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }

    public boolean canBorrowMore() {
        return borrowedBooks.size() < 5;
    }

    public void addBorrowedBook(BorrowTransaction transaction) {
        borrowedBooks.add(transaction);
    }

    public void removeBorrowedBook(Book book) {
        borrowedBooks.removeIf(t -> t.getBook().getIsbn().equals(book.getIsbn()));
    }

    @Override
    public String toString() {
        return "User [ID=" + userId + ", Name=" + name + ", Contact=" + contact + ", Borrowed=" + borrowedBooks.size() + "]";
    }
}

class Librarian extends User {
    public Librarian(String userId, String name, String contact) {
        super(userId, name, contact);
    }

    public void addBookToLibrary(Library library, Book book) {
        library.addBook(book);
    }

    public void removeBookFromLibrary(Library library, String isbn) {
        library.removeBook(isbn);
    }

    public void manageUser(Library library, User user) {
        library.registerUser(user);
    }
}

class Library {
    private List<Book> books = new ArrayList<>();
    private List<User> users = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
        System.out.println("Book added: " + book);
    }

    public void removeBook(String isbn) {
        books.removeIf(b -> b.getIsbn().equals(isbn));
        System.out.println("Book removed with ISBN: " + isbn);
    }
public void updateBook(String isbn, String newTitle, String newAuthor, String newGenre) {
        for (Book b : books) {
            if (b.getIsbn().equals(isbn)) {
                b.setTitle(newTitle);
                b.setAuthor(newAuthor);
                b.setGenre(newGenre);
                System.out.println("Book updated: " + b);
                return;
            }
        }
        System.out.println("Book not found.");
    }

    public List<Book> searchBooksByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public List<Book> searchBooksByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public Book searchBooksByIsbn(String isbn) {
        for (Book b : books) {
            if (b.getIsbn().equals(isbn)) {
                return b;
            }
        }
        return null;
    }

    public List<Book> searchBooksByGenre(String genre) {
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (b.getGenre().toLowerCase().equals(genre.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public void registerUser(User user) {
        users.add(user);
        System.out.println("User registered: " + user);
    }

    public User searchUserById(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    public List<User> searchUserByName(String name) {
        List<User> result = new ArrayList<>();
        for (User u : users) {
            if (u.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(u);
            }
        }
        return result;
    }

    public void borrowBook(String userId, String isbn) {
        User user = searchUserById(userId);
        Book book = searchBooksByIsbn(isbn);
        if (user == null || book == null) {
            System.out.println("User or Book not found.");
            return;
        }
        if (!book.isAvailable()) {
            System.out.println("Book is not available.");
            return;
        }
        if (!user.canBorrowMore()) {
            System.out.println("User has reached borrow limit.");
            return;
        }
        BorrowTransaction transaction = new BorrowTransaction(book, user);
        user.addBorrowedBook(transaction);
        book.setAvailable(false);
        System.out.println("Book borrowed: " + transaction);
    }

    public void returnBook(String userId, String isbn) {
        User user = searchUserById(userId);
        Book book = searchBooksByIsbn(isbn);
        if (user == null || book == null) {
            System.out.println("User or Book not found.");
            return;
        }
        for (BorrowTransaction t : new ArrayList<>(user.getBorrowedBooks())) {
            if (t.getBook().getIsbn().equals(isbn)) {
                t.setReturnDate(new Date());
                user.removeBorrowedBook(book);
                book.setAvailable(true);
                System.out.println("Book returned: " + t);
                return;
            }
        }
        System.out.println("No such borrow transaction.");
    }
}
