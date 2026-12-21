class Main {
    public static void main(String[] args) {
        // nested loop = a loop inside another loop
        //               used often with matrices or DS&A
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                System.out.print(col + " ");
            }
            System.out.println();
        }
    }
}
