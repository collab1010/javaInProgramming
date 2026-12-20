class Main {
    public static void main(String[] args) {
        // && = AND
        // || = OR
        // ! = NOT
        double temp = 20;
        boolean isSunny = true;

        if (temp <= 30 && temp >= 0 && isSunny) {
            System.out.println("This weather is good");
            System.out.println("It is sunny outside");
        } else if (temp <= 30 && temp >= 0 && !isSunny) {
            System.out.println("This weather is good");
            System.out.println("It is cloudy outside");
        } else if (temp > 30 || temp < 0) {
            System.out.println("This weather is bad");
        } else {
            System.out.println("Unable to determine weather");
        }
    }
}
