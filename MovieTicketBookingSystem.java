// MovieTicketBookingSystem.java
import javax.swing.*;
import java.awt.*;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

// Enums
enum UserRole {
    ADMIN, EMPLOYEE, CUSTOMER
}

enum TicketType {
    REGULAR(1.0),
    STUDENT(0.8),
    SENIOR(0.7),
    CHILD(0.5);

    private final double discount;

    TicketType(double discount) {
        this.discount = discount;
    }

    public double getDiscount() {
        return discount;
    }
}

enum OrderStatus {
    PENDING, CONFIRMED, CANCELLED, COMPLETED
}

// Entity Classes
class Product<T> {
    private T id;
    private String name;
    private String category;
    private double price;

    public Product(T id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public T getId() { return id; }
    public void setId(T id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("ID: %s, Name: %s, Category: %s, Price: $%.2f",
                id, name, category, price);
    }
}

class Movie extends Product<String> {
    private int duration;
    private String barcode;

    public Movie(String id, String name, String category, int duration, double price) {
        super(id, name, category, price);
        this.duration = duration;
        this.barcode = generateBarcode(id);
    }

    private String generateBarcode(String id) {
        return "BC" + id + "MOV";
    }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public String getBarcode() { return barcode; }

    @Override
    public String toString() {
        return String.format("%s, Duration: %d min, Barcode: %s",
                super.toString(), duration, barcode);
    }
}

class Customer {
    private String customerId;
    private String name;
    private String email;
    private String phone;
    private List<Order> orders;

    public Customer(String customerId, String name, String email, String phone) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.orders = new ArrayList<>();
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<Order> getOrders() { return orders; }

    public void addOrder(Order order) {
        orders.add(order);
    }

    @Override
    public String toString() {
        return String.format("ID: %s, Name: %s, Email: %s, Phone: %s",
                customerId, name, email, phone);
    }
}

class User {
    private String username;
    private String password;
    private UserRole role;

    public User(String username, String password, UserRole role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }
}

class Ticket {
    private String ticketId;
    private Movie movie;
    private TicketType type;
    private int quantity;
    private double price;
    private String seatNumber;

    public Ticket(String ticketId, Movie movie, TicketType type, int quantity, String seatNumber) {
        this.ticketId = ticketId;
        this.movie = movie;
        this.type = type;
        this.quantity = quantity;
        this.seatNumber = seatNumber;
        this.price = movie.getPrice() * type.getDiscount() * quantity;
    }

    public String getTicketId() { return ticketId; }
    public Movie getMovie() { return movie; }
    public TicketType getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getFinalPrice() { return price; }
    public String getSeatNumber() { return seatNumber; }
}

class Order {
    private String orderId;
    private String customerId;
    private Date orderDate;
    private List<Ticket> tickets;
    private double totalAmount;
    private OrderStatus status;

    public Order(String orderId, String customerId) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderDate = new Date();
        this.tickets = new ArrayList<>();
        this.status = OrderStatus.PENDING;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public Date getOrderDate() { return orderDate; }
    public List<Ticket> getTickets() { return tickets; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        calculateTotal();
    }

    private void calculateTotal() {
        totalAmount = tickets.stream()
                .mapToDouble(Ticket::getFinalPrice)
                .sum();
    }

    public void generateInvoice() {
        BillInvoiceGenerator.generateInvoice(this);
    }
}

// Manager Classes
class MovieManager {
    private Map<String, Movie> movies;

    public MovieManager() {
        this.movies = new LinkedHashMap<>(); // keep insertion order for UI consistency
    }

    public void addMovie(Movie movie) {
        movies.put(movie.getId(), movie);
        System.out.println("Movie added successfully!");
    }

    public void updateMovie(String movieId, Movie updatedMovie) {
        if (movies.containsKey(movieId)) {
            movies.put(movieId, updatedMovie);
            System.out.println("Movie updated successfully!");
        } else {
            System.out.println("Movie not found!");
        }
    }

    public void deleteMovie(String movieId) {
        if (movies.remove(movieId) != null) {
            System.out.println("Movie deleted successfully!");
        } else {
            System.out.println("Movie not found!");
        }
    }

    public Movie getMovie(String movieId) {
        return movies.get(movieId);
    }

    public void displayAllMovies() {
        if (movies.isEmpty()) {
            System.out.println("No movies available!");
            return;
        }

        System.out.println("\n=== Available Movies ===");
        movies.values().forEach(System.out::println);
    }

