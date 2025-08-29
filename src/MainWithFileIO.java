import java.io.*;
import java.util.*;

// ------------ Book Class -----------------
class Book implements Serializable {
    private int bookId;
    private String title;
    private String author;
    private int quantity;

    public Book(int bookId, String title, String author, int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.quantity = quantity;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public void displayBook() {
        System.out.println("ID: " + bookId + ", Title: " + title + ", Author: " + author + ", Quantity: " + quantity);
    }
}

// ----------------- Person (Base) -----------------
abstract class Person implements Serializable {
    protected int id;
    protected String name;
    protected String contact;

    public Person(int id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public abstract void displayDetails();
}

// ----------------- Member Class -----------------
class Member extends Person {
    public Member(int id, String name, String contact) {
        super(id, name, contact);
    }

    @Override
    public void displayDetails() {
        System.out.println("Member ID: " + id + ", Name: " + name + ", Contact: " + contact);
    }
}

// ----------------- Transaction Class -----------------
class Transaction implements Serializable {
    private int bookId;
    private int memberId;
    private Date issueDate;

    public Transaction(int bookId, int memberId) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = new Date();
    }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public Date getIssueDate() { return issueDate; }

    public void displayTransaction() {
        System.out.println("Book ID: " + bookId + " issued to Member ID: " + memberId + " on " + issueDate);
    }
}

// ----------------- Library Management System -----------------
class LibraryManagementSystem {
    private Map<Integer, Book> books;
    private Map<Integer, Member> members;
    private List<Transaction> issuedBooks;

    // File paths
    private static final String BOOK_FILE = "books.dat";
    private static final String MEMBER_FILE = "members.dat";
    private static final String ISSUED_FILE = "issued.dat";

    public LibraryManagementSystem() {
        books = loadData(BOOK_FILE);
        members = loadData(MEMBER_FILE);
        issuedBooks = loadData(ISSUED_FILE);
    }

    // ---------- Generic Save/Load Methods ----------
    @SuppressWarnings("unchecked")
    private <T> T loadData(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (T) ois.readObject();
        } catch (Exception e) {
            return (filename.equals(ISSUED_FILE)) ? (T) new ArrayList<>() : (T) new HashMap<>();
        }
    }

    private void saveData(String filename, Object data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // --------Book Management ------
    public void addBook(Book book) {
        books.put(book.getBookId(), book);
        saveData(BOOK_FILE, books);
        System.out.println("Book added successfully!");
    }

    public void viewBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
        } else {
            books.values().forEach(Book::displayBook);
        }
    }

    // ---------- Member Management ----------
    public void registerMember(Member member) {
        members.put(member.id, member);
        saveData(MEMBER_FILE, members);
        System.out.println("Member registered successfully!");
    }

    public void viewMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered.");
        } else {
            members.values().forEach(Member::displayDetails);
        }
    }

    // ---------- Transaction Management ----------
    public void issueBook(int bookId, int memberId) {
        Book book = books.get(bookId);
        Member member = members.get(memberId);

        if (book == null) {
            System.out.println("Book not found!");
            return;
        }
        if (member == null) {
            System.out.println("Member not found!");
            return;
        }
        if (book.getQuantity() <= 0) {
            System.out.println("Book not available!");
            return;
        }

        book.setQuantity(book.getQuantity() - 1);
        issuedBooks.add(new Transaction(bookId, memberId));

        saveData(BOOK_FILE, books);
        saveData(ISSUED_FILE, issuedBooks);

        System.out.println("Book issued successfully!");
    }

    public void returnBook(int bookId, int memberId) {
        for (Transaction t : issuedBooks) {
            if (t.getBookId() == bookId && t.getMemberId() == memberId) {
                Book book = books.get(bookId);
                book.setQuantity(book.getQuantity() + 1);
                issuedBooks.remove(t);

                saveData(BOOK_FILE, books);
                saveData(ISSUED_FILE, issuedBooks);

                System.out.println("Book returned successfully!");
                return;
            }
        }
        System.out.println("No such transaction found!");
    }

    public void viewIssuedBooks() {
        if (issuedBooks.isEmpty()) {
            System.out.println("No books are issued.");
        } else {
            issuedBooks.forEach(Transaction::displayTransaction);
        }
    }
}

// ----------------- Main Class -----------------
public class MainWithFileIO {
    public static void main(String[] args) {
        LibraryManagementSystem library = new LibraryManagementSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Library Menu =====");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Register Member");
            System.out.println("4. View Members");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. View Issued Books");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Enter Book ID: ");
                    int bId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();
                    System.out.print("Enter Quantity: ");
                    int qty = sc.nextInt();
                    library.addBook(new Book(bId, title, author, qty));
                    break;
                case 2:
                    library.viewBooks();
                    break;
                case 3:
                    System.out.print("Enter Member ID: ");
                    int mId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Contact: ");
                    String contact = sc.nextLine();
                    library.registerMember(new Member(mId, name, contact));
                    break;
                case 4:
                    library.viewMembers();
                    break;
                case 5:
                    System.out.print("Enter Book ID: ");
                    int issueBId = sc.nextInt();
                    System.out.print("Enter Member ID: ");
                    int issueMId = sc.nextInt();
                    library.issueBook(issueBId, issueMId);
                    break;
                case 6:
                    System.out.print("Enter Book ID: ");
                    int returnBId = sc.nextInt();
                    System.out.print("Enter Member ID: ");
                    int returnMId = sc.nextInt();
                    library.returnBook(returnBId, returnMId);
                    break;
                case 7:
                    library.viewIssuedBooks();
                    break;
                case 8:
                    System.out.println("Exiting... Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}