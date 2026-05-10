package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class CommandExecutor {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java -jar app.jar '<command>'");
            System.exit(1);
        }

        String command = args[0];
        System.out.println("Executing: " + command);
        System.out.println("==============================");

        try {
            Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", command});
            int exitCode = process.waitFor();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }

            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    System.err.println(line);
                }
            }

            System.out.println("==============================");
            System.out.println("Exit code: " + exitCode);
            System.exit(exitCode);

        } catch (IOException e) {
            System.err.println("IO error: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            System.err.println("Process interrupted: " + e.getMessage());
            System.exit(1);
        }
    }
}
