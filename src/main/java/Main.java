import java.io.File;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        
        File currentDir = new File(System.getProperty("user.dir"));

        while (true) { 
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);
            String[] inputs = sc.nextLine().split(" ");
            String command = inputs[0];
            String[] rest = Arrays.copyOfRange(inputs,1,inputs.length);


            if(command.equals("exit")) break;
            else if(command.equals("echo")){
                System.out.println(String.join(" ", rest));
            }
            else if(command.equals("pwd")){
                System.out.println(currentDir.getAbsolutePath());
            }
            else if(command.equals("cd")){
                if(rest[0].startsWith("/")){
                    File newDir = new File(rest[0]);

                    if(newDir.isDirectory()){
                        currentDir = newDir;
                    }
                    else{
                        System.out.println("cd: " + newDir + ": No such file or directory");
                    }
                }
                else if(rest[0].startsWith("~")){
                    currentDir = new File(System.getenv("HOME"));
                }
                else{
                    File newDir = new File(currentDir,rest[0]);
                    if(newDir.isDirectory()){
                        currentDir = newDir.getCanonicalFile();
                    }
                    else{
                        System.out.println("cd: " + newDir + ": No such file or directory");
                    }
                }
            }
            else if(command.equals("type")){
                String command2 = String.join(" ", rest);
                boolean found = false;
                if(command2.equals("type") || command2.equals("echo") || command2.equals("exit") || command2.equals("pwd")){
                    System.out.println(command2 + " is a shell builtin");
                    found = true;
                }
                else{
                    String path = getPath(command2);
                    if(path!=null){
                        System.out.println(command2 + " is " + path);
                        found = true;
                    }
                }
                if(!found) System.out.println(command2 + ": not found" );
            }
            else{
                String executablePath = getPath(command);
                if(executablePath!=null){
                    ProcessBuilder pb = new ProcessBuilder(inputs);
                    pb.inheritIO();
                    Process process = pb.start();
                    process.waitFor();
                }
                else{
                    System.out.println(command + ": command not found");
                }
            }
        }
    }
    public static String getPath(String command) {
        String[] pathDirs = System.getenv("PATH").split(":");
        for(String dir : pathDirs){
            File file = new File(dir,command);
            if(file.exists() && file.canExecute()){
                return file.getAbsolutePath();
            }
        }
        return null;
    }
}
