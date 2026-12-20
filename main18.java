
class Main {
    public static void main(String[] args){
        String name = "Bro Code";
        int length = name.length();
        char letter = name.charAt(0);
        int index =name.indexOf(" ");
        int lastIndex = name.lastIndexOf("o");

        name = name.toUpperCase();
        name = name.toUpperCase();
        name = name.trim();
        name = name.replace("0", "a");

        if(name.isEmpty()){
            System.out.println("Your name is empty");
        }
        else{
            System.out.println("hello "+ name);
        }


        System.out.println(name);




    }

}
