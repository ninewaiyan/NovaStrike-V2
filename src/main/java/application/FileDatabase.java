package application;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class FileDatabase {

	public static List<Integer> getKilledList(List<String> recordList) {
		return getColumn(recordList, 0);
	}

	public static List<Integer> getnumBulletList(List<String> recordList) {
		return getColumn(recordList, 1);
	}

	public static List<Integer> getLongTimeList(List<String> recordList) {
		return getColumn(recordList, 2);
	}

	private static List<Integer> getColumn(List<String> recordList, int column) {
		List<Integer> values = new ArrayList<Integer>();
		for (String record : recordList) {
			StringTokenizer st = new StringTokenizer(record, ",");
			if (st.countTokens() < 3) {
				continue;
			}
			int[] fields = new int[3];
			for (int i = 0; i < fields.length; i++) {
				try {
					fields[i] = Integer.parseInt(st.nextToken().trim());
				} catch (NumberFormatException e) {
					fields = null;
					break;
				}
			}
			if (fields != null) {
				values.add(fields[column]);
			}
		}
		return values;
	}

	public static void writeRecord(int k, int b, int t) {
		Path file = recordsFile();
		String record = k + "," + b + "," + t + System.lineSeparator();
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, record, StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			System.err.println("Could not write score history to " + file + ": " + e.getMessage());
		}
	}

	public static List<String> readRecords() {
		List<String> historyList = new ArrayList<String>();
		Path file = recordsFile();
		if (!Files.exists(file)) {
			return historyList;
		}
		try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			String line;
			while ((line = br.readLine()) != null) {
				if (!line.isBlank()) {
					historyList.add(line);
				}
			}
		} catch (IOException e) {
			System.err.println("Could not read score history from " + file + ": " + e.getMessage());
		}
		return historyList;
	}

	private static Path recordsFile() {
		Path file = AppPaths.recordsFile();
		migrateLegacyFile(file);
		return file;
	}

	private static void migrateLegacyFile(Path target) {
		if (Files.exists(target)) {
			return;
		}
		Path legacy = AppPaths.legacyRecordsFile();
		if (legacy.equals(target) || !Files.isRegularFile(legacy)) {
			return;
		}
		try {
			Files.createDirectories(target.getParent());
			Files.copy(legacy, target, StandardCopyOption.REPLACE_EXISTING);
			System.out.println("Imported existing score history into " + target);
		} catch (IOException e) {
			System.err.println("Could not import legacy score history: " + e.getMessage());
		}
	}
}
