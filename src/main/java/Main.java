import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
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

            if(inputs.length == 0){
                continue;
            }
            
            String stdoutFile = null;
            boolean append = false;
            String stderrFile = null;
            boolean stderrAppend = false;

            List<String> actualArgs = new ArrayList<>();

            for (int i = 0; i < inputs.length; i++) {

                if (inputs[i].equals(">")) {
                    stdoutFile = inputs[++i];
                }
                else if (inputs[i].equals(">>")) {
                    stdoutFile = inputs[++i];
                    append = true;
                }
                else if (inputs[i].equals("2>")) {
                    stderrFile = inputs[++i];
                }
                else if (inputs[i].equals("2>>")) {
                    stderrFile = inputs[++i];
                    stderrAppend = true;
                }
                else {
                    actualArgs.add(inputs[i]);
                }
            }

            inputs = actualArgs.toArray(new String[0]);

            PrintStream out = System.out;

            if (stdoutFile != null) {
                out = new PrintStream(
                    new FileOutputStream(stdoutFile, append)
                );
            }

            PrintStream err = System.err;

            if (stderrFile != null) {
                err = new PrintStream(
                    new FileOutputStream(stderrFile, stderrAppend)
                );
            }

            String command = inputs[0];
            String[] rest = Arrays.copyOfRange(inputs,1,inputs.length);


            if(command.equals("exit")) break;
            else if(command.equals("echo")){
                out.println(String.join(" ",rest));
            }
            else if(command.equals("pwd")){
                out.println(currentDir.getAbsolutePath());
            }
            else if(command.equals("cd")){
                if(rest[0].startsWith("/")){
                    File newDir = new File(rest[0]);

                    if(newDir.isDirectory()){
                        currentDir = newDir;
                    }
                    else{
                        out.println("cd: " + newDir + ": No such file or directory");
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
                        out.println("cd: " + newDir + ": No such file or directory");
                    }
                }
            }
            else if(command.equals("type")){
                String command2 = String.join(" ", rest);
                boolean found = false;
                if(command2.equals("type") || command2.equals("echo") || command2.equals("exit") || command2.equals("pwd")){
                    out.println(command2 + " is a shell builtin");
                    found = true;
                }
                else{
                    String path = getPath(command2);
                    if(path!=null){
                        out.println(command2 + " is " + path);
                        found = true;
                    }
                }
                if(!found) out.println(command2 + ": not found" );
            }
            else{
                String executablePath = getPath(command);
                if(executablePath!=null){
                    ProcessBuilder pb = new ProcessBuilder(inputs);
                    pb.directory(currentDir);
                    if (stdoutFile != null) {
                        if (append) {
                            pb.redirectOutput(
                                ProcessBuilder.Redirect.appendTo(new File(stdoutFile))
                            );
                        } else {
                            pb.redirectOutput(new File(stdoutFile));
                        }
                    }

                    if (stderrFile != null) {
                        if (stderrAppend) {
                            pb.redirectError(
                                ProcessBuilder.Redirect.appendTo(new File(stderrFile))
                            );
                        } else {
                            pb.redirectError(new File(stderrFile));
                        }
                    }

                    if (stdoutFile == null) {
                        pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                    }

                    if (stderrFile == null) {
                        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                    }
                    Process process = pb.start();
                    process.waitFor();
                }
            }
            if (out != System.out) out.close();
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
        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean escaped = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }

            if (!inSingleQuotes && c == '\\') {
                escaped = true;
                continue;
            }

            if (!inDoubleQuotes && c == '\'') {
                inSingleQuotes = !inSingleQuotes;
                continue;
            }

            if (!inSingleQuotes && c == '"') {
                inDoubleQuotes = !inDoubleQuotes;
                continue;
            }
            if (!inSingleQuotes && !inDoubleQuotes) {

                if (i + 2 < input.length()
                        && input.charAt(i) == '2'
                        && input.charAt(i + 1) == '>'
                        && input.charAt(i + 2) == '>') {

                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }

                    tokens.add("2>>");
                    i += 2;
                    continue;
                }

                if (i + 1 < input.length()
                        && input.charAt(i) == '2'
                        && input.charAt(i + 1) == '>') {

                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }

                    tokens.add("2>");
                    i += 1;
                    continue;
                }

                if(i + 2 < input.length()
                            && input.charAt(i) == '1'
                            && input.charAt(i+1) == '>'
                            && input.charAt(i+2) == '>'){
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                    tokens.add(">>");
                    i += 2;
                    continue;
                }
                if (i + 2 < input.length()
                            && input.charAt(i) == '>'
                            && input.charAt(i + 1) == '>') {

                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                    tokens.add(">>");
                    i++;
                    continue;
                }
                if (i + 1 < input.length()
                        && input.charAt(i) == '1'
                        && input.charAt(i + 1) == '>') {
                    
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }

                    tokens.add(">");
                    i++;
                    continue;
                }
                if (input.charAt(i) == '>') {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }

                    tokens.add(">");
                    continue;
                }
            }

            if (!inSingleQuotes && !inDoubleQuotes && c == ' ') {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
                continue;
            }

            current.append(c);
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens.toArray(new String[0]);

    }
}
