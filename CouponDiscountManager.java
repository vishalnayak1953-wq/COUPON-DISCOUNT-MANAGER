import java.util.Scanner;

class Coupon {
    String code, type;
    double value, minPurchase;
    Coupon(String c, String t, double v, double m) {
        code = c.trim(); type = t.trim().toUpperCase();
        value = v; minPurchase = m;
    }
    double discount(double amount) {
        double d;
        if (type.equals("PERCENT")) d = amount * value / 100;
        else d = value;
        if (d > amount) d = amount;
        return d;
    }
}

// HASHING: hash function with linear probing.
class HashTable {
    Coupon[] table = new Coupon[20];
    int hash(String s) {
        s = s.trim().toUpperCase();
        int sum = 0;
        for (int i = 0; i < s.length(); i++) sum += s.charAt(i);
        return sum % 20;
    }
    boolean insert(Coupon c) {
        int index = hash(c.code);
        for (int i = 0; i < 20; i++) {
            int p = (index + i) % 20;
            if (table[p] == null) { table[p] = c; return true; }
            if (table[p].code.equalsIgnoreCase(c.code)) return false;
        }
        return false;
    }
    Coupon search(String s) {
        int index = hash(s);
        for (int i = 0; i < 20; i++) {
            int p = (index + i) % 20;
            if (table[p] == null) return null;
            if (table[p].code.equalsIgnoreCase(s.trim())) return table[p];
        }
        return null;
    }
    void display() {
        for (int i = 0; i < 20; i++)
            if (table[i] != null)
                System.out.println(table[i].code + " | " + table[i].type +
                    " | " + table[i].value + " | Minimum: " + table[i].minPurchase);
    }
}

// BST: nodes are arranged by minimum purchase amount.
class Node {
    Coupon data;
    Node left, right;
    Node(Coupon c) { data = c; }
}
class CouponBST {
    Node root;
    void insert(Coupon c) { root = insertNode(root, c); }
    Node insertNode(Node n, Coupon c) {
        if (n == null) return new Node(c);
        if (c.minPurchase < n.data.minPurchase) n.left = insertNode(n.left, c);
        else n.right = insertNode(n.right, c);
        return n;
    }
    int eligible(Node n, double amount, Coupon[] a, int count) {
        if (n == null) return count;
        if (amount < n.data.minPurchase) return eligible(n.left, amount, a, count);
        count = eligible(n.left, amount, a, count);
        a[count++] = n.data;
        return eligible(n.right, amount, a, count);
    }
    int eligible(double amount, Coupon[] a) { return eligible(root, amount, a, 0); }
}

public class CouponDiscountManager {
    static boolean add(Coupon c, HashTable h, CouponBST b) {
        if (!h.insert(c)) return false;
        b.insert(c);
        return true;
    }

    // GREEDY: choose the eligible coupon with maximum discount.
    static Coupon best(Coupon[] a, int n, double amount) {
        Coupon result = null;
        double max = -1;
        for (int i = 0; i < n; i++) {
            double d = a[i].discount(amount);
            if (d > max) { max = d; result = a[i]; }
        }
        return result;
    }

    // SORTING: Bubble Sort, highest discount first.
    static void sort(Coupon[] a, int n, double amount) {
        for (int i = 0; i < n - 1; i++)
            for (int j = 0; j < n - i - 1; j++)
                if (a[j].discount(amount) < a[j + 1].discount(amount)) {
                    Coupon temp = a[j]; a[j] = a[j + 1]; a[j + 1] = temp;
                }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        HashTable hash = new HashTable();
        CouponBST bst = new CouponBST();
        add(new Coupon("SAVE10", "PERCENT", 10, 500), hash, bst);
        add(new Coupon("SAVE20", "PERCENT", 20, 1000), hash, bst);
        add(new Coupon("FLAT200", "FLAT", 200, 800), hash, bst);
        add(new Coupon("FLAT400", "FLAT", 400, 2500), hash, bst);

        int choice;
        do {
            System.out.println("\n--- COUPON & DISCOUNT MANAGER ---");
            System.out.println("1. Display coupons");
            System.out.println("2. Search coupon");
            System.out.println("3. Find best discount");
            System.out.println("4. Sort eligible coupons");
            System.out.println("5. Add coupon");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt(); sc.nextLine();

            if (choice == 1) {
                hash.display();
            } else if (choice == 2) {
                System.out.print("Enter coupon code: ");
                Coupon c = hash.search(sc.nextLine());
                if (c == null) System.out.println("Coupon not found.");
                else System.out.println(c.code + " gives " + c.value + " " + c.type);
            } else if (choice == 3 || choice == 4) {
                System.out.print("Enter purchase amount: ");
                double amount = sc.nextDouble();
                Coupon[] list = new Coupon[20];
                int n = bst.eligible(amount, list);
                if (n == 0) System.out.println("No coupon is eligible.");
                else if (choice == 3) {
                    Coupon c = best(list, n, amount);
                    System.out.println("Best coupon: " + c.code);
                    System.out.println("Discount: Rs. " + c.discount(amount));
                } else {
                    sort(list, n, amount);
                    for (int i = 0; i < n; i++)
                        System.out.println(list[i].code + " : Rs. " + list[i].discount(amount));
                }
            } else if (choice == 5) {
                System.out.print("Coupon code: ");
                String code = sc.nextLine().trim();
                System.out.print("Type (PERCENT or FLAT): ");
                String type = sc.nextLine().trim();
                System.out.print("Value: ");
                double value = sc.nextDouble();
                System.out.print("Minimum purchase: ");
                double min = sc.nextDouble();

                if (code.isEmpty() ||
                    (!type.equalsIgnoreCase("PERCENT") && !type.equalsIgnoreCase("FLAT")) ||
                    value <= 0 || min < 0 ||
                    (type.equalsIgnoreCase("PERCENT") && value > 100)) {
                    System.out.println("Invalid coupon details.");
                } else if (add(new Coupon(code, type, value, min), hash, bst)) {
                    System.out.println("Coupon added.");
                } else {
                    System.out.println("Code exists or table is full.");
                }
            } else if (choice != 0) {
                System.out.println("Invalid choice.");
            }
        } while (choice != 0);

        System.out.println("Thank you!");
        sc.close();
    }
}