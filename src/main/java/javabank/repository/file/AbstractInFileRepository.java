package javabank.repository.file;

import javabank.domain.Entity;
import javabank.domain.validators.Validator;
import javabank.repository.memory.InMemoryRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractInFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    String fileName;

    /**
     * Constructor that creates a new InMemoryRepository
     * @param fileName String, representing the name of the file where the data is loaded from / stored to
     * @param validator Validator<E>, representing the validator of the AbstractFileRepository
     */
    public AbstractInFileRepository(String fileName, Validator<E> validator) {
        super(validator);
        this.fileName = fileName;
        loadData();
    }

    /**
     * Method that loads the data from file
     */
    private void loadData() {
        try {
            BufferedReader reader = Files.newBufferedReader(Paths.get(fileName));
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                // Skip header line
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                
                String[] attributes = parseCSVLine(line);
                E e = extractEntity(attributes);
                try {
                    super.save(e);
                }
                catch (ParseException parseException) {
                    parseException.printStackTrace();
                }
            }
            reader.close();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Parse une ligne CSV simple
     */
    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString().trim());
        
        return result.toArray(new String[0]);
    }

    /**
     * Method that reloads the data from file
     */
    private void reload() {
        Iterable<E> currentEntities = super.findAll();
        try {
            PrintWriter writer = new PrintWriter(fileName);
            writer.print("");
            writer.close();
        }
        catch (FileNotFoundException e) {
            System.out.println("File to reload doesn't exist!");
        }
        currentEntities.forEach(this::writeToFile);
    }

    /**
     * Method that extracts an E entity having a specified list of attributes
     * @param attributes String[], representing the attributes of the entity to be extracted
     * @return E, representing the extracted entity based on the given attributes
     */
    public abstract E extractEntity(String[] attributes);

    /**
     * Method that creates a list of String attributes for CSVReader
     * @param entity Entity, representing the entity whose list of attributes is being determined
     * @return String[], representing the list of attributes
     */
    public abstract String[] createEntityAsStringList(E entity);

    /**
     * Method that adds a new entity to the AbstractIInFileRepository
     * @param entity E, representing the entity to be added
     *                  entity must be not null
     * @return  null,               if the given entity is saved
     *          non-null entity,    otherwise (eg. already exists)
     * @throws ParseException, representing an exception
     */
    @Override
    public E save(E entity) throws ParseException {
        E e = super.save(entity);
        if (e == null) {
            writeToFile(entity);
        }
        return e;
    }

    /**
     * Method that deletes an entity from the AbstractInFileRepository
     * @param id ID, representing the id of the entity to be deleted
     *           id must not be null
     * @return E, representing the removed entity or null if the entity doesn't exist
     */
    @Override
    public E delete(ID id) {
        E e = super.delete(id);
        if (e != null) {
          this.reload();
        }
        return e;
    }

    /**
     * Method that writes the entity to the file
     * @param entity E, representing the entity to be written to the file
     */
    protected void writeToFile(E entity) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            String[] attributes = createEntityAsStringList(entity);
            StringBuilder line = new StringBuilder();
            
            for (int i = 0; i < attributes.length; i++) {
                if (i > 0) line.append(",");
                // Escape quotes and wrap in quotes if contains comma
                String attr = attributes[i];
                if (attr.contains(",") || attr.contains("\"")) {
                    attr = "\"" + attr.replace("\"", "\"\"") + "\"";
                }
                line.append(attr);
            }
            
            writer.write(line.toString());
            writer.newLine();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
