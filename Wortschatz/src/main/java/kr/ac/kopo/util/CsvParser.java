package kr.ac.kopo.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 따옴표를 지원하는 간단한 CSV 파서 (ADMIN-008)
 *   - 쉼표가 들어 있는 값은 "..." 로 감싼다
 *   - 따옴표 안의 따옴표는 "" 로 쓴다
 *   - 값 안의 줄바꿈도 따옴표로 감싸면 허용
 */
public class CsvParser {

	public static class Row {
		public final int lineNo;          // 파일에서의 시작 줄 번호(1부터)
		public final List<String> cells;
		public final boolean malformed;   // 따옴표 짝이 맞지 않는 등 형식 오류

		Row(int lineNo, List<String> cells, boolean malformed) {
			this.lineNo = lineNo;
			this.cells = cells;
			this.malformed = malformed;
		}
	}

	public static List<Row> parse(String text) {
		List<Row> rows = new ArrayList<>();
		List<String> cells = new ArrayList<>();
		StringBuilder cell = new StringBuilder();
		boolean inQuotes = false;
		boolean malformed = false;
		int line = 1;
		int rowStart = 1;
		int i = 0;
		int n = text.length();

		while (i < n) {
			char c = text.charAt(i);
			if (inQuotes) {
				if (c == '"') {
					if (i + 1 < n && text.charAt(i + 1) == '"') {
						cell.append('"');
						i += 2;
						continue;
					}
					inQuotes = false;
					// 닫는 따옴표 뒤에는 쉼표나 줄끝만 와야 함
					if (i + 1 < n) {
						char next = text.charAt(i + 1);
						if (next != ',' && next != '\r' && next != '\n') {
							malformed = true;
						}
					}
				} else {
					if (c == '\n') {
						line++;
					}
					cell.append(c);
				}
				i++;
				continue;
			}

			if (c == '"') {
				if (cell.length() == 0) {
					inQuotes = true;
				} else {
					malformed = true;
					cell.append(c);
				}
			} else if (c == ',') {
				cells.add(cell.toString());
				cell.setLength(0);
			} else if (c == '\r' || c == '\n') {
				if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') {
					i++;
				}
				cells.add(cell.toString());
				cell.setLength(0);
				addRow(rows, rowStart, cells, malformed);
				cells = new ArrayList<>();
				malformed = false;
				line++;
				rowStart = line;
			} else {
				cell.append(c);
			}
			i++;
		}

		if (inQuotes) {
			malformed = true;
		}
		if (cell.length() > 0 || !cells.isEmpty()) {
			cells.add(cell.toString());
			addRow(rows, rowStart, cells, malformed);
		}
		return rows;
	}

	private static void addRow(List<Row> rows, int lineNo, List<String> cells, boolean malformed) {
		// 완전히 빈 줄은 건너뜀
		if (cells.size() == 1 && cells.get(0).isEmpty() && !malformed) {
			return;
		}
		rows.add(new Row(lineNo, cells, malformed));
	}
}
