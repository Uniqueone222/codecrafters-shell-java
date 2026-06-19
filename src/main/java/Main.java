import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        
        File currentDir = new File(System.getProperty("user.dir"));
        Scanner sc = new Scanner(System.in);
        while (true) { 
            System.out.print("$ ");
            String[] inputs = parser(sc.nextLine());
            String command = inputs[0];
            String[] rest = Arrays.copyOfRange(inputs,1,inputs.length);


            if(command.equals("exit")) break;
            else if(command.equals("echo")){
                System.out.println(String.join(" ",rest));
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
                    pb.directory(currentDir);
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

    public static String[] parser(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inDoubleQuotes = false;
        boolean inSingleQuotes = false;
        boolean literal = false;
        for (char c : input.toCharArray()) {
            if(c == '\\' && !literal && !inSingleQuotes){
                literal = true;
                continue;
            }
            if(!literal){
                if (c == '\"' && !inSingleQuotes) {
                    inDoubleQuotes = !inDoubleQuotes;
                }
                else if (c == '\'' && !inDoubleQuotes) {
                    inSingleQuotes = !inSingleQuotes;
                }
                else if (c == ' ' && !inDoubleQuotes && !inSingleQuotes) {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                }

                else {
                    current.append(c);
                }
            }
            else{
                current.append(c);
                literal = false;
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        String[] inputs = tokens.toArray(new String[0]);
        return inputs;
    }
}
