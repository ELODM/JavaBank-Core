package javabank.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;

public class AuditService {
    private static AuditService auditService = null;

    private AuditService() {}

    public static AuditService getInstance() {
        if (auditService == null) {
            auditService = new AuditService();
        }
        return auditService;
    }

    public void write(String action) {
        try {
            File file = new File("src/main/resources/audit/audit.csv");

            // creates the audit file if it doesn't exist
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }

            BufferedWriter writer = new BufferedWriter(new FileWriter(file, true)); // append mode = true
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());

            // adding header to csv if the file is empty
            if (file.length() == 0) {
                writer.write("Action,Timestamp");
                writer.newLine();
            }

            // add data to csv
            writer.write("\"" + action + "\",\"" + timestamp.toString() + "\"");
            writer.newLine();
            writer.close();

        } catch (IOException e) {
            System.out.println("Problem handling the files!");
            e.printStackTrace();
        }
    }

    public void write(String action, Long clientID) {
        try {
            File file = new File("src/main/resources/audit/audit.csv");

            // creates the audit file if it doesn't exist
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }

            BufferedWriter writer = new BufferedWriter(new FileWriter(file, true)); // append mode = true
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());

            // adding header to csv if the file is empty
            if (file.length() == 0) {
                writer.write("Action,Timestamp");
                writer.newLine();
            }

            // add data to csv
            String actionParam = action + " - client@" + clientID.toString();
            writer.write("\"" + actionParam + "\",\"" + timestamp.toString() + "\"");
            writer.newLine();
            writer.close();

        } catch (IOException e) {
            System.out.println("Problem handling the files!");
            e.printStackTrace();
        }
    }
}
