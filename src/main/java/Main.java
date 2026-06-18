import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        String[] pathDirs = System.getenv("PATH").split(":");
        

        while (true) { 
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);
            String input = sc.nextLine();

            if(input.equals("exit")) break;
    
            else if(input.startsWith("echo")){
                System.out.println(input.substring(5));
            }
            else if(input.startsWith("type")){
                String command = input.substring(5);
                boolean found = false;
                if(command.equals("type") || command.equals("echo") || command.equals("exit")){
                    System.out.println(command + " is a shell builtin");
                    continue;
                }
                for(String dir : pathDirs){
                    File file = new File(dir,command);
                    if(file.exists() && file.canExecute()){
                        System.out.println(command +  " is " + file.getAbsolutePath());
                        found = true;
                        break;
                    }
                }
                
                if(!found) System.out.println(command + ": not found");
            }
            else System.out.println(input + ": command not found");
        }
    }
}
