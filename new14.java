class Main {
    public static void main(String[] args) {
        boolean isStudent = true;
        double price = 9.99;

        if (isStudent) {
            System.out.println("You get a student discount of 10%");
            price *= 0.9;
        } else {
            price *= 1.0;
        }

        System.out.println("The price of a ticket is: $" + price);
    }
}
