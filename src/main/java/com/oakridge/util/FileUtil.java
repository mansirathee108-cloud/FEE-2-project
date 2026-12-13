package com.oakridge.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public class FileUtil {
    public static List<String> readLines(Path path) throws IOException {
        return Files.readAllLines(path);
    }

    public static void writeLines(Path path, List<String> lines) throws IOException {
        Files.write(path, lines);
    }

    public static List<Map<String, String>> readCsv(Path path) throws IOException {
        List<Map<String, String>> records = new ArrayList<>();
        try (FileReader fr = new FileReader(path.toFile());
             BufferedReader br = new BufferedReader(fr)) {

            String headerLine = br.readLine();
            if (headerLine == null) return records;

            String[] headers = parseCsvLine(headerLine);
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = parseCsvLine(line);
                if (values.length == headers.length) {
                    Map<String, String> record = new LinkedHashMap<>();
                    for (int i = 0; i < headers.length; i++) {
                        record.put(headers[i], values[i]);
                    }
                    records.add(record);
                }
            }
        }
        return records;
    }

    public static <T> void writeCsv(Path path, List<T> items, Function<T, String[]> rowMapper) throws IOException {
        try (FileWriter fw = new FileWriter(path.toFile());
             BufferedWriter bw = new BufferedWriter(fw)) {

            if (!items.isEmpty()) {
                String[] headers = rowMapper.apply(items.get(0));
                bw.write(String.join(",", headers));
                bw.newLine();

                for (T item : items) {
                    String[] values = rowMapper.apply(item);
                    bw.write(String.join(",", values));
                    bw.newLine();
                }
            }
        }
    }

    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringReader sr = new StringReader(line);
        StreamTokenizer st = new StreamTokenizer(sr);
        st.whitespaceChars(',', ',');
        st.quoteChar('"');
        st.ordinaryChar(',');

        try {
            while (st.nextToken() != StreamTokenizer.TT_EOF) {
                if (st.ttype == StreamTokenizer.TT_WORD || st.ttype == '"') {
                    tokens.add(st.sval);
                } else if (st.ttype == ',') {
                    tokens.add("");
                }
            }
        } catch (IOException e) {
            return line.split(",");
        }
        return tokens.toArray(new String[0]);
    }
}