    public Collection<Movie> getAllMovies() {
        return movies.values();
    }

    public Map<String, Movie> getMoviesMap() {
        return movies;
    }
}

class CustomerManager {
    private Map<String, Customer> customers;

    public CustomerManager() {
        this.customers = new LinkedHashMap<>();
    }

    public void addCustomer(Customer customer) {
        customers.put(customer.getCustomerId(), customer);
        System.out.println("Customer added successfully!");
    }

    public Customer getCustomer(String customerId) {
        return customers.get(customerId);
    }

    public void displayAllCustomers() {
        if (customers.isEmpty()) {
            System.out.println("No customers found!");
            return;
        }

        System.out.println("\n=== Customers ===");
        customers.values().forEach(System.out::println);
    }

    public Map<String, Customer> getCustomersMap() {
        return customers;
    }
}

class OrderManager {
    private Map<String, Order> orders;
    private int orderCounter;

    public OrderManager() {
        this.orders = new LinkedHashMap<>();
        this.orderCounter = 1;
    }

    public Order placeOrder(String customerId, List<Ticket> tickets) {
        String orderId = "ORD" + String.format("%04d", orderCounter++);
        Order order = new Order(orderId, customerId);

        for (Ticket ticket : tickets) {
            order.addTicket(ticket);
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orders.put(orderId, order);

        System.out.println("Order placed successfully! Order ID: " + orderId);
        return order;
    }

    public void viewOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order != null) {
            displayOrderDetails(order);
        } else {
            System.out.println("Order not found!");
        }
    }

    public void displayOrderDetails(Order order) {
        System.out.println("\n=== Order Details ===");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Customer ID: " + order.getCustomerId());
        System.out.println("Order Date: " + order.getOrderDate());
        System.out.println("Status: " + order.getStatus());
        System.out.println("\nTickets:");

        for (Ticket ticket : order.getTickets()) {
            System.out.printf("  - %s (%s) x%d - $%.2f%n",
                    ticket.getMovie().getName(),
                    ticket.getType(),
                    ticket.getQuantity(),
                    ticket.getFinalPrice());
        }

        System.out.printf("Total Amount: $%.2f%n", order.getTotalAmount());
    }

    public List<Order> getCustomerOrders(String customerId) {
        return orders.values().stream()
                .filter(order -> order.getCustomerId().equals(customerId))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    public Map<String, Order> getOrdersMap() {
        return orders;
    }
}

class UserManager {
    private Map<String, User> users;

    public UserManager() {
        this.users = new LinkedHashMap<>();
    }

    public void registerUser(User user) {
        users.put(user.getUsername(), user);
    }

    public User authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.authenticate(password)) {
            return user;
        }
        return null;
    }

    public void displayAllUsers() {
        users.values().forEach(user ->
                System.out.println("Username: " + user.getUsername() +
                        ", Role: " + user.getRole()));
    }

    public Map<String, User> getUsersMap() {
        return users;
    }
}

// Utility Classes
class BillInvoiceGenerator {
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void generateInvoice(Order order) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("              MOVIE TICKET INVOICE");
        System.out.println("=".repeat(50));
        System.out.println("Invoice Date: " + dateFormat.format(new Date()));
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Customer ID: " + order.getCustomerId());
        System.out.println("-".repeat(50));

        System.out.printf("%-20s %-10s %-8s %-10s%n",
                "Movie", "Type", "Qty", "Amount");
        System.out.println("-".repeat(50));

        for (Ticket ticket : order.getTickets()) {
            System.out.printf("%-20s %-10s %-8d $%-9.2f%n",
                    truncateString(ticket.getMovie().getName(), 19),
                    ticket.getType(),
                    ticket.getQuantity(),
                    ticket.getFinalPrice());
        }

        System.out.println("-".repeat(50));
        System.out.printf("%-40s $%-9.2f%n", "TOTAL:", order.getTotalAmount());
        System.out.println("=".repeat(50));
        System.out.println("        Thank you for your purchase!");
        System.out.println("=".repeat(50));
    }

    private static String truncateString(String str, int length) {
        return str.length() > length ? str.substring(0, length) : str;
    }
}

class ReportGenerator {
    private OrderManager orderManager;
    private MovieManager movieManager;
    private CustomerManager customerManager;

