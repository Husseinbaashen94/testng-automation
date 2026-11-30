package io.github.husseinbaashen94.testng.data;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Loads test data from a JSON array in src/test/resources/testdata. */
public final class TestData {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestData() {
    }

    /** Returns the rows in the shape a TestNG data provider needs: one object per test run. */
    public static <T> Object[][] rows(String fileName, Class<T> type) {
        String path = "/testdata/" + fileName;
        try (InputStream json = TestData.class.getResourceAsStream(path)) {
            if (json == null) throw new IllegalArgumentException("Test data not found: " + path);
            List<T> rows = MAPPER.readerForListOf(type).readValue(json);
            // TestNG passes an empty data set silently, which would look like a passing test.
            if (rows.isEmpty()) throw new IllegalArgumentException("Test data is empty: " + path);
            return rows.stream().map(row -> new Object[] {row}).toArray(Object[][]::new);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read test data " + path, e);
        }
    }
}
