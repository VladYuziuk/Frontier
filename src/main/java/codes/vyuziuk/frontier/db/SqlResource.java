package codes.vyuziuk.frontier.db;

import lombok.experimental.UtilityClass;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@UtilityClass
public class SqlResource {

    public String readSql(String pathInResources) {
        var cl = SqlResource.class.getClassLoader();
        try (var in = cl.getResourceAsStream(pathInResources)) {
            if (in == null) {
                throw new IllegalArgumentException("SQL resource not found: " + pathInResources);
            }
            try (var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read SQL resource: " + pathInResources, e);
        }
    }
}