    public ReportGenerator(OrderManager orderManager, MovieManager movieManager, CustomerManager customerManager) {
        this.orderManager = orderManager;
        this.movieManager = movieManager;
        this.customerManager = customerManager;
    }

    public void generateSalesReport() {
        System.out.println("\n=== Sales Report ===");
        double totalRevenue = orderManager.getOrdersMap().values().stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();
        System.out.printf("Total Revenue: $%.2f%n", totalRevenue);
        System.out.println("Total Orders: " + orderManager.getOrdersMap().size());
    }

    public void generateMovieReport() {
        System.out.println("\n=== Movie Popularity Report ===");
        movieManager.displayAllMovies();
    }

    public void generateCustomerReport() {
        System.out.println("\n=== Customer Activity Report ===");
        customerManager.displayAllCustomers();
    }
}

class BarcodeGenerator {
    public static String generateBarcode(String prefix, String id) {
        return prefix + "-" + id + "-" + System.currentTimeMillis();
    }

    public static void displayBarcode(String barcode) {
        System.out.println("Barcode: " + barcode);
        System.out.println("┌" + "─".repeat(barcode.length() + 2) + "┐");
        System.out.println("│ " + barcode + " │");
        System.out.println("└" + "─".repeat(barcode.length() + 2) + "┘");
    }
}

// GUI Classes
class MovieBookingGUI extends JFrame {
    private MovieManager movieManager;
    private CustomerManager customerManager;
    private OrderManager orderManager;
    private UserManager userManager;
    private User currentUser;
    private JPanel mainPanel;
    private CardLayout cardLayout;

    public MovieBookingGUI(MovieManager mm, CustomerManager cm, OrderManager om, UserManager um) {
        this.movieManager = mm;
        this.customerManager = cm;
        this.orderManager = om;
        this.userManager = um;

        initializeSampleDataIfEmpty();
        initializeGUI();
    }

    private void initializeSampleDataIfEmpty() {
        if (movieManager.getAllMovies().isEmpty()) {
            movieManager.addMovie(new Movie("M001", "Avengers: Endgame", "Action", 180, 12.00));
            movieManager.addMovie(new Movie("M002", "The Lion King", "Animation", 118, 10.00));
            movieManager.addMovie(new Movie("M003", "Inception", "Sci-Fi", 148, 11.50));
        }

        if (customerManager.getCustomersMap().isEmpty()) {
            customerManager.addCustomer(new Customer("C001", "John Doe", "john@email.com", "123-456-7890"));
            customerManager.addCustomer(new Customer("C002", "Jane Smith", "jane@email.com", "123-456-7891"));
        }

        if (userManager.getUsersMap().isEmpty()) {
            userManager.registerUser(new User("admin", "admin123", UserRole.ADMIN));
            userManager.registerUser(new User("employee", "emp123", UserRole.EMPLOYEE));
            userManager.registerUser(new User("customer", "cust123", UserRole.CUSTOMER));
        }
    }

    private void initializeGUI() {
        setTitle("Movie Ticket Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create different panels
        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createAdminPanel(), "ADMIN");
        mainPanel.add(createEmployeePanel(), "EMPLOYEE");
        mainPanel.add(createCustomerPanel(), "CUSTOMER");
        mainPanel.add(createMoviePanel(), "MOVIES");
        mainPanel.add(createBookingPanel(), "BOOKING");
        mainPanel.add(createOrderPanel(), "ORDERS");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Movie Ticket Booking System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JButton loginButton = new JButton("Login");
        JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; panel.add(roleCombo, gbc);

        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(usernameField, gbc);

        gbc.gridy = 3; gbc.gridx = 0; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            UserRole selectedRole = (UserRole) roleCombo.getSelectedItem();

            // For demo: accept any non-empty credentials and role selection
            if (!username.isEmpty() && !password.isEmpty() && selectedRole != null) {
                // set currentUser to a valid user object if exists in userManager; otherwise create temporary
                User user = userManager.authenticate(username, password);
                if (user == null) {
                    user = new User(username, password, selectedRole); // temporary session user
                }
                currentUser = user;
                switch (selectedRole) {
                    case ADMIN:
                        cardLayout.show(mainPanel, "ADMIN");
                        break;
                    case EMPLOYEE:
                        cardLayout.show(mainPanel, "EMPLOYEE");
                        break;
                    case CUSTOMER:
                        cardLayout.show(mainPanel, "CUSTOMER");
                        break;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter username, password and select role.");
            }
        });

