class Main {
    public static void main(String[] args) {
        // Ticket discount calculator
        boolean isStudent = true;
        boolean isSenior = true;
        double price = 9.99;

        if (isStudent && isSenior) {
            System.out.println("You get a senior discount of 20%");
            System.out.println("You get a student discount of 10%");
            price *= 0.7;
        } else if (isStudent) {
            System.out.println("You get a student discount of 10%");
            price *= 0.9;
        } else if (isSenior) {
            System.out.println("You get a senior discount of 20%");
            price *= 0.8;
        }

        System.out.printf("The price of a ticket is: $%.2f%n", price);
    }
}
