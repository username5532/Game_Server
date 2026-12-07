public class Commands {
    public static void functionOne() {
        System.out.println("In function 1 from commands.java");
    }

    public static void functionTwo() {
        System.out.println("In function 2 from commands.java");
    }

}

/*         Scanner scnr = new Scanner(System.in);

        HashMap<String, Runnable> commands = new HashMap<>();

        commands.put("one", Commands::functionOne);
        commands.put("two", Commands::functionTwo);

        while(true) {
            System.out.print("Command: ");
            String input = scnr.nextLine();

            if (commands.containsKey(input)) {
                commands.get(input).run();
            } 
            if (input.equals("exit")) {
                break;
            }
            else {
                System.out.println("Unknown Command");
            }
        }

        scnr.close();
*/