        return panel;
    }

    private boolean isValidLogin(String username, String password, UserRole role) {
        return !username.isEmpty() && !password.isEmpty();
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Administrator Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton manageMoviesBtn = new JButton("Manage Movies");
        JButton manageUsersBtn = new JButton("Manage Users");
        JButton viewReportsBtn = new JButton("View Reports");
        JButton logoutBtn = new JButton("Logout");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        buttonPanel.add(manageMoviesBtn);
        buttonPanel.add(manageUsersBtn);
        buttonPanel.add(viewReportsBtn);
        buttonPanel.add(logoutBtn);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        manageMoviesBtn.addActionListener(e -> cardLayout.show(mainPanel, "MOVIES"));
        viewReportsBtn.addActionListener(e -> generateReports());
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));

        return panel;
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Employee Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton viewMoviesBtn = new JButton("View Movies");
        JButton processOrdersBtn = new JButton("Process Orders");
        JButton generateBillsBtn = new JButton("Generate Bills");
        JButton logoutBtn = new JButton("Logout");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        buttonPanel.add(viewMoviesBtn);
        buttonPanel.add(processOrdersBtn);
        buttonPanel.add(generateBillsBtn);
        buttonPanel.add(logoutBtn);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        viewMoviesBtn.addActionListener(e -> cardLayout.show(mainPanel, "MOVIES"));
        processOrdersBtn.addActionListener(e -> cardLayout.show(mainPanel, "ORDERS"));
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));

        return panel;
    }

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Customer Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton viewMoviesBtn = new JButton("View Movies");
        JButton bookTicketsBtn = new JButton("Book Tickets");
        JButton myOrdersBtn = new JButton("My Orders");
        JButton logoutBtn = new JButton("Logout");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        buttonPanel.add(viewMoviesBtn);
        buttonPanel.add(bookTicketsBtn);
        buttonPanel.add(myOrdersBtn);
        buttonPanel.add(logoutBtn);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        viewMoviesBtn.addActionListener(e -> cardLayout.show(mainPanel, "MOVIES"));
        bookTicketsBtn.addActionListener(e -> cardLayout.show(mainPanel, "BOOKING"));
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));

        return panel;
    }

    private JPanel createMoviePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultListModel<String> movieListModel = new DefaultListModel<>();
        for (Movie movie : movieManager.getAllMovies()) {
            movieListModel.addElement(movie.toString());
        }

        JList<String> movieList = new JList<>(movieListModel);
        JScrollPane scrollPane = new JScrollPane(movieList);

        JButton backButton = new JButton("Back");
        JButton refreshButton = new JButton("Refresh");
        JButton bookButton = new JButton("Book Selected Movie");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(backButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(bookButton);

        panel.add(new JLabel("Available Movies:", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            if (currentUser != null) {
                switch (currentUser.getRole()) {
                    case ADMIN: cardLayout.show(mainPanel, "ADMIN"); break;
                    case EMPLOYEE: cardLayout.show(mainPanel, "EMPLOYEE"); break;
                    case CUSTOMER: cardLayout.show(mainPanel, "CUSTOMER"); break;
                }
            } else {
                cardLayout.show(mainPanel, "LOGIN");
            }
        });

        bookButton.addActionListener(e -> {
            if (!movieList.isSelectionEmpty()) {
                cardLayout.show(mainPanel, "BOOKING");
            } else {
                JOptionPane.showMessageDialog(this, "Please select a movie first!");
            }
        });

        refreshButton.addActionListener(e -> {
            movieListModel.clear();
            for (Movie movie : movieManager.getAllMovies()) {
                movieListModel.addElement(movie.toString());
            }
        });

        return panel;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<String> movieCombo = new JComboBox<>();
        List<Movie> movieList = new ArrayList<>(movieManager.getAllMovies());
        for (Movie movie : movieList) {
            movieCombo.addItem(movie.getName() + " - $" + movie.getPrice());
        }

        JComboBox<TicketType> ticketType = new JComboBox<>(TicketType.values());
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JTextField seatField = new JTextField();
        JTextField customerIdField = new JTextField("C001");
        JButton confirmButton = new JButton("Confirm Booking");
        JButton backButton = new JButton("Back");

        panel.add(new JLabel("Select Movie:"));
        panel.add(movieCombo);
        panel.add(new JLabel("Ticket Type:"));
        panel.add(ticketType);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantitySpinner);
        panel.add(new JLabel("Seat Number:"));
        panel.add(seatField);
        panel.add(new JLabel("Customer ID:"));
        panel.add(customerIdField);
        panel.add(backButton);
        panel.add(confirmButton);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MOVIES"));
        confirmButton.addActionListener(e -> {
            try {
                int selectedIndex = movieCombo.getSelectedIndex();
                if (selectedIndex < 0 || selectedIndex >= movieList.size()) {
                    JOptionPane.showMessageDialog(this, "Please select a movie.");
                    return;
                }
                Movie selectedMovie = movieList.get(selectedIndex);

                Ticket ticket = new Ticket(
                        "T" + System.currentTimeMillis(),
                        selectedMovie,
                        (TicketType) ticketType.getSelectedItem(),
                        (Integer) quantitySpinner.getValue(),
                        seatField.getText()
                );

                List<Ticket> tickets = new ArrayList<>();
                tickets.add(ticket);

                Order order = orderManager.placeOrder(customerIdField.getText().trim(), tickets);
                order.generateInvoice();

                JOptionPane.showMessageDialog(this,
                        "Booking confirmed!\nOrder ID: " + order.getOrderId() +
                                "\nTotal: $" + order.getTotalAmount());

                cardLayout.show(mainPanel, "MOVIES");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error processing booking: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultListModel<String> orderListModel = new DefaultListModel<>();
        for (Order order : orderManager.getOrdersMap().values()) {
            orderListModel.addElement("Order: " + order.getOrderId() + " - Customer: " + order.getCustomerId() + " - Total: $" + order.getTotalAmount());
        }

        JList<String> orderList = new JList<>(orderListModel);
        JScrollPane scrollPane = new JScrollPane(orderList);

        JButton backButton = new JButton("Back");
        JButton viewDetailsButton = new JButton("View Details");
        JButton generateInvoiceButton = new JButton("Generate Invoice");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(backButton);
        buttonPanel.add(viewDetailsButton);
        buttonPanel.add(generateInvoiceButton);

        panel.add(new JLabel("All Orders:", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "EMPLOYEE"));

        viewDetailsButton.addActionListener(e -> {
            int selectedIndex = orderList.getSelectedIndex();
            if (selectedIndex != -1) {
                List<Order> orders = new ArrayList<>(orderManager.getOrdersMap().values());
                Order selectedOrder = orders.get(selectedIndex);
                orderManager.displayOrderDetails(selectedOrder);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an order first!");
            }
        });

        generateInvoiceButton.addActionListener(e -> {
            int selectedIndex = orderList.getSelectedIndex();
            if (selectedIndex != -1) {
                List<Order> orders = new ArrayList<>(orderManager.getOrdersMap().values());
                Order selectedOrder = orders.get(selectedIndex);
                selectedOrder.generateInvoice();
            } else {
                JOptionPane.showMessageDialog(this, "Please select an order first!");
            }
        });

        return panel;
    }

    private void generateReports() {
        ReportGenerator reportGenerator = new ReportGenerator(orderManager, movieManager, customerManager);

        JTextArea reportArea = new JTextArea(20, 50);
        reportArea.setEditable(false);

        // Redirect console output to JTextArea
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        PrintStream printStream = new PrintStream(new CustomOutputStream(reportArea));
        System.setOut(printStream);
        System.setErr(printStream);

        reportGenerator.generateSalesReport();
        reportGenerator.generateMovieReport();
        reportGenerator.generateCustomerReport();

        // flush and restore original streams
        System.out.flush();
        System.setOut(oldOut);
        System.setErr(oldErr);

        JScrollPane scrollPane = new JScrollPane(reportArea);
        JOptionPane.showMessageDialog(this, scrollPane, "System Reports", JOptionPane.INFORMATION_MESSAGE);
    }

    // Custom OutputStream for redirecting console to JTextArea
    class CustomOutputStream extends java.io.OutputStream {
        private JTextArea textArea;

        public CustomOutputStream(JTextArea textArea) {
            this.textArea = textArea;
        }

        @Override
        public void write(int b) {
            SwingUtilities.invokeLater(() -> {
                textArea.append(String.valueOf((char) b));
                textArea.setCaretPosition(textArea.getDocument().getLength());
            });
        }

        @Override
        public void write(byte[] b, int off, int len) {
            final String s = new String(b, off, len);
            SwingUtilities.invokeLater(() -> {
                textArea.append(s);
                textArea.setCaretPosition(textArea.getDocument().getLength());
            });
        }
    }
}

// Console Application
public class MovieTicketBookingSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static MovieManager movieManager = new MovieManager();
    private static CustomerManager customerManager = new CustomerManager();
    private static OrderManager orderManager = new OrderManager();
    private static UserManager userManager = new UserManager();

    public static void main(String[] args) {
        // Provide some sample data:
        initializeSampleData();

        System.out.println("=== Movie Ticket Booking System ===");
        System.out.println("1. Console Version");
        System.out.println("2. GUI Version");
        System.out.print("Choose option: ");

        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            choice = 1;
        }

        if (choice == 1) {
            runConsoleVersion();
        } else if (choice == 2) {
            runGUIVersion();
        } else {
            System.out.println("Invalid choice! Running console version...");
            runConsoleVersion();
        }
    }

    private static void runConsoleVersion() {
        showMainMenu();
    }

    private static void runGUIVersion() {
        SwingUtilities.invokeLater(() -> {
            MovieBookingGUI gui = new MovieBookingGUI(movieManager, customerManager, orderManager, userManager);
            gui.setVisible(true);
        });
    }

    private static void initializeSampleData() {
        // Add sample movies
        movieManager.addMovie(new Movie("M001", "Avengers: Endgame", "Action", 180, 12.00));
        movieManager.addMovie(new Movie("M002", "The Lion King", "Animation", 118, 10.00));
        movieManager.addMovie(new Movie("M003", "Inception", "Sci-Fi", 148, 11.50));

        // Add sample customers
        customerManager.addCustomer(new Customer("C001", "John Doe", "john@email.com", "123-456-7890"));
        customerManager.addCustomer(new Customer("C002", "Jane Smith", "jane@email.com", "123-456-7891"));

        // Add sample users
        userManager.registerUser(new User("admin", "admin123", UserRole.ADMIN));
        userManager.registerUser(new User("employee", "emp123", UserRole.EMPLOYEE));
        userManager.registerUser(new User("customer", "cust123", UserRole.CUSTOMER));
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\n=== Movie Ticket Booking System ===");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");

            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    System.out.println("Thank you for using our system!");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User currentUser = userManager.authenticate(username, password);
        if (currentUser != null) {
            switch (currentUser.getRole()) {
                case ADMIN:
                    showAdminMenu();
                    break;
                case EMPLOYEE:
                    showEmployeeMenu();
                    break;
                case CUSTOMER:
                    showCustomerMenu();
                    break;
            }
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private static void showAdminMenu() {
        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. Manage Movies");
            System.out.println("2. Manage Customers");
            System.out.println("3. View Reports");
            System.out.println("4. View All Orders");
            System.out.println("5. Logout");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    manageMovies();
                    break;
                case 2:
                    manageCustomers();
                    break;
                case 3:
                    viewReports();
                    break;
                case 4:
                    viewAllOrders();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void showEmployeeMenu() {
        while (true) {
            System.out.println("\n=== Employee Menu ===");
            System.out.println("1. View Movies");
            System.out.println("2. Manage Customers");
            System.out.println("3. Process Orders");
            System.out.println("4. Generate Bills");
            System.out.println("5. View Reports");
            System.out.println("6. Logout");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    movieManager.displayAllMovies();
                    break;
                case 2:
                    manageCustomers();
                    break;
                case 3:
                    processOrders();
                    break;
                case 4:
                    generateBill();
                    break;
                case 5:
                    viewReports();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void showCustomerMenu() {
        while (true) {
            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. View Movies");
            System.out.println("2. Book Tickets");
            System.out.println("3. View My Orders");
            System.out.println("4. Logout");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    movieManager.displayAllMovies();
                    break;
                case 2:
                    bookTickets();
                    break;
                case 3:
                    viewCustomerOrders();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void manageMovies() {
        while (true) {
            System.out.println("\n=== Movie Management ===");
            System.out.println("1. Add Movie");
            System.out.println("2. Update Movie");
            System.out.println("3. Delete Movie");
            System.out.println("4. View All Movies");
            System.out.println("5. Back");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    addMovie();
                    break;
                case 2:
                    updateMovie();
                    break;
                case 3:
                    deleteMovie();
                    break;
                case 4:
                    movieManager.displayAllMovies();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void addMovie() {
        System.out.print("Enter Movie ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Movie Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Enter Duration (minutes): ");
        int duration = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter Price: ");
        double price = Double.parseDouble(scanner.nextLine().trim());

        Movie movie = new Movie(id, name, category, duration, price);
        movieManager.addMovie(movie);
    }

    private static void updateMovie() {
        System.out.print("Enter Movie ID to update: ");
        String id = scanner.nextLine().trim();

        Movie existingMovie = movieManager.getMovie(id);
        if (existingMovie != null) {
            System.out.print("Enter New Movie Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter New Category: ");
            String category = scanner.nextLine().trim();
            System.out.print("Enter New Duration (minutes): ");
            int duration = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter New Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            Movie updatedMovie = new Movie(id, name, category, duration, price);
            movieManager.updateMovie(id, updatedMovie);
        } else {
            System.out.println("Movie not found!");
        }
    }

    private static void deleteMovie() {
        System.out.print("Enter Movie ID to delete: ");
        String id = scanner.nextLine().trim();
        movieManager.deleteMovie(id);
    }

    private static void manageCustomers() {
        while (true) {
            System.out.println("\n=== Customer Management ===");
            System.out.println("1. Add Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Back");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    addCustomer();
                    break;
                case 2:
                    customerManager.displayAllCustomers();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void addCustomer() {
        System.out.print("Enter Customer ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine().trim();

        Customer customer = new Customer(id, name, email, phone);
        customerManager.addCustomer(customer);
    }

    private static void processOrders() {
        System.out.println("\n=== Order Processing ===");
        viewAllOrders();

        System.out.print("Enter Order ID to process: ");
        String orderId = scanner.nextLine().trim();

        Order order = orderManager.getOrdersMap().get(orderId);
        if (order != null) {
            System.out.println("1. Confirm Order");
            System.out.println("2. Cancel Order");
            System.out.print("Choose action: ");

            int action;
            try {
                action = Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                return;
            }

            switch (action) {
                case 1:
                    order.setStatus(OrderStatus.CONFIRMED);
                    System.out.println("Order confirmed!");
                    break;
                case 2:
                    order.setStatus(OrderStatus.CANCELLED);
                    System.out.println("Order cancelled!");
                    break;
                default:
                    System.out.println("Invalid action!");
            }
        } else {
            System.out.println("Order not found!");
        }
    }

    private static void generateBill() {
        System.out.print("Enter Order ID to generate bill: ");
        String orderId = scanner.nextLine().trim();

        Order order = orderManager.getOrdersMap().get(orderId);
        if (order != null) {
            order.generateInvoice();
        } else {
            System.out.println("Order not found!");
        }
    }

    private static void viewReports() {
        ReportGenerator reportGenerator = new ReportGenerator(orderManager, movieManager, customerManager);
        reportGenerator.generateSalesReport();
        reportGenerator.generateMovieReport();
        reportGenerator.generateCustomerReport();
    }

    private static void viewAllOrders() {
        if (orderManager.getOrdersMap().isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        orderManager.getOrdersMap().values().forEach(orderManager::displayOrderDetails);
    }

    private static void bookTickets() {
        movieManager.displayAllMovies();
        System.out.print("Enter Movie ID to book: ");
        String mid = scanner.nextLine().trim();
        Movie movie = movieManager.getMovie(mid);
        if (movie == null) {
            System.out.println("Movie not found.");
            return;
        }

        System.out.print("Enter Ticket Type (REGULAR/STUDENT/SENIOR/CHILD): ");
        TicketType type;
        try {
            type = TicketType.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid ticket type. Defaulting to REGULAR.");
            type = TicketType.REGULAR;
        }

        System.out.print("Enter quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter Seat Number: ");
        String seat = scanner.nextLine().trim();
        System.out.print("Enter Customer ID: ");
        String cid = scanner.nextLine().trim();

        Ticket ticket = new Ticket("T" + System.currentTimeMillis(), movie, type, qty, seat);
        List<Ticket> tickets = new ArrayList<>();
        tickets.add(ticket);
        Order order = orderManager.placeOrder(cid, tickets);
        order.generateInvoice();
    }

    private static void viewCustomerOrders() {
        System.out.print("Enter Customer ID: ");
        String cid = scanner.nextLine().trim();
        List<Order> orders = orderManager.getCustomerOrders(cid);
        if (orders.isEmpty()) {
            System.out.println("No orders for customer " + cid);
            return;
        }
        orders.forEach(orderManager::displayOrderDetails);
    }
}
