import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        while (true) { 
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);
            String input = sc.nextLine();

            if(input.equals("exit")) break;

            else if(input.startsWith("echo")){
                System.out.println(input.substring(5));
            }
            else if(input.startsWith("type")){
                String input2 = input.substring(5);
                if(input2.equals("type") || input2.equals("echo") || input2.equals("exit")){
                    System.out.println(input2 + " is a shell builtin");
                }
                else System.out.println(input2 + ": command not found");
            }

            else System.out.println(input + ": command not found");
        }
    }
}
