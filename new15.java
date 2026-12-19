class Main {

    public static void main(String[] args) {
        String name = "Bro Code";
        int length = name.length();
        char letter = name.charAt(0);
        int lastInter = name.lastIndexOf("o");

        //name = name.toUpperCase();
        //name = name.toLowerCase();
        //name = name.trim();
        //name = name.replace("0", "a");

        if (name.isEmpty()) {
            System.out.println("Your name is empty");
        } else {
            System.out.println("Hello " + name);
        }

        if (name.contains(" ")) {
            System.out.println("yours name contails a space");
        } else {
            System.out.println("Your name Doen't contain any spaces");
        }
    }
